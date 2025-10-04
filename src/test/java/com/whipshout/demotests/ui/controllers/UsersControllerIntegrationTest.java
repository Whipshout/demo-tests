package com.whipshout.demotests.ui.controllers;

import com.whipshout.demotests.security.SecurityConstants;
import com.whipshout.demotests.ui.response.UserRest;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class UsersControllerIntegrationTest {
    @Autowired
    private TestRestTemplate testRestTemplate;

    private String authorizationToken;

    @Test
    @Order(1)
    @DisplayName("User can be created")
    void testCreateUser_whenValidDetailsProvided_returnsUserDetails() throws JSONException {
        // Arrange
        var userDetailsRequestJson = new JSONObject();
        userDetailsRequestJson.put("firstName", "Sergey");
        userDetailsRequestJson.put("lastName", "Magic");
        userDetailsRequestJson.put("email", "test3@test.com");
        userDetailsRequestJson.put("password", "123123123");
        userDetailsRequestJson.put("repeatPassword", "123123123");

        var headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        var request = new HttpEntity<>(userDetailsRequestJson.toString(), headers);

        // Act
        var createdUserDetailsEntity = testRestTemplate.postForEntity("/users", request, UserRest.class);
        var createdUserDetails = createdUserDetailsEntity.getBody();

        // Assert
        assertEquals(HttpStatus.OK, createdUserDetailsEntity.getStatusCode());
        Assertions.assertNotNull(createdUserDetails);
        assertEquals(userDetailsRequestJson.getString("firstName"), createdUserDetails.getFirstName(), "Returned user's first name seems to be incorrect");
        assertEquals(userDetailsRequestJson.getString("lastName"), createdUserDetails.getLastName(), "Returned user's first name seems to be incorrect");
        assertEquals(userDetailsRequestJson.getString("email"), createdUserDetails.getEmail(), "Returned user's first name seems to be incorrect");
        assertFalse(createdUserDetails.getUserId().trim().isEmpty(), "User id should not be empty");
    }

    @Test
    @Order(2)
    @DisplayName("GET /users requires JWT")
    void testGetUsers_whenMissingJWT_returns403() {
        // Arrange
        var headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        var request = new HttpEntity<>(null, headers);

        // Act
        var response = testRestTemplate.exchange("/users", HttpMethod.GET, request, new ParameterizedTypeReference<List<UserRest>>() {
        });

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode(), "HTTP Status code 403 Forbidden should have been returned");
    }

    @Test
    @Order(3)
    @DisplayName("/login works")
    void testUserLogin_whenValidCredentialsProvided_returnsJWTinAuthorizationHeader() throws JSONException {
        // Arrange
        var loginCredentials = new JSONObject();
        loginCredentials.put("email", "test3@test.com");
        loginCredentials.put("password", "123123123");

        var request = new HttpEntity<>(loginCredentials.toString());

        // Act
        var response = testRestTemplate.postForEntity("/users/login", request, null);
        var headers = response.getHeaders();
        authorizationToken = headers.getValuesAsList(SecurityConstants.HEADER_STRING).getFirst();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode(), "HTTP Status code 200 OK");
        assertNotNull(authorizationToken, "Response should contain Authorization header with JWT");
        assertNotNull(headers.getValuesAsList("UserID").getFirst(), "Response should contain UserID header");
    }

    @Test
    @Order(4)
    @DisplayName("GET /users works")
    void testGetUsers_whenValidJWTProvided_returnsUsers() {
        // Arrange
        var headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setBearerAuth(authorizationToken);

        var request = new HttpEntity<>(headers);

        // Act
        var response = testRestTemplate.exchange("/users", HttpMethod.GET, request, new ParameterizedTypeReference<List<UserRest>>() {
        });

        // Assert
        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode(), "HTTP Status code 200 OK");
        assertEquals(1, response.getBody().size(), "There should be exactly one user");
    }
}
