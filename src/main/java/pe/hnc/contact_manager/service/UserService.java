package pe.hnc.contact_manager.service;

import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import pe.hnc.contact_manager.dto.UserCreateDTO;
import pe.hnc.contact_manager.dto.UserLoginDTO;
import pe.hnc.contact_manager.dto.UserPasswordResetDTO;
import pe.hnc.contact_manager.dto.UserSummaryDTO;
import pe.hnc.contact_manager.dto.UserUpdateDTO;
import pe.hnc.contact_manager.models.Role;
import pe.hnc.contact_manager.models.User;
import pe.hnc.contact_manager.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;
import java.util.Optional;

@Service
@Validated
public class UserService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[\\p{L}\\p{N}._-]{3,30}$");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Transactional(readOnly = true)
    public List<UserSummaryDTO> listUsers(User actor) {
        requireAdministrator(actor);
        return userRepository.findAll().stream()
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserSummaryDTO findEditableUser(Long userId, User actor) {
        requireAdministrator(actor);
        return toSummary(requireUserAccount(userId));
    }

    @Transactional(readOnly = true)
    public Optional<User> authenticate(@Valid UserLoginDTO userLoginDTO) {
        if (userLoginDTO == null
                || !isValidUsername(userLoginDTO.username())
                || !isValidPassword(userLoginDTO.password())) {
            return Optional.empty();
        }

        return userRepository.findByUsername(userLoginDTO.username())
                .filter(User::isEnabled)
                .filter(user -> passwordEncoder.matches(userLoginDTO.password(), user.getPassword()));
    }

    @Transactional
    public User registerUser(@Valid UserCreateDTO userCreateDTO, User actor) {
        requireAdministrator(actor);
        if (userCreateDTO == null
                || userCreateDTO.username() == null
                || !isValidUsername(userCreateDTO.username())
                || !isValidPassword(userCreateDTO.password())) {
            throw new IllegalArgumentException("Revisa el nombre de usuario y la contraseña");
        }
        if (userRepository.existsByUsername(userCreateDTO.username())) {
            throw new IllegalArgumentException("Ese nombre de usuario ya está en uso");
        }

        User user = new User();
        user.setUsername(userCreateDTO.username());
        user.setPassword(passwordEncoder.encode(userCreateDTO.password()));
        user.setRole(Role.USER);
        return userRepository.save(user);
    }

    @Transactional
    public void updateUsername(Long userId, @Valid UserUpdateDTO updateDTO, User actor) {
        requireAdministrator(actor);
        if (updateDTO == null || !isValidUsername(updateDTO.username())) {
            throw new IllegalArgumentException("Revisa el nombre de usuario");
        }

        User user = requireUserAccount(userId);
        if (!user.getUsername().equals(updateDTO.username())
                && userRepository.existsByUsernameAndIdNot(updateDTO.username(), userId)) {
            throw new IllegalArgumentException("Ese nombre de usuario ya está en uso");
        }
        user.setUsername(updateDTO.username());
        userRepository.save(user);
    }

    @Transactional
    public void resetPassword(Long userId, @Valid UserPasswordResetDTO resetDTO, User actor) {
        requireAdministrator(actor);
        if (resetDTO == null || !isValidPassword(resetDTO.password())) {
            throw new IllegalArgumentException("Revisa la contraseña. Debe tener al menos 8 caracteres y no superar 72 bytes UTF-8");
        }

        User user = requireUserAccount(userId);
        user.setPassword(passwordEncoder.encode(resetDTO.password()));
        userRepository.save(user);
    }

    @Transactional
    public void setUserEnabled(Long userId, boolean enabled, User actor) {
        requireAdministrator(actor);
        if (actor.getId() != null && actor.getId().equals(userId)) {
            throw new SecurityException("No puedes cambiar el estado de tu propia cuenta");
        }

        User user = requireUserAccount(userId);
        user.setEnabled(enabled);
        userRepository.save(user);
    }

    private User requireUserAccount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("No se encontró la cuenta solicitada"));
        if (user.getRole() != Role.USER) {
            throw new SecurityException("Las cuentas ADMIN están protegidas y no pueden modificarse desde esta pantalla");
        }
        return user;
    }

    private UserSummaryDTO toSummary(User user) {
        return new UserSummaryDTO(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.isEnabled(),
                user.getCreatedAt()
        );
    }

    private void requireAdministrator(User actor) {
        if (actor == null || !actor.isEnabled() || actor.getRole() != Role.ADMIN) {
            throw new SecurityException("Se requiere una cuenta ADMIN habilitada");
        }
    }

    private boolean isValidPassword(String password) {
        return password != null
                && password.length() >= 8
                && !password.isBlank()
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    private boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username).matches();
    }
}
