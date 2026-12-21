package com.exercise.project.feature.user.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.exercise.project.common.service.AbstractBaseService;
import com.exercise.project.feature.auth.dto.response.UserProfileResponse;
import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.exception.UserNotFoundException;
import com.exercise.project.feature.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends AbstractBaseService<User> implements UserService {

    private final UserRepository userRepository;

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User getById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> UserNotFoundException.byId(id));
    }

    @Override
    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> UserNotFoundException.byEmail(email));
    }

    @Override
    public java.util.Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public Boolean existByEmail(String email) {
        return userRepository.findByEmail(email).isPresent();
    }

    @Override
    public User saveOrUpdate(User user) {
        return userRepository.save(user);
    }

    @Override
    public User persistSimpleUser(User user) {
        user.setId(UUID.randomUUID());
        Set<RoleUser> roles = new HashSet<RoleUser>();
        roles.add(RoleUser.ROLE_USER);
        user.setRoles(roles);

        return saveOrUpdate(user);
    }

    @Override
    public void deleteById(UUID id) {
        userRepository.deleteById(id);
    }

    @Override
    public Object convertToDto(User data) {
        return UserProfileResponse.fromUser(data);
    }

}
