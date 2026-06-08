package com.firstclub.membership.config;

import com.firstclub.membership.domain.entity.UserEntity;
import com.firstclub.membership.domain.enums.UserCohort;
import com.firstclub.membership.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner seedDemoUsers(UserRepository userRepository) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            userRepository.save(new UserEntity("user-001", "Alice Sharma", UserCohort.NEW_USER));
            userRepository.save(new UserEntity("user-002", "Bob Mehta", UserCohort.LOYAL));
            userRepository.save(new UserEntity("user-003", "Carol VIP", UserCohort.VIP));

            log.info("Seeded demo users: user-001, user-002, user-003");
        };
    }
}
