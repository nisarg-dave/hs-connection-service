package com.hunterseeker.connection.application.port.in;

import com.hunterseeker.connection.domain.User;
import com.hunterseeker.connection.domain.UserRole;

public interface UserUseCase {
    OnboardResult onboardUser(String sub, String email, String firstName, String lastName, UserRole role);

    User getMe(String sub);
}
