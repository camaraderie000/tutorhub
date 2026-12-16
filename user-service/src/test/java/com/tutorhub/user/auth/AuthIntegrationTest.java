package com.tutorhub.user.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.SignedJWT;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class AuthIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    private static final Path KEY_FILE = writeTestKey();

    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        registry.add("jwt.private-key-path", () -> KEY_FILE.toString());
    }

    @Autowired
    TestRestTemplate rest;

    @Test
    @SuppressWarnings("unchecked")
    void loginReturnsJwtSignedWithPublishedKey() throws Exception {
        Map<String, Object> tokens = login(registerStudent());

        SignedJWT jwt = SignedJWT.parse((String) tokens.get("accessToken"));
        JWKSet jwks = JWKSet.parse(rest.getForObject("/.well-known/jwks.json", String.class));
        RSAKey key = (RSAKey) jwks.getKeyByKeyId(jwt.getHeader().getKeyID());

        assertTrue(jwt.verify(new RSASSAVerifier(key)));
        assertEquals(List.of("STUDENT"), jwt.getJWTClaimsSet().getStringListClaim("roles"));
        assertEquals("Ann", jwt.getJWTClaimsSet().getStringClaim("name"));
    }

    @Test
    void duplicateEmailIsRejected() {
        String email = registerStudent();
        assertEquals(HttpStatus.CONFLICT, register(email, "STUDENT").getStatusCode());
    }

    @Test
    void adminRoleCannotBeRegistered() {
        assertEquals(HttpStatus.BAD_REQUEST, register(UUID.randomUUID() + "@test.com", "ADMIN").getStatusCode());
    }

    @Test
    void wrongPasswordIsRejected() {
        String email = registerStudent();
        var response = post("/auth/login", Map.of("email", email, "password", "wrong-password"));
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    void refreshRotatesToken() {
        String r1 = (String) login(registerStudent()).get("refreshToken");
        var response = post("/auth/refresh", Map.of("refreshToken", r1));
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotEquals(r1, response.getBody().get("refreshToken"));
    }

    @Test
    void reuseOfRotatedRefreshTokenRevokesWholeFamily() {
        String r1 = (String) login(registerStudent()).get("refreshToken");

        var rotated = post("/auth/refresh", Map.of("refreshToken", r1));
        assertEquals(HttpStatus.OK, rotated.getStatusCode());
        String r2 = (String) rotated.getBody().get("refreshToken");

        assertEquals(HttpStatus.UNAUTHORIZED, post("/auth/refresh", Map.of("refreshToken", r1)).getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, post("/auth/refresh", Map.of("refreshToken", r2)).getStatusCode());
    }

    private String registerStudent() {
        String email = UUID.randomUUID() + "@test.com";
        assertEquals(HttpStatus.CREATED, register(email, "STUDENT").getStatusCode());
        return email;
    }

    private ResponseEntity<Map> register(String email, String role) {
        return post("/auth/register", Map.of("email", email, "password", "password123", "name", "Ann", "role", role));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> login(String email) {
        var response = post("/auth/login", Map.of("email", email, "password", "password123"));
        assertEquals(HttpStatus.OK, response.getStatusCode());
        return response.getBody();
    }

    private ResponseEntity<Map> post(String path, Object body) {
        return rest.postForEntity(path, body, Map.class);
    }

    private static Path writeTestKey() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            byte[] der = generator.generateKeyPair().getPrivate().getEncoded();
            String pem = "-----BEGIN PRIVATE KEY-----\n"
                    + Base64.getMimeEncoder(64, "\n".getBytes()).encodeToString(der)
                    + "\n-----END PRIVATE KEY-----\n";
            Path file = Files.createTempFile("test-key", ".pem");
            Files.writeString(file, pem);
            file.toFile().deleteOnExit();
            return file;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}