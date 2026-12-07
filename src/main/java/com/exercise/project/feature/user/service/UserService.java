package com.exercise.project.feature.user.service;

import java.util.List;
import java.util.UUID;

import com.exercise.project.feature.user.entity.User;

public interface UserService {

    List<User> getAllUsers();

    User getById(UUID id);

    User getByEmail(String email);

    User saveOrUpdate(User user);

    User persistUser(User user);

    void deleteById(UUID id);

}
