package com.exercise.project.fixture;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.exercise.project.feature.user.entity.User;
import com.exercise.project.fixture.impl.UserFixture;

@Tag("unit")
class AppFixtureTest {

    @Test
    @DisplayName("init should create and store sample users and an admin")
    void init_shouldStoreSampleUsersAndAdmin() {
        // Arrange
        EntityManager entityManager = mock(EntityManager.class);
        UserFixture userFixture = mock(UserFixture.class);
        AppFixture appFixture = new AppFixture(entityManager, userFixture);
        User firstUser = mock(User.class);
        User secondUser = mock(User.class);
        User thirdUser = mock(User.class);
        when(userFixture.createMany(3)).thenReturn(List.of(firstUser, secondUser, thirdUser));

        // Act
        appFixture.init();

        // Assert
        verify(userFixture).createMany(3);
        verify(userFixture).store(firstUser);
        verify(userFixture).store(secondUser);
        verify(userFixture).store(thirdUser);
        verify(userFixture).storeAdmin();
    }

    @Test
    @DisplayName("truncateAllTables should only query metadata when there are no tables")
    void truncateAllTables_withoutTables_shouldNotExecuteTruncate() {
        // Arrange
        EntityManager entityManager = mock(EntityManager.class);
        UserFixture userFixture = mock(UserFixture.class);
        Query metadataQuery = mock(Query.class);
        when(entityManager.createNativeQuery(anyString())).thenReturn(metadataQuery);
        when(metadataQuery.getResultList()).thenReturn(List.of());
        AppFixture appFixture = new AppFixture(entityManager, userFixture);

        // Act
        appFixture.truncateAllTables();

        // Assert
        verify(entityManager, times(1)).createNativeQuery(anyString());
        verify(metadataQuery, never()).executeUpdate();
    }

    @Test
    @DisplayName("truncateAllTables should truncate all discovered table names")
    void truncateAllTables_withTables_shouldExecuteTruncateQuery() {
        // Arrange
        EntityManager entityManager = mock(EntityManager.class);
        UserFixture userFixture = mock(UserFixture.class);
        Query metadataQuery = mock(Query.class);
        Query truncateQuery = mock(Query.class);
        when(entityManager.createNativeQuery(anyString()))
            .thenReturn(metadataQuery, truncateQuery);
        when(metadataQuery.getResultList()).thenReturn(List.of("users", "tokens"));
        AppFixture appFixture = new AppFixture(entityManager, userFixture);

        // Act
        appFixture.truncateAllTables();

        // Assert
        verify(entityManager).createNativeQuery(
            eq("TRUNCATE TABLE users, tokens RESTART IDENTITY CASCADE")
        );
        verify(truncateQuery).executeUpdate();
    }
}
