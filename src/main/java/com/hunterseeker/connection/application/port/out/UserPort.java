package com.hunterseeker.connection.application.port.out;

import com.hunterseeker.connection.domain.User;

import java.util.Optional;

public interface UserPort {
    User saveUser(User user);

    Optional<User> getUserById(String id);

    Optional<User> getUserByEmail(String email);
}
