package com.exercise.project.fixture;

import java.util.List;

import org.springframework.stereotype.Service;

import com.exercise.project.fixture.impl.UserFixture;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class AppFixture {

    @PersistenceContext
    private final EntityManager entityManager;
    private final UserFixture userFixture;

    public void init() {
        userFixture.createMany(3).stream().forEach(userFixture::store);
        userFixture.storeAdmin();
    }

    @SuppressWarnings("unchecked")
    public void truncateAllTables() {
        String query = """
            SELECT table_name 
            FROM information_schema.tables 
            WHERE table_schema = current_schema() 
              AND table_type = 'BASE TABLE'
              AND table_name NOT LIKE 'databasechangelog%' -- Optionnel : Éviter de vider Liquibase/Flyway si présent
        """;
        
        List<String> tableNames = entityManager.createNativeQuery(query).getResultList();
        
        if (!tableNames.isEmpty()) {
            String tables = String.join(", ", tableNames);
            entityManager.createNativeQuery("TRUNCATE TABLE " + tables + " RESTART IDENTITY CASCADE").executeUpdate();
        }
    }
}
