package com.whipshout.demotests.io;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
public class UsersRepositoryTest {
    @Autowired
    TestEntityManager testEntityManager;

    @Autowired
    UsersRepository usersRepository;

    private final String userId1 = UUID.randomUUID().toString();
    private final String userId2 = UUID.randomUUID().toString();
    private final String email1 = "test@test.com";
    private final String email2 = "test2@test.com";

    @BeforeEach
    void setUp() {
        var userEntity1 = new UserEntity();
        userEntity1.setUserId(userId1);
        userEntity1.setFirstName("John");
        userEntity1.setLastName("Doe");
        userEntity1.setEmail(email1);
        userEntity1.setEncryptedPassword("123123123");
        testEntityManager.persistAndFlush(userEntity1);

        var userEntity2 = new UserEntity();
        userEntity2.setUserId(userId2);
        userEntity2.setFirstName("Aasdf");
        userEntity2.setLastName("Magic");
        userEntity2.setEmail(email2);
        userEntity2.setEncryptedPassword("123123144");
        testEntityManager.persistAndFlush(userEntity2);
    }

    @Test
    @DisplayName("Query find user by email when email is correct")
    void testFindByEmail_whenGivenCorrectEmail_returnsUserEntity() {
        // Act
        var storedUser = usersRepository.findByEmail(email1);

        // Assert
        assertNotNull(storedUser, "UserEntity object should not be null");
        assertEquals(email1, storedUser.getEmail(), "Returned email address does not match the expected value");
    }

    @Test
    @DisplayName("Query find user by user id when user id is correct")
    void testFindByUserId_whenGivenCorrectUserId_returnsUserEntity() {
        // Act
        var storedUser = usersRepository.findByUserId(userId2);

        // Assert
        assertNotNull(storedUser, "UserEntity object should not be null");
        assertEquals(email2, storedUser.getEmail(), "Returned email address does not match the expected value");
    }

    @Test
    @DisplayName("Query find user with email that ends in the given domain")
    void testFindUsersWithEmailEndsWith_whenGiveEmailDomain_returnsUserWithGivenDomain() {
        // Arrange
        var userEntity = new UserEntity();
        userEntity.setUserId(UUID.randomUUID().toString());
        userEntity.setFirstName("qawerqewr");
        userEntity.setLastName("dfasdfas");
        userEntity.setEmail("test@gmail.com");
        userEntity.setEncryptedPassword("9999999999");
        testEntityManager.persistAndFlush(userEntity);

        var emailDomainName = "@gmail.com";

        // Act
        var users = usersRepository.findUsersWithEmailEndingWith(emailDomainName);

        // Assert
        assertEquals(1, users.size(), "There should be only one user in the list");
        assertTrue(users.getFirst().getEmail().endsWith(emailDomainName), "User email should ends in the specific domain");
    }
}
