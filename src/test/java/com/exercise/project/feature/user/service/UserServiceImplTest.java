package com.exercise.project.feature.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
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
import com.exercise.project.feature.auth.dto.response.UserProfileResponse;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    @DisplayName("getAllUsers should return all users from the repository")
    void getAllUsers_shouldReturnAllUsers() {
        // Arrange
        User user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));
        when(userRepository.findAll()).thenReturn(List.of(user));

        // Act
        List<User> users = userService.getAllUsers();

        // Assert
        assertThat(users).hasSize(1);
        assertThat(users).containsExactly(user);
        verify(userRepository).findAll();
    }

    @Test
    @DisplayName("getById should return the user when it exists")
    void getById_shouldReturnUser_whenUserExists() {
        // Arrange
        UUID id = UUID.randomUUID();
        User user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));
        user.setId(id);
        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        // Act
        User found = userService.getById(id);

        // Assert
        assertThat(found).isEqualTo(user);
        assertThat(found.getId()).isEqualTo(id);
        verify(userRepository).findById(id);
    }

    @Test
    @DisplayName("getById should throw UserNotFoundException when the user does not exist")
    void getById_shouldThrowUserNotFoundException_whenUserDoesNotExist() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(() -> userService.getById(id));

        // Assert
        assertThat(thrown)
            .isInstanceOf(UserNotFoundException.class)
            .hasMessage("User not found with id: " + id);
        verify(userRepository).findById(id);
    }

    @Test
    @DisplayName("getByEmail should return the user when the email exists")
    void getByEmail_shouldReturnUser_whenEmailExists() {
        // Arrange
        String email = "user@domain.com";
        User user = givenUser(email, Set.of(RoleUser.ROLE_USER));
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        // Act
        User found = userService.getByEmail(email);

        // Assert
        assertThat(found).isEqualTo(user);
        assertThat(found.getEmail()).isEqualTo(email);
        verify(userRepository).findByEmail(email);
    }

    @Test
    @DisplayName("getByEmail should throw UserNotFoundException when the email does not exist")
    void getByEmail_shouldThrowUserNotFoundException_whenEmailDoesNotExist() {
        // Arrange
        String email = "unknown@domain.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(() -> userService.getByEmail(email));

        // Assert
        assertThat(thrown)
            .isInstanceOf(UserNotFoundException.class)
            .hasMessage("User not found with email: " + email);
        verify(userRepository).findByEmail(email);
    }

    @Test
    @DisplayName("findByEmail should return the optional repository result")
    void findByEmail_shouldReturnRepositoryResult() {
        // Arrange
        String email = "user@domain.com";
        User user = givenUser(email, Set.of(RoleUser.ROLE_USER));
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        // Act
        Optional<User> found = userService.findByEmail(email);

        // Assert
        assertThat(found).contains(user);
        verify(userRepository).findByEmail(email);
    }

    @Test
    @DisplayName("existByEmail should reflect whether a matching user exists")
    void existByEmail_shouldReturnWhetherEmailExists() {
        // Arrange
        String email = "user@domain.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act
        Boolean exists = userService.existByEmail(email);

        // Assert
        assertThat(exists).isFalse();
        verify(userRepository).findByEmail(email);
    }

    @Test
    @DisplayName("saveOrUpdate should save the user and return it")
    void saveOrUpdate_shouldSaveAndReturnUser() {
        // Arrange
        User user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));
        when(userRepository.save(user)).thenReturn(user);

        // Act
        User saved = userService.saveOrUpdate(user);

        // Assert
        assertThat(saved).isEqualTo(user);
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("persistSimpleUser should generate a random id and save the user")
    void persistSimpleuser_shouldGenerateIdAndSaveUser() {
        // Arrange
        User user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User saved = userService.persistSimpleUser(user);

        // Assert
        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isNotNull();

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getId()).isEqualTo(saved.getId());
        assertThat(saved.getRoles()).containsExactly(RoleUser.ROLE_USER);
    }

    @Test
    @DisplayName("deleteById should delete the user by id without fetching it first")
    void deleteById_shouldDeleteUserById() {
        // Arrange
        UUID id = UUID.randomUUID();

        // Act
        userService.deleteById(id);

        // Assert
        verify(userRepository).deleteById(id);
        verify(userRepository, never()).findById(id);
    }

    @Test
    @DisplayName("convertToDto should map user fields to a profile response")
    void convertToDto_shouldReturnUserProfileResponse() {
        // Arrange
        UUID id = UUID.randomUUID();
        User user = User.builder()
            .id(id)
            .email("user@domain.com")
            .fullName("Test User")
            .phone("+261341234567")
            .password("encoded-password")
            .roles(Set.of(RoleUser.ROLE_USER))
            .build();

        // Act
        Object response = userService.convertToDto(user);

        // Assert
        assertThat(response).isEqualTo(new UserProfileResponse(
            id,
            "user@domain.com",
            "Test User",
            "+261341234567",
            Set.of(RoleUser.ROLE_USER),
            null
        ));
    }

    @Test
    @DisplayName("convertAllToDto should convert each user to a profile response")
    void convertAllToDto_shouldConvertEveryUser() {
        // Arrange
        User firstUser = givenUser("first@domain.com", Set.of(RoleUser.ROLE_USER));
        User secondUser = givenUser("second@domain.com", Set.of(RoleUser.ROLE_ADMIN));
        List<User> users = List.of(firstUser, secondUser);

        // Act
        List<Object> responses = userService.convertAllToDto(users);

        // Assert
        assertThat(responses)
            .hasSize(2)
            .containsExactly(
                UserProfileResponse.fromUser(firstUser),
                UserProfileResponse.fromUser(secondUser)
            );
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
