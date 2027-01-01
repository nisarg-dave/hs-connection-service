package com.hunterseeker.connection.application.validation;

import com.hunterseeker.connection.domain.UserRole;

public class OnboardValidator {

    public boolean isNameMissingOrBlank(String name) {
        return name == null || name.isBlank();
    }

    public boolean isRoleSeekerOrHunter(String role) {
        return role != null
            && (role.equals(UserRole.HUNTER.name().toLowerCase()) || role.equals(UserRole.SEEKER.name().toLowerCase()));
    }
}
