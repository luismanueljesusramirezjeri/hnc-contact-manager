package pe.hnc.contact_manager.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import pe.hnc.contact_manager.models.Role;
import pe.hnc.contact_manager.models.User;
import pe.hnc.contact_manager.repository.UserRepository;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EnabledAccountSessionFilterTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void invalidatesExistingSessionWhenAccountHasBeenDisabled() throws Exception {
        UserRepository userRepository = mock(UserRepository.class);
        User disabledUser = createUser("reader", false);
        when(userRepository.findByUsername("reader")).thenReturn(Optional.of(disabledUser));
        EnabledAccountSessionFilter filter = new EnabledAccountSessionFilter(userRepository);
        MockHttpServletRequest request = authenticatedRequest("reader");
        MockHttpSession session = new MockHttpSession();
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean chainCalled = new AtomicBoolean();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> chainCalled.set(true));

        assertEquals("/login?disabled", response.getRedirectedUrl());
        assertTrue(session.isInvalid());
        assertFalse(chainCalled.get());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void continuesRequestForEnabledAccount() throws Exception {
        UserRepository userRepository = mock(UserRepository.class);
        when(userRepository.findByUsername("reader")).thenReturn(Optional.of(createUser("reader", true)));
        EnabledAccountSessionFilter filter = new EnabledAccountSessionFilter(userRepository);
        MockHttpServletRequest request = authenticatedRequest("reader");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean chainCalled = new AtomicBoolean();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> chainCalled.set(true));

        assertTrue(chainCalled.get());
        assertNull(response.getRedirectedUrl());
    }

    private MockHttpServletRequest authenticatedRequest(String username) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(username, "not-used", java.util.List.of())
        );
        return request;
    }

    private User createUser(String username, boolean enabled) {
        User user = new User();
        user.setUsername(username);
        user.setRole(Role.USER);
        user.setEnabled(enabled);
        return user;
    }
}
