package pe.hnc.contact_manager.service;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import pe.hnc.contact_manager.dto.UserCreateDTO;
import pe.hnc.contact_manager.dto.UserLoginDTO;
import pe.hnc.contact_manager.dto.UserPasswordResetDTO;
import pe.hnc.contact_manager.dto.UserUpdateDTO;
import pe.hnc.contact_manager.models.Role;
import pe.hnc.contact_manager.models.User;
import pe.hnc.contact_manager.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder;
    private UserService userService;
    private Validator validator;
    private ValidatorFactory validatorFactory;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserService(userRepository, passwordEncoder);
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterEach
    void tearDown() throws Exception {
        validatorFactory.close();
        mocks.close();
    }

    @Test
    void userCreateDtoRejectsPasswordShorterThanEightCharacters() {
        UserCreateDTO dto = new UserCreateDTO("username", "1234567");

        assertTrue(validator.validate(dto).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("password")));
    }

    @Test
    void userCreateDtoRejectsPasswordOverBcryptUtf8Limit() {
        UserCreateDTO dto = new UserCreateDTO("username", "é".repeat(37));

        assertTrue(validator.validate(dto).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString()
                        .equals("passwordWithinBcryptByteLimit")));
    }

    @Test
    void userCreateDtoAcceptsPasswordAtBcryptUtf8Limit() {
        UserCreateDTO dto = new UserCreateDTO("username", "é".repeat(36));

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void userDtosEnforceUsernameLengthAndAllowedCharacters() {
        for (String username : new String[]{"ab", "a".repeat(31), "name user", "user!"}) {
            UserCreateDTO createDTO = new UserCreateDTO(username, "StrongPass1");
            UserLoginDTO loginDTO = new UserLoginDTO(username, "StrongPass1");

            assertTrue(validator.validate(createDTO).stream()
                    .anyMatch(violation -> violation.getPropertyPath().toString().equals("username")));
            assertTrue(validator.validate(loginDTO).stream()
                    .anyMatch(violation -> violation.getPropertyPath().toString().equals("username")));
        }

        assertTrue(validator.validate(new UserCreateDTO("abc", "StrongPass1")).isEmpty());
        assertTrue(validator.validate(new UserCreateDTO("a".repeat(30), "StrongPass1")).isEmpty());
        assertTrue(validator.validate(new UserLoginDTO("nombre_2.0", "StrongPass1")).isEmpty());
    }

    @Test
    void registerUserRejectsPasswordOverBcryptUtf8Limit() {
        assertThrows(IllegalArgumentException.class, () -> userService.registerUser(
                new UserCreateDTO("username", "é".repeat(37)),
                createAdmin()
        ));

        verifyNoInteractions(userRepository);
    }

    @Test
    void registerUserHashesPasswordAndAssignsUserRole() {
        UserCreateDTO dto = new UserCreateDTO("username", "StrongPass1");
        when(userRepository.existsByUsername(dto.username())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User registered = userService.registerUser(dto, createAdmin());

        assertEquals(Role.USER, registered.getRole());
        assertNotEquals(dto.password(), registered.getPassword());
        assertTrue(passwordEncoder.matches(dto.password(), registered.getPassword()));
    }

    @Test
    void registerUserRejectsDuplicateUsername() {
        UserCreateDTO dto = new UserCreateDTO("username", "StrongPass1");
        when(userRepository.existsByUsername(dto.username())).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(dto, createAdmin()));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUsernameRejectsDuplicatesAndDoesNotChangeRole() {
        User target = createUserAccount(7L, "oldname", Role.USER, true);
        when(userRepository.findById(7L)).thenReturn(Optional.of(target));
        when(userRepository.existsByUsernameAndIdNot("taken", 7L)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> userService.updateUsername(7L, new UserUpdateDTO("taken"), createAdmin()));
        verify(userRepository, never()).save(target);

        when(userRepository.existsByUsernameAndIdNot("newname", 7L)).thenReturn(false);
        userService.updateUsername(7L, new UserUpdateDTO("newname"), createAdmin());

        assertEquals("newname", target.getUsername());
        assertEquals(Role.USER, target.getRole());
        verify(userRepository).save(target);
    }

    @Test
    void resetPasswordStoresOnlyBcryptHashForUserAccount() {
        User target = createUserAccount(7L, "regular", Role.USER, true);
        when(userRepository.findById(7L)).thenReturn(Optional.of(target));

        userService.resetPassword(7L, new UserPasswordResetDTO("NewStrongPass1"), createAdmin());

        assertNotEquals("NewStrongPass1", target.getPassword());
        assertTrue(passwordEncoder.matches("NewStrongPass1", target.getPassword()));
    }

    @Test
    void setUserEnabledRejectsSelfAndAdminAccounts() {
        User admin = createUserAccount(1L, "admin", Role.ADMIN, true);
        User anotherAdmin = createUserAccount(2L, "another-admin", Role.ADMIN, true);
        User user = createUserAccount(7L, "regular", Role.USER, true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(userRepository.findById(2L)).thenReturn(Optional.of(anotherAdmin));

        assertThrows(SecurityException.class, () -> userService.setUserEnabled(1L, false, admin));
        assertThrows(SecurityException.class, () -> userService.setUserEnabled(2L, false, admin));

        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        userService.setUserEnabled(7L, false, admin);
        assertFalse(user.isEnabled());
    }

    @Test
    void userListingReturnsSummariesWithoutPasswordsAndRequiresAdmin() {
        User account = createUserAccount(7L, "regular", Role.USER, true);
        account.setPassword(passwordEncoder.encode("StrongPass1"));
        when(userRepository.findAll()).thenReturn(java.util.List.of(account));

        var users = userService.listUsers(createAdmin());
        assertEquals(1, users.size());
        assertEquals("regular", users.get(0).username());
        assertFalse(users.get(0).toString().contains(account.getPassword()));
        assertThrows(SecurityException.class,
                () -> userService.listUsers(createUserAccount(8L, "user", Role.USER, true)));
    }

    @Test
    void authenticateMatchesValidPassword() {
        User user = new User();
        user.setUsername("username");
        user.setPassword(passwordEncoder.encode("StrongPass1"));
        user.setEnabled(true);
        when(userRepository.findByUsername("username")).thenReturn(Optional.of(user));

        assertEquals(Optional.of(user),
                userService.authenticate(new UserLoginDTO("username", "StrongPass1")));
    }

    @Test
    void authenticateRejectsIncorrectPassword() {
        User user = new User();
        user.setUsername("username");
        user.setPassword(passwordEncoder.encode("StrongPass1"));
        user.setEnabled(true);
        when(userRepository.findByUsername("username")).thenReturn(Optional.of(user));

        assertTrue(userService.authenticate(new UserLoginDTO("username", "WrongPass1")).isEmpty());
    }

    @Test
    void authenticateRejectsDisabledUser() {
        User user = new User();
        user.setUsername("username");
        user.setPassword(passwordEncoder.encode("StrongPass1"));
        user.setEnabled(false);
        when(userRepository.findByUsername("username")).thenReturn(Optional.of(user));

        assertTrue(userService.authenticate(new UserLoginDTO("username", "StrongPass1")).isEmpty());
    }

    @Test
    void authenticateRejectsPasswordOverBcryptUtf8Limit() {
        assertTrue(userService.authenticate(new UserLoginDTO("username", "é".repeat(37))).isEmpty());

        verifyNoInteractions(userRepository);
    }

    private User createAdmin() {
        User actor = new User();
        actor.setId(1L);
        actor.setEnabled(true);
        actor.setRole(Role.ADMIN);
        return actor;
    }

    private User createUserAccount(Long id, String username, Role role, boolean enabled) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setRole(role);
        user.setEnabled(enabled);
        user.setPassword(passwordEncoder.encode("ExistingPass1"));
        return user;
    }
}
