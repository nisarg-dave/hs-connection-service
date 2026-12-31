package com.hunterseeker.connection.application.port.in;

import com.hunterseeker.connection.domain.User;

public record OnboardResult(
    User user,
    boolean created
) {

}
