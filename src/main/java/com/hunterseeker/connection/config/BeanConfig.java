package com.hunterseeker.connection.config;

import com.hunterseeker.connection.adapter.out.persistence.JpaUserAdapter;
import com.hunterseeker.connection.adapter.out.persistence.UserRepository;
import com.hunterseeker.connection.application.port.in.UserUseCase;
import com.hunterseeker.connection.application.port.out.UserPort;
import com.hunterseeker.connection.application.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {
    @Bean
    public UserPort userAdapter(UserRepository userRepository) {
        return new JpaUserAdapter(userRepository);
    }

    @Bean
    public UserUseCase userService(UserPort userPort) {
        return  new UserService(userPort);
    }
}
