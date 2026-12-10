package pe.hnc.contact_manager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import jakarta.servlet.http.Cookie;
import pe.hnc.contact_manager.repository.UserRepository;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import pe.hnc.contact_manager.models.Contact;
import pe.hnc.contact_manager.models.Role;
import pe.hnc.contact_manager.models.User;
import pe.hnc.contact_manager.dto.UserSummaryDTO;
import pe.hnc.contact_manager.dto.UserCreateDTO;
import pe.hnc.contact_manager.dto.ContactCreateDTO;
import pe.hnc.contact_manager.dto.ContactUpdateDTO;
import pe.hnc.contact_manager.service.ContactService;
import pe.hnc.contact_manager.service.UserService;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.lang.reflect.Field;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ContactManagerApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@MockitoBean
	private ContactService contactService;

	@MockitoBean
	private UserService userService;

	@MockitoBean
	private UserRepository userRepository;

	@BeforeEach
	void enableAuthenticatedAccountsForSecurityFilter() {
		when(userRepository.findByUsername(org.mockito.ArgumentMatchers.anyString()))
				.thenAnswer(invocation -> {
					String username = invocation.getArgument(0);
					User account = new User();
					account.setUsername(username);
					account.setEnabled(true);
					account.setRole("admin".equals(username) ? Role.ADMIN : Role.USER);
					return Optional.of(account);
				});
	}

	@Test
	void contextLoads() {
	}

	@Test
	void contactCreationFormRendersWithFormBindingContext() throws Exception {
		mockMvc.perform(get("/contacts/new").with(user("admin").roles("ADMIN")))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("contact"))
				.andExpect(content().string(containsString("Nuevo contacto")))
				.andExpect(content().string(containsString("data-live-validation")))
				.andExpect(content().string(containsString("/js/form-validation.js")))
				.andExpect(content().string(containsString("data-validation-list=\"phones\"")))
				.andExpect(content().string(containsString("data-validation-list=\"emails\"")));
	}

	@Test
	void contactCreationValidationErrorsRenderBesideFieldsAndKeepSubmittedValues() throws Exception {
		mockMvc.perform(post("/contacts")
						.with(user("admin").roles("ADMIN"))
						.with(csrf())
						.param("firstName", "Ada")
						.param("lastName", "Lovelace")
						.param("dni", "12345678")
						.param("phones", "812345678")
						.param("emails", "ada@example.com"))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("contact"))
				.andExpect(content().string(containsString("El teléfono debe tener 9 dígitos y comenzar con 9")))
				.andExpect(content().string(containsString("value=\"812345678\"")));
	}

	@Test
	void contactDetailRendersCreatorUsername() throws Exception {
		User actor = new User();
		actor.setUsername("reader");
		actor.setEnabled(true);
		Contact contact = new Contact();
		contact.setId(1L);
		contact.setFirstName("Ada");
		contact.setLastName("Lovelace");
		contact.setDni("12345678");
		contact.setPhotoPath("00000000-0000-0000-0000-000000000001.jpg");
		contact.setCreatedBy(actor);
		setDate(contact, "createdAt", LocalDateTime.of(2026, 12, 10, 0, 4));
		setDate(contact, "updatedAt", LocalDateTime.of(2026, 12, 11, 13, 30));
		when(userService.findByUsername("reader")).thenReturn(Optional.of(actor));
		when(contactService.findById(1L, actor)).thenReturn(contact);
		Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
				"reader",
				"not-used",
				List.of(new SimpleGrantedAuthority("ROLE_USER"))
		);

		mockMvc.perform(get("/contacts/1").with(user("reader").roles("USER")))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("reader")))
				.andExpect(content().string(containsString("Ada Lovelace")))
				.andExpect(content().string(containsString("10/12/2026 00:04")))
				.andExpect(content().string(containsString("11/12/2026 13:30")))
				.andExpect(content().string(containsString(">Editar</a>")))
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString(">Eliminar</button>"))));
	}

	@Test
	void adminUserListRendersRegistrationDateInUniformFormat() throws Exception {
		User admin = new User();
		admin.setUsername("admin");
		admin.setRole(Role.ADMIN);
		admin.setEnabled(true);
		when(userService.findByUsername("admin")).thenReturn(Optional.of(admin));
		when(userService.listUsers(admin)).thenReturn(List.of(
				new UserSummaryDTO(1L, "admin", Role.ADMIN, true, LocalDateTime.of(2026, 12, 10, 0, 4))
		));
		Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
				"admin", "not-used", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
		);

		mockMvc.perform(get("/admin/users").with(user("admin").roles("ADMIN")))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("10/12/2026 00:04")));
	}

	@Test
	void adminUserCreationFormRendersWithFormBindingContext() throws Exception {
		mockMvc.perform(get("/admin/users/new").with(user("admin").roles("ADMIN")))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("user"))
				.andExpect(content().string(containsString("Registrar usuario")))
				.andExpect(content().string(containsString("data-live-validation")))
				.andExpect(content().string(containsString("data-max-utf8-bytes=\"72\"")));
	}

	@Test
	void loginFormRendersLiveValidationFields() throws Exception {
		mockMvc.perform(get("/login"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("data-live-validation")))
				.andExpect(content().string(containsString("data-validation-error-for=\"username\"")))
				.andExpect(content().string(containsString("/js/form-validation.js")));
	}

	@Test
	void sharedLiveValidationScriptIsServedWithDynamicFieldSupport() throws Exception {
		mockMvc.perform(get("/js/form-validation.js"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("addEventListener('input'")))
				.andExpect(content().string(containsString("addEventListener('change'")))
				.andExpect(content().string(containsString("data-add-field")))
				.andExpect(content().string(containsString("data-validation-group-error")));
	}

	@Test
	void adminUserCreationValidationErrorsRenderWithFormBindingContext() throws Exception {
		mockMvc.perform(post("/admin/users")
						.with(user("admin").roles("ADMIN"))
						.with(csrf())
						.param("username", "")
						.param("password", "short"))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("user"))
				.andExpect(content().string(containsString("Registrar usuario")))
				.andExpect(content().string(containsString("El nombre de usuario es obligatorio")))
				.andExpect(content().string(containsString("La contraseña debe tener al menos 8 caracteres")))
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString("short"))));
	}

	@Test
	void adminUserPasswordByteLimitErrorRendersWithoutEchoingPassword() throws Exception {
		String password = "é".repeat(37);
		mockMvc.perform(post("/admin/users")
						.with(user("admin").roles("ADMIN"))
						.with(csrf())
						.param("username", "newuser")
						.param("password", password))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("La contraseña no puede superar los 72 bytes en UTF-8")))
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString(password))));
	}

	@Test
	void regularUserIsDeniedContactDeletionAndEveryUserAdministrationRoute() throws Exception {
		mockMvc.perform(get("/admin/users").with(user("regular").roles("USER")))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/admin/users/new").with(user("regular").roles("USER")))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/admin/users/7/edit").with(user("regular").roles("USER")))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/admin/users/7/password").with(user("regular").roles("USER")))
				.andExpect(status().isForbidden());
		mockMvc.perform(post("/admin/users").with(user("regular").roles("USER")).with(csrf()))
				.andExpect(status().isForbidden());
		mockMvc.perform(post("/admin/users/7").with(user("regular").roles("USER")).with(csrf()))
				.andExpect(status().isForbidden());
		mockMvc.perform(post("/admin/users/7/password").with(user("regular").roles("USER")).with(csrf()))
				.andExpect(status().isForbidden());
		mockMvc.perform(post("/admin/users/7/enabled").with(user("regular").roles("USER")).with(csrf()))
				.andExpect(status().isForbidden());
		mockMvc.perform(post("/contacts/1/delete").with(user("regular").roles("USER")).with(csrf()))
				.andExpect(status().isForbidden());
	}

	@Test
	void regularUserCanAccessSharedContactList() throws Exception {
		User actor = new User();
		actor.setUsername("regular");
		actor.setRole(Role.USER);
		actor.setEnabled(true);
		when(userService.findByUsername("regular")).thenReturn(Optional.of(actor));
		when(contactService.searchContacts("Ada", actor)).thenReturn(List.of());

		mockMvc.perform(get("/contacts").param("q", "Ada").with(user("regular").roles("USER")))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Directorio compartido")))
				.andExpect(content().string(containsString("Nuevo contacto")))
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString("href=\"/admin/users\""))));
	}

	@Test
	void regularUserCanOpenCreateAndEditFormsAndSubmitBothOperations() throws Exception {
		User actor = new User();
		actor.setUsername("regular");
		actor.setRole(Role.USER);
		actor.setEnabled(true);
		when(userService.findByUsername("regular")).thenReturn(Optional.of(actor));
		Contact contact = new Contact();
		contact.setId(1L);
		contact.setFirstName("Ada");
		contact.setLastName("Lovelace");
		contact.setDni("12345678");
		contact.setPhotoPath("00000000-0000-0000-0000-000000000001.jpg");
		when(contactService.findById(1L, actor)).thenReturn(contact);
		when(contactService.createContact(org.mockito.ArgumentMatchers.any(ContactCreateDTO.class),
				org.mockito.ArgumentMatchers.isNull(), org.mockito.ArgumentMatchers.eq(actor))).thenReturn(contact);
		when(contactService.updateContact(org.mockito.ArgumentMatchers.eq(1L),
				org.mockito.ArgumentMatchers.any(ContactUpdateDTO.class),
				org.mockito.ArgumentMatchers.isNull(), org.mockito.ArgumentMatchers.eq(actor))).thenReturn(contact);

		mockMvc.perform(get("/contacts/new").with(user("regular").roles("USER")))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("contact"));
		mockMvc.perform(post("/contacts")
						.with(user("regular").roles("USER"))
						.with(csrf())
						.param("firstName", "Ada")
						.param("lastName", "Lovelace")
						.param("dni", "12345678")
						.param("phones", "912345678")
						.param("emails", "ada@example.com"))
				.andExpect(status().is3xxRedirection())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/contacts"));
		mockMvc.perform(get("/contacts/1/edit").with(user("regular").roles("USER")))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("contact"));
		mockMvc.perform(post("/contacts/1")
						.with(user("regular").roles("USER"))
						.with(csrf())
						.param("firstName", "Ada")
						.param("lastName", "Lovelace")
						.param("phones", "912345678")
						.param("emails", "ada@example.com"))
				.andExpect(status().is3xxRedirection())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/contacts/1"));
	}

	@Test
	void invalidCredentialsUseGenericLoginMessage() throws Exception {
		User account = new User();
		account.setUsername("session-user");
		account.setRole(Role.USER);
		account.setEnabled(true);
		account.setPassword(passwordEncoder.encode("StrongPass1"));
		when(userRepository.findByUsername("session-user")).thenReturn(Optional.of(account));

		mockMvc.perform(post("/login").with(csrf())
						.param("username", "session-user")
						.param("password", "incorrect"))
				.andExpect(status().is3xxRedirection())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/login?error"));
		mockMvc.perform(get("/login").param("error", ""))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Usuario o contraseña incorrectos.")))
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString("Tu cuenta está inactiva."))));
	}

	@Test
	void disabledAccountUsesSpecificLoginMessageAndCannotAuthenticate() throws Exception {
		User account = new User();
		account.setUsername("inactive-user");
		account.setRole(Role.USER);
		account.setEnabled(false);
		account.setPassword(passwordEncoder.encode("StrongPass1"));
		when(userRepository.findByUsername("inactive-user")).thenReturn(Optional.of(account));

		mockMvc.perform(post("/login").with(csrf())
						.param("username", "inactive-user")
						.param("password", "StrongPass1"))
				.andExpect(status().is3xxRedirection())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/login?disabled"));
		mockMvc.perform(get("/login").param("disabled", ""))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Tu cuenta está inactiva. Comunícate con la administración.")))
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString("Usuario o contraseña incorrectos."))));
	}

	@Test
	void enabledAccountCanLoginAndKeepItsSession() throws Exception {
		User account = new User();
		account.setUsername("active-user");
		account.setRole(Role.USER);
		account.setEnabled(true);
		account.setPassword(passwordEncoder.encode("StrongPass1"));
		when(userRepository.findByUsername("active-user")).thenReturn(Optional.of(account));
		when(userService.findByUsername("active-user")).thenReturn(Optional.of(account));
		when(contactService.searchContacts(null, account)).thenReturn(List.of());

		MvcResult login = mockMvc.perform(post("/login").with(csrf())
						.param("username", "active-user")
						.param("password", "StrongPass1"))
				.andExpect(status().is3xxRedirection())
				.andReturn();
		Cookie sessionCookie = login.getResponse().getCookie("SESSION");
		org.junit.jupiter.api.Assertions.assertNotNull(sessionCookie);

		mockMvc.perform(get("/contacts").cookie(sessionCookie))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Directorio compartido")));
	}

	@Test
	void disablingUserRevokesTheirExistingMockMvcSession() throws Exception {
		User account = new User();
		account.setUsername("session-user");
		account.setRole(Role.USER);
		account.setEnabled(true);
		account.setPassword(passwordEncoder.encode("StrongPass1"));
		when(userRepository.findByUsername("session-user")).thenReturn(Optional.of(account));

		MvcResult login = mockMvc.perform(post("/login")
						.with(csrf())
						.param("username", "session-user")
						.param("password", "StrongPass1"))
				.andExpect(status().is3xxRedirection())
				.andReturn();
		Cookie sessionCookie = login.getResponse().getCookie("SESSION");
		org.junit.jupiter.api.Assertions.assertNotNull(sessionCookie);

		account.setEnabled(false);
		mockMvc.perform(get("/contacts").cookie(sessionCookie))
				.andExpect(status().is3xxRedirection())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/login?disabled"));
		mockMvc.perform(get("/contacts").cookie(sessionCookie))
				.andExpect(status().is3xxRedirection())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/login"));
	}

	@Test
	void adminCanRegisterUserThroughProtectedRoute() throws Exception {
		User actor = new User();
		actor.setUsername("admin");
		actor.setRole(Role.ADMIN);
		actor.setEnabled(true);
		when(userService.findByUsername("admin")).thenReturn(Optional.of(actor));
		when(userService.registerUser(org.mockito.ArgumentMatchers.any(UserCreateDTO.class),
				org.mockito.ArgumentMatchers.eq(actor))).thenReturn(new User());

		mockMvc.perform(post("/admin/users")
						.with(user("admin").roles("ADMIN"))
						.with(csrf())
						.param("username", "newuser")
						.param("password", "StrongPass1"))
				.andExpect(status().is3xxRedirection())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/admin/users"));

		verify(userService).registerUser(org.mockito.ArgumentMatchers.any(UserCreateDTO.class),
				org.mockito.ArgumentMatchers.eq(actor));
	}

	@Test
	void adminCanReachContactCreateEditUpdateAndDeleteOperations() throws Exception {
		User actor = new User();
		actor.setUsername("admin");
		actor.setRole(Role.ADMIN);
		actor.setEnabled(true);
		when(userService.findByUsername("admin")).thenReturn(Optional.of(actor));
		Contact contact = new Contact();
		contact.setId(1L);
		contact.setFirstName("Ada");
		contact.setLastName("Lovelace");
		contact.setDni("12345678");
		contact.setPhotoPath("00000000-0000-0000-0000-000000000001.jpg");
		when(contactService.findById(1L, actor)).thenReturn(contact);

		mockMvc.perform(get("/contacts/new").with(user("admin").roles("ADMIN")))
				.andExpect(status().isOk());
		mockMvc.perform(post("/contacts")
						.with(user("admin").roles("ADMIN"))
						.with(csrf())
						.param("firstName", "Ada")
						.param("lastName", "Lovelace")
						.param("dni", "12345678")
						.param("phones", "912345678")
						.param("emails", "ada@example.com"))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(get("/contacts/1/edit").with(user("admin").roles("ADMIN")))
				.andExpect(status().isOk());
		mockMvc.perform(post("/contacts/1")
						.with(user("admin").roles("ADMIN"))
						.with(csrf())
						.param("firstName", "Ada")
						.param("lastName", "Lovelace")
						.param("phones", "912345678")
						.param("emails", "ada@example.com"))
				.andExpect(status().is3xxRedirection());
		mockMvc.perform(post("/contacts/1/delete")
						.with(user("admin").roles("ADMIN"))
						.with(csrf()))
				.andExpect(status().is3xxRedirection());
	}

	@Test
	void adminCanEditResetPasswordAndToggleAUserAccount() throws Exception {
		User actor = new User();
		actor.setUsername("admin");
		actor.setRole(Role.ADMIN);
		actor.setEnabled(true);
		when(userService.findByUsername("admin")).thenReturn(Optional.of(actor));
		when(userService.findEditableUser(7L, actor)).thenReturn(
				new UserSummaryDTO(7L, "regular", Role.USER, true, LocalDateTime.of(2026, 12, 10, 0, 4))
		);

		mockMvc.perform(get("/admin/users/7/edit").with(user("admin").roles("ADMIN")))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Habilitado")));
		mockMvc.perform(post("/admin/users/7")
						.with(user("admin").roles("ADMIN"))
						.with(csrf())
						.param("username", "updated")
						.param("role", "ADMIN"))
				.andExpect(status().is3xxRedirection());
		mockMvc.perform(get("/admin/users/7/password").with(user("admin").roles("ADMIN")))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Restablecer contraseña")));
		mockMvc.perform(post("/admin/users/7/password")
						.with(user("admin").roles("ADMIN"))
						.with(csrf())
						.param("password", "NewStrongPass1"))
				.andExpect(status().is3xxRedirection());
		mockMvc.perform(post("/admin/users/7/enabled")
						.with(user("admin").roles("ADMIN"))
						.with(csrf())
						.param("enabled", "false"))
				.andExpect(status().is3xxRedirection());
	}

	private void setDate(Object target, String fieldName, LocalDateTime value) throws Exception {
		Field field = target.getClass().getDeclaredField(fieldName);
		field.setAccessible(true);
		field.set(target, value);
	}
}
