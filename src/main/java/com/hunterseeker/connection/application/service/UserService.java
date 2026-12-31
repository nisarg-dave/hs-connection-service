package com.hunterseeker.connection.application.service;

import com.hunterseeker.connection.application.exception.NotOnboardedException;
import com.hunterseeker.connection.application.port.in.OnboardResult;
import com.hunterseeker.connection.application.port.in.UserUseCase;
import com.hunterseeker.connection.application.port.out.UserPort;
import com.hunterseeker.connection.domain.User;
import com.hunterseeker.connection.domain.UserRole;

public class UserService implements UserUseCase {

    private final UserPort userPort;

    public UserService(UserPort userPort) {
        this.userPort = userPort;
    }

    public OnboardResult onboardUser(String sub, String email, String firstName, String lastName, UserRole role) {

    }

    public User getMe(String sub) {
        var userResult = userPort.getUserById(sub);
        if (userResult.isEmpty()) {
            throw new NotOnboardedException("User not onboarded");
        }

        return userResult.get();
    }
}
