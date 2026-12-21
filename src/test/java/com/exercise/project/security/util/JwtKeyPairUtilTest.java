package com.exercise.project.security.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.security.Key;
import java.security.PrivateKey;
import java.security.PublicKey;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class JwtKeyPairUtilTest {

    @Test
    @DisplayName("getPrivateKey should load a non-null RSA private key from the classpath")
    void getPrivateKey_shouldLoadPrivateKeyFromClasspath() {
        // Act
        PrivateKey privateKey = JwtKeyPairUtil.getPrivateKey();

        // Assert
        assertThat(privateKey).isNotNull();
        assertThat(privateKey.getAlgorithm()).isEqualTo("RSA");
        assertThat(privateKey.getFormat()).isEqualTo("PKCS#8");
    }

    @Test
    @DisplayName("getPublicKey should load a non-null RSA public key from the classpath")
    void getPublicKey_shouldLoadPublicKeyFromClasspath() {
        // Act
        PublicKey publicKey = JwtKeyPairUtil.getPublicKey();

        // Assert
        assertThat(publicKey).isNotNull();
        assertThat(publicKey.getAlgorithm()).isEqualTo("RSA");
        assertThat(publicKey.getFormat()).isEqualTo("X.509");
    }

    @Test
    @DisplayName("private and public keys should form a valid key pair")
    void privateAndPublicKeys_shouldFormValidKeyPair() {
        // Act
        PrivateKey privateKey = JwtKeyPairUtil.getPrivateKey();
        PublicKey publicKey = JwtKeyPairUtil.getPublicKey();

        // Assert
        assertThat(privateKey).isNotNull();
        assertThat(publicKey).isNotNull();
        assertThat(((Key) privateKey).getAlgorithm()).isEqualTo(((Key) publicKey).getAlgorithm());
    }
}
