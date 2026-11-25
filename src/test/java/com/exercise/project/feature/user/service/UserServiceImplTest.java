package com.exercise.project.feature.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.exception.UserNotFoundException;
import com.exercise.project.feature.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    @DisplayName("getAllUsers should return all users from the repository")
    void getAllUsers_shouldReturnAllUsers() {
        // Given
        User user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));
        when(userRepository.findAll()).thenReturn(List.of(user));

        // When
        List<User> users = userService.getAllUsers();

        // Then
        assertThat(users).hasSize(1);
        assertThat(users).containsExactly(user);
        verify(userRepository).findAll();
    }

    @Test
    @DisplayName("getById should return the user when it exists")
    void getById_shouldReturnUser_whenUserExists() {
        // Given
        UUID id = UUID.randomUUID();
        User user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));
        user.setId(id);
        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        // When
        User found = userService.getById(id);

        // Then
        assertThat(found).isEqualTo(user);
        assertThat(found.getId()).isEqualTo(id);
        verify(userRepository).findById(id);
    }

    @Test
    @DisplayName("getById should throw UserNotFoundException when the user does not exist")
    void getById_shouldThrowUserNotFoundException_whenUserDoesNotExist() {
        // Given
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> userService.getById(id))
            .isInstanceOf(UserNotFoundException.class)
            .hasMessage("User not found with id: " + id);
        verify(userRepository).findById(id);
    }

    @Test
    @DisplayName("getByEmail should return the user when the email exists")
    void getByEmail_shouldReturnUser_whenEmailExists() {
        // Given
        String email = "user@domain.com";
        User user = givenUser(email, Set.of(RoleUser.ROLE_USER));
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        // When
        User found = userService.getByEmail(email);

        // Then
        assertThat(found).isEqualTo(user);
        assertThat(found.getEmail()).isEqualTo(email);
        verify(userRepository).findByEmail(email);
    }

    @Test
    @DisplayName("getByEmail should throw UserNotFoundException when the email does not exist")
    void getByEmail_shouldThrowUserNotFoundException_whenEmailDoesNotExist() {
        // Given
        String email = "unknown@domain.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // When / Then
        assertThatThrownBy(() -> userService.getByEmail(email))
            .isInstanceOf(UserNotFoundException.class)
            .hasMessage("User not found with email: " + email);
        verify(userRepository).findByEmail(email);
    }

    @Test
    @DisplayName("saveOrUpdate should save the user and return it")
    void saveOrUpdate_shouldSaveAndReturnUser() {
        // Given
        User user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));
        when(userRepository.save(user)).thenReturn(user);

        // When
        User saved = userService.saveOrUpdate(user);

        // Then
        assertThat(saved).isEqualTo(user);
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("persistUser should generate a random id and save the user")
    void persistUser_shouldGenerateIdAndSaveUser() {
        // Given
        User user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        User saved = userService.persistUser(user);

        // Then
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getId()).isEqualTo(saved.getId());
    }

    @Test
    @DisplayName("deleteById should delete the user by id without fetching it first")
    void deleteById_shouldDeleteUserById() {
        // Given
        UUID id = UUID.randomUUID();

        // When
        userService.deleteById(id);

        // Then
        verify(userRepository).deleteById(id);
        verify(userRepository, never()).findById(id);
    }

    private User givenUser(String email, Set<RoleUser> roles) {
        return User.builder()
            .id(UUID.randomUUID())
            .email(email)
            .password("password")
            .roles(roles)
            .isEnabled(true)
            .isAccountNonLocked(true)
            .build();
    }
}
