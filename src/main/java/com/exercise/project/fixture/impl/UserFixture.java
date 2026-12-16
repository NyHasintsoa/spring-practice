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
        User user = new User();

        Date createdAt = faker().date().past(3, TimeUnit.DAYS);
        user.setId(UUID.randomUUID());
        user.setFullName("Admin User");
        user.setPhone(generateInternationalPhone("261", 9));
        user.setEmail("admin@domain.com");
        user.setPassword(passwordEncoder.encode("Admin@123"));
        Set<RoleUser> roles = new HashSet<RoleUser>();
        roles.add(RoleUser.ROLE_USER);
        roles.add(RoleUser.ROLE_ADMIN);
        user.setRoles(roles);
        user.setCreatedAt(createdAt);
        user.setUpdatedAt(createdAt);
        user.setEnabled(true);
        user.setAccountNonLocked(true);

        return userRepository.save(user);
    }

    @Override
    public User create() {
        User user = new User();

        Date createdAt = faker().date().past(5, TimeUnit.DAYS);
        user.setId(UUID.randomUUID());
        user.setFullName(faker().name().fullName());
        user.setPhone(generateInternationalPhone("261", 9));
        user.setEmail(faker().name().username() + "@domain.com");
        user.setPassword(passwordEncoder.encode("Admin@123"));
        Set<RoleUser> roles = new HashSet<RoleUser>();
        roles.add(RoleUser.ROLE_USER);
        user.setRoles(roles);
        user.setCreatedAt(createdAt);
        user.setUpdatedAt(createdAt);
        user.setEnabled(true);
        user.setAccountNonLocked(true);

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
