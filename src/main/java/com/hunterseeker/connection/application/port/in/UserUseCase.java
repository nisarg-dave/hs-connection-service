package com.hunterseeker.connection.application.port.in;

import com.hunterseeker.connection.domain.User;

public interface UserUseCase {
    OnboardResult onboardUser(String sub, String email, String firstName, String lastName, String role);

    User getMe(String sub);
}
