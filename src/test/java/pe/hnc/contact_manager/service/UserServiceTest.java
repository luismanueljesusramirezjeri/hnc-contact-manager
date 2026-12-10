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
        actor.setEnabled(true);
        actor.setRole(Role.ADMIN);
        return actor;
    }
}
