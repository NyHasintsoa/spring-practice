package com.exercise.project.fixture.impl;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.repository.UserRepository;
import com.exercise.project.fixture.BaseFixture;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserFixture extends BaseFixture<User> {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public User storeAdmin() {
        Date createdAt = faker().date().past(3, TimeUnit.DAYS);
        Set<RoleUser> roles = new HashSet<RoleUser>();
        roles.add(RoleUser.ROLE_USER);
        roles.add(RoleUser.ROLE_ADMIN);

        User user = User.builder()
            .id(UUID.randomUUID())
            .fullName("Admin User")
            .phone(generateInternationalPhone("261", 9))
            .email("admin@domain.com")
            .password(passwordEncoder.encode("Admin@123"))
            .roles(roles)
            .createdAt(createdAt)
            .updatedAt(createdAt)
            .isEnabled(true)
            .isAccountNonLocked(true)
            .build()
        ;

        return userRepository.save(user);
    }

    @Override
    public User create() {
        Date createdAt = faker().date().past(5, TimeUnit.DAYS);
        Set<RoleUser> roles = new HashSet<RoleUser>();
        roles.add(RoleUser.ROLE_USER);
        User user = User.builder()
            .id(UUID.randomUUID())
            .fullName(faker().name().fullName())
            .phone(generateInternationalPhone("261", 9))
            .email(faker().name().username() + "@domain.com")
            .password(passwordEncoder.encode("Admin@123"))
            .roles(roles)
            .createdAt(createdAt)
            .updatedAt(createdAt)
            .isEnabled(true)
            .isAccountNonLocked(true)
            .build()
        ;

        return user;
    }

    @Override
    public void store(User data) {
        try {
            userRepository.save(data);
        } catch (Exception e) {
            log.error(
                "\n##############################################\n" +
                "USERS \n" +
                "\n##############################################\n" +
                e.getMessage() +
                "\n##############################################\n"
            );
        }
    }

}
