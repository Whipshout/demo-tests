package com.whipshout.demotests.io;

import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class UserEntityIntegrationTest {
    @Autowired
    private TestEntityManager testEntityManager;

    private UserEntity userEntity;

    @BeforeEach
    public void setup() {
        userEntity = new UserEntity();
        userEntity.setUserId(UUID.randomUUID().toString());
        userEntity.setFirstName("John");
        userEntity.setLastName("Doe");
        userEntity.setEmail("test@test.com");
        userEntity.setEncryptedPassword("123123123");
    }

    @Test
    @DisplayName("User created and stored")
    void testUserEntity_whenValidUserDetailsProvided_shouldReturnUserDetails() {
        // Arrange

        // Act
        var storedUserEntity = testEntityManager.persistAndFlush(userEntity);

        // Assert
        assertTrue(storedUserEntity.getId() > 0);
        assertEquals(userEntity.getUserId(), storedUserEntity.getUserId());
        assertEquals(userEntity.getLastName(), storedUserEntity.getLastName());
        assertEquals(userEntity.getEmail(), storedUserEntity.getEmail());
        assertEquals(userEntity.getEncryptedPassword(), storedUserEntity.getEncryptedPassword());
    }

    @Test
    @DisplayName("User with first name too long should throw exception")
    void testUserEntity_whenFirstNameIsTooLong_shouldThrowException() {
        // Arrange
        userEntity.setFirstName("123456789012345678901234567890123456789012345678901");

        // Act & Assert
        assertThrows(PersistenceException.class, () ->
                        testEntityManager.persistAndFlush(userEntity),
                "Was expecting a PersistenceException to be thrown"
        );
    }

    @Test
    @DisplayName("User with duplicated id should throw exception")
    void testUserEntity_whenExistingUserIdProvided_shouldThrowException() {
        // Arrange
        var newEntity = new UserEntity();
        newEntity.setUserId("1");
        newEntity.setFirstName("John2");
        newEntity.setLastName("Doe2");
        newEntity.setEmail("test2@test.com");
        newEntity.setEncryptedPassword("123123124");
        testEntityManager.persistAndFlush(newEntity);

        userEntity.setUserId("1");

        // Act & Assert
        assertThrows(PersistenceException.class, () ->
                        testEntityManager.persistAndFlush(userEntity),
                "Was expecting a PersistenceException to be thrown"
        );
    }
}
