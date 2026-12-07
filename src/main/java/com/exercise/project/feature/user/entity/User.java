package com.exercise.project.feature.user.entity;

import java.util.Date;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "app_users")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @Column(nullable = false, unique = true, updatable = false)
    private UUID id;

    @Column(unique = true, nullable = false, updatable = false, length = 200)
    private String email;

    @Column(name = "full_name", nullable = true, length = 200)
    private String fullName;

    @Column(name = "phone", nullable = true, length = 30)
    private String phone;

    @Column(nullable = false, length = 200)
    private String password;

    @Enumerated(value = EnumType.STRING)
    @ElementCollection(fetch = FetchType.LAZY)
    private Set<RoleUser> roles;

    @Column(name = "created_at")
    private Date createdAt;

    @Column(name = "updated_at", nullable = true)
    private Date updatedAt;

    @Column(name = "is_enabled")
    private boolean isEnabled;

    @Column(name = "is_account_non_locked")
    private boolean isAccountNonLocked;

}
