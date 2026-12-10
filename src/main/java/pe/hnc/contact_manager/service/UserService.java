package pe.hnc.contact_manager.service;

import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import pe.hnc.contact_manager.dto.UserCreateDTO;
import pe.hnc.contact_manager.dto.UserLoginDTO;
import pe.hnc.contact_manager.models.Role;
import pe.hnc.contact_manager.models.User;
import pe.hnc.contact_manager.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Service
@Validated
public class UserService {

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
    public Optional<User> authenticate(@Valid UserLoginDTO userLoginDTO) {
        if (userLoginDTO == null || !isValidPassword(userLoginDTO.password())) {
            return Optional.empty();
        }

        return userRepository.findByUsername(userLoginDTO.username())
                .filter(User::isEnabled)
                .filter(user -> passwordEncoder.matches(userLoginDTO.password(), user.getPassword()));
    }

    @Transactional
    public User registerUser(@Valid UserCreateDTO userCreateDTO, User actor) {
        if (actor == null || !actor.isEnabled() || actor.getRole() != Role.ADMIN) {
            throw new SecurityException("Only enabled administrators can register users");
        }
        if (userCreateDTO == null
                || userCreateDTO.username() == null
                || userCreateDTO.username().isBlank()
                || userCreateDTO.username().length() > 50
                || !isValidPassword(userCreateDTO.password())) {
            throw new IllegalArgumentException("A valid username and password are required");
        }
        if (userRepository.existsByUsername(userCreateDTO.username())) {
            throw new IllegalArgumentException("Username is already in use");
        }

        User user = new User();
        user.setUsername(userCreateDTO.username());
        user.setPassword(passwordEncoder.encode(userCreateDTO.password()));
        user.setRole(Role.USER);
        return userRepository.save(user);
    }

    private boolean isValidPassword(String password) {
        return password != null
                && password.length() >= 8
                && !password.isBlank()
                && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}
