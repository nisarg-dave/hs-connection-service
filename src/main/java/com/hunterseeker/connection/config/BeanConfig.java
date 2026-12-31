package com.hunterseeker.connection.config;

import com.hunterseeker.connection.adapter.out.persistence.JpaUserAdapter;
import com.hunterseeker.connection.adapter.out.persistence.UserRepository;
import com.hunterseeker.connection.application.port.out.UserPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {
    @Bean
    public UserPort userAdapter(UserRepository userRepository) {
        return new JpaUserAdapter(userRepository);
    }
}
