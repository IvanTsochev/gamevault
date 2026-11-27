package bg.tusofia.gamevault.service;

import bg.tusofia.gamevault.config.GameVaultProperties;
import bg.tusofia.gamevault.dto.UserCreateRequest;
import bg.tusofia.gamevault.dto.UserResponse;
import bg.tusofia.gamevault.dto.UserUpdateRequest;
import bg.tusofia.gamevault.entity.Role;
import bg.tusofia.gamevault.entity.User;
import bg.tusofia.gamevault.exception.ConflictException;
import bg.tusofia.gamevault.exception.ResourceNotFoundException;
import bg.tusofia.gamevault.repository.UserRepository;
import bg.tusofia.gamevault.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final GameVaultProperties properties;

    /**
     * Called after a successful Google login. Finds the user by Google id, then by e-mail
     * (an account an admin created up front), otherwise registers a new one.
     * E-mails listed in gamevault.admin-emails always get the ADMIN role.
     */
    public User loginWithGoogle(String googleId, String email, String name) {
        User user = userRepository.findByGoogleId(googleId)
                .or(() -> userRepository.findByEmailIgnoreCase(email))
                .orElseGet(User::new);

        if (user.getId() == null) {
            user.setEmail(email);
            user.setDisplayName(name != null && !name.isBlank() ? name : email);
        }
        user.setGoogleId(googleId);
        if (properties.isAdminEmail(email)) {
            user.setRole(Role.ADMIN);
        }
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id, AuthUser caller) {
        caller.requireSelfOrAdmin(id);
        return UserResponse.from(getUser(id));
    }

    public UserResponse create(UserCreateRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("A user with e-mail " + request.email() + " already exists");
        }
        User user = new User();
        user.setEmail(request.email().trim());
        user.setDisplayName(request.displayName().trim());
        user.setRole(request.role());
        return UserResponse.from(userRepository.save(user));
    }

    public UserResponse update(Long id, UserUpdateRequest request, AuthUser caller) {
        caller.requireSelfOrAdmin(id);
        User user = getUser(id);
        user.setDisplayName(request.displayName().trim());
        return UserResponse.from(user);
    }

    public UserResponse changeRole(Long id, Role role) {
        User user = getUser(id);
        user.setRole(role);
        return UserResponse.from(user);
    }

    /** Deletes the account together with its profile and library (cascade). */
    public void delete(Long id, AuthUser caller) {
        caller.requireSelfOrAdmin(id);
        userRepository.delete(getUser(id));
    }

    User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
