package com.exercise.project.feature.user.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.exercise.project.feature.user.entity.User;

public interface UserService {

    List<User> getAllUsers();

    User getById(UUID id);

    User getByEmail(String email);

    Optional<User> findByEmail(String email);

    Boolean existByEmail(String email);

    User saveOrUpdate(User user);

    User persistSimpleUser(User user);

    void deleteById(UUID id);

}
