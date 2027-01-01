package com.hunterseeker.connection.adapter.out.persistence;

import com.hunterseeker.connection.application.port.out.UserAlreadyExistsException;
import com.hunterseeker.connection.application.port.out.UserPort;
import com.hunterseeker.connection.domain.User;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

public class JpaUserAdapter implements UserPort {

    private final UserRepository userRepository;

    public JpaUserAdapter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private UserEntity mapUserToUserEntity(User user) {
        return new UserEntity(user.id(), user.email(), user.firstName(), user.lastName(), user.role());
    }

    private User mapUserEntityToUser(UserEntity userEntity) {
        return new User(userEntity.getId(), userEntity.getEmail(), userEntity.getFirstName(), userEntity.getLastName(), userEntity.getRole());
    }

    public User saveUser(User user) {
        var userEntity = mapUserToUserEntity(user);
        try {
            var savedUser = this.userRepository.save(userEntity);
            return mapUserEntityToUser(savedUser);
        } catch (DataIntegrityViolationException e) {
            throw new UserAlreadyExistsException("User could not be saved");
        }
    }

    public Optional<User> getUserById(String id) {
        var userEntity = this.userRepository.findById(id);
        return userEntity.map(this::mapUserEntityToUser);
    }

    public Optional<User> getUserByEmail(String email) {
        var userEntity = this.userRepository.findByEmail(email);
        return userEntity.map(this::mapUserEntityToUser);
    }
}
