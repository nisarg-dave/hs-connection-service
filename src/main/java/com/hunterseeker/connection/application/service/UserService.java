package com.hunterseeker.connection.application.service;

import com.hunterseeker.connection.application.exception.EmailAlreadyTakenException;
import com.hunterseeker.connection.application.exception.NotOnboardedException;
import com.hunterseeker.connection.application.exception.ValidationException;
import com.hunterseeker.connection.application.port.in.OnboardResult;
import com.hunterseeker.connection.application.port.in.UserUseCase;
import com.hunterseeker.connection.application.port.out.UserAlreadyExistsException;
import com.hunterseeker.connection.application.port.out.UserPort;
import com.hunterseeker.connection.application.validation.OnboardValidator;
import com.hunterseeker.connection.domain.User;
import com.hunterseeker.connection.domain.UserRole;

import java.util.Optional;

public class UserService implements UserUseCase {

    private final UserPort userPort;
    private final OnboardValidator onboardValidator = new OnboardValidator();

    public UserService(UserPort userPort) {
        this.userPort = userPort;
    }

    private void validateNames(String firstName, String lastName) {
        if (onboardValidator.isNameMissingOrBlank(firstName)) {
            throw new ValidationException("First name is missing or blank");
        }

        if (onboardValidator.isNameMissingOrBlank(lastName)) {
            throw new ValidationException("Last name is missing or blank");
        }
    }

    private void validateRole(String role) {
        if (!onboardValidator.isRoleSeekerOrHunter(role)) {
            throw new ValidationException("Role must be seeker or hunter");
        }
    }

    private Optional<OnboardResult> findExistingBySub(String sub) {
        var userByIdResult = userPort.getUserById(sub);
        return userByIdResult.map(user -> new OnboardResult(user, false));
    }

    private void rejectIfEmailTaken(String email) {
        var userByEmailResult = userPort.getUserByEmail(email);
        if (userByEmailResult.isPresent()) {
            throw new EmailAlreadyTakenException("Email is already taken");
        }
    }

    public OnboardResult onboardUser(String sub, String email, String firstName, String lastName, String role) {
        var findBySubResult = findExistingBySub(sub);
        if (findBySubResult.isPresent()) {
            return findBySubResult.get();
        }

        validateNames(firstName, lastName);
        var trimmedFirstName = firstName.trim();
        var trimmedLastName = lastName.trim();

        validateRole(role);
        var userRole = UserRole.valueOf(role.toUpperCase());

        var lowercasedEmail = email.toLowerCase();
        rejectIfEmailTaken(lowercasedEmail);

        try {
            var user = userPort.saveUser(new User(sub, lowercasedEmail, trimmedFirstName, trimmedLastName, userRole));
            return new OnboardResult(user, true);
        } catch (UserAlreadyExistsException e) {
            findBySubResult = findExistingBySub(sub);
            if (findBySubResult.isPresent()) {
                return findBySubResult.get();
            } else {
                rejectIfEmailTaken(lowercasedEmail);
                throw e;
            }
        }
    }

    public User getMe(String sub) {
        var userByIdResult = userPort.getUserById(sub);
        if (userByIdResult.isEmpty()) {
            throw new NotOnboardedException("User not onboarded");
        }
        return userByIdResult.get();
    }
}
