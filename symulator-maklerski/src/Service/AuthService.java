package Service;

import exception.AuthenticationException;
import model.User;
import repository.TransactionRepository;
import repository.UserRepository;

import java.util.Objects;
import java.util.Optional;

public class AuthService {
    private static final int MIN_USERNAME_LENGTH = 3;
    private static final int MIN_PASSWORD_LENGTH = 6;

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private User currentUser;

    public AuthService(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = Objects.requireNonNull(userRepository, "UserRepository cannot be null");
        this.transactionRepository = Objects.requireNonNull(transactionRepository, "TransactionRepository cannot be null");
    }

    public User register(String username, String rawPassword) {
        if (username == null || username.trim().length() < MIN_USERNAME_LENGTH) {
            throw new AuthenticationException("Username must be at least " + MIN_USERNAME_LENGTH + " characters long");
        }
        if (rawPassword == null || rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new AuthenticationException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters long");
        }

        String trimmedUsername = username.trim();
        if (userRepository.existsByUsername(trimmedUsername)) {
            throw new AuthenticationException("Username already exists: " + trimmedUsername);
        }

        String passwordHash = PasswordHasher.hash(rawPassword);
        User newUser = new User(userRepository.nextId(), trimmedUsername, passwordHash);
        return userRepository.save(newUser);
    }

    public User login(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            throw new AuthenticationException("Username and password are required");
        }

        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new AuthenticationException("Invalid username or password"));

        if (!PasswordHasher.verify(rawPassword, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid username or password");
        }

        this.currentUser = user;
        return user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    public void resetAccount(User user) {
        Objects.requireNonNull(user, "User cannot be null");
        user.resetAccount();
        transactionRepository.deleteByUserId(user.getId());
        userRepository.save(user);
    }
}
