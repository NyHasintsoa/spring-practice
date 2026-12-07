package com.exercise.project.feature.auth.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.repository.UserRepository;
import com.exercise.project.security.AuthUserDetails;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthUserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(
        String username
    ) throws UsernameNotFoundException {
        User user =  userRepository.findByEmail(username)
            .orElseThrow(() -> new UsernameNotFoundException(
                "User not found with email: " + username
            ));
        return AuthUserDetails.fromUser(
            user.getId(),
            user.getEmail(),
            user.getPassword(),
            user.getRoles()
        );
    }

}
