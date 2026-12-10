package pe.hnc.contact_manager.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import pe.hnc.contact_manager.models.Role;
import pe.hnc.contact_manager.models.User;
import pe.hnc.contact_manager.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminUserInitializerTest {

    @Mock
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        passwordEncoder = new BCryptPasswordEncoder();
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    void createsAdminWithEncodedPasswordWhenConfiguredUserDoesNotExist() {
        when(userRepository.existsByUsername("bootstrap-admin")).thenReturn(false);
        AdminUserInitializer initializer = initializer("bootstrap-admin", "StrongAdminPass1");

        initializer.run(null);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        assertEquals("bootstrap-admin", savedUser.getUsername());
        assertEquals(Role.ADMIN, savedUser.getRole());
        assertNotEquals("StrongAdminPass1", savedUser.getPassword());
        assertTrue(passwordEncoder.matches("StrongAdminPass1", savedUser.getPassword()));
    }

    @Test
    void doesNotModifyOrDuplicateExistingUser() {
        when(userRepository.existsByUsername("bootstrap-admin")).thenReturn(true);
        AdminUserInitializer initializer = initializer("bootstrap-admin", "StrongAdminPass1");

        initializer.run(null);

        verify(userRepository).existsByUsername("bootstrap-admin");
        verify(userRepository, never()).save(any(User.class));
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void doesNotCreateUserWhenEnvironmentValuesAreMissing() {
        AdminUserInitializer missingUsername = initializer("", "StrongAdminPass1");
        AdminUserInitializer missingPassword = initializer("bootstrap-admin", "");

        missingUsername.run(null);
        missingPassword.run(null);

        verifyNoInteractions(userRepository);
    }

    private AdminUserInitializer initializer(String username, String password) {
        return new AdminUserInitializer(userRepository, passwordEncoder, username, password);
    }
}
