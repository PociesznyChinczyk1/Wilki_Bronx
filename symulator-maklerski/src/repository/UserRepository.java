package repository;

import model.User;

import java.util.Optional;

public interface UserRepository {
    User save(User user);

    Optional<User> findById(long id);

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    long nextId();
}
