package org.pshenko.springboot.repository;

import org.pshenko.springboot.model.User;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Repository
public class UserRepository {
    private final Map<Long, User> users;

    public UserRepository() {
        users = new HashMap<>();
    }

    public User save(User user) {
        users.put(user.id(), user);
        return user;
    }

    public Optional<User> findById(Long id) {
        return Optional.ofNullable(users.get(id));
    }

    public boolean existsByEmail(String email) {
        return users.values().stream()
            .anyMatch(user -> Objects.equals(user.email(), email));
    }

    public void deleteById(Long id) {
        users.remove(id);
    }
}
