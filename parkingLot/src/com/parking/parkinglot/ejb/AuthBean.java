package com.parking.parkinglot.ejb;

import com.parking.parkinglot.entities.RememberMeToken;
import com.parking.parkinglot.entities.User;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;

/** Authenticates users and manages persistent remember-me tokens in the database. */
@Stateless
public class AuthBean {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public record AuthenticatedUser(String username, Set<String> groups) {
    }

    @PersistenceContext
    EntityManager entityManager;

    @Inject
    PasswordBean passwordBean;

    public AuthenticatedUser authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null) {
            return null;
        }
        User user = findUser(username);
        String candidateHash = passwordBean.convertToSha256(password);
        if (user == null || user.getPassword() == null || candidateHash == null || !MessageDigest.isEqual(
                candidateHash.getBytes(StandardCharsets.UTF_8),
                user.getPassword().getBytes(StandardCharsets.UTF_8))) {
            return null;
        }
        return withGroups(user);
    }

    public String createRememberMeToken(String username, long ttlMillis) {
        long now = System.currentTimeMillis();
        entityManager.createQuery("DELETE FROM RememberMeToken t WHERE t.expiresAt < :now")
                .setParameter("now", now)
                .executeUpdate();

        byte[] bytes = new byte[32];
        SECURE_RANDOM.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        entityManager.persist(new RememberMeToken(hashToken(rawToken), username, now + ttlMillis));
        return rawToken;
    }

    public AuthenticatedUser validateRememberMeToken(String rawToken) {
        String tokenHash = hashToken(rawToken);
        if (tokenHash == null) {
            return null;
        }
        RememberMeToken token = entityManager.createQuery(
                        "SELECT t FROM RememberMeToken t WHERE t.tokenHash = :hash", RememberMeToken.class)
                .setParameter("hash", tokenHash)
                .getResultStream().findFirst().orElse(null);
        if (token == null) {
            return null;
        }
        User user = token.getExpiresAt() >= System.currentTimeMillis() ? findUser(token.getUsername()) : null;
        if (user == null) {
            entityManager.remove(token);
            return null;
        }
        return withGroups(user);
    }

    public void deleteRememberMeToken(String rawToken) {
        String tokenHash = hashToken(rawToken);
        if (tokenHash != null) {
            entityManager.createQuery("DELETE FROM RememberMeToken t WHERE t.tokenHash = :hash")
                    .setParameter("hash", tokenHash)
                    .executeUpdate();
        }
    }

    private String hashToken(String rawToken) {
        return rawToken == null || rawToken.isBlank() ? null : passwordBean.convertToSha256(rawToken);
    }

    private User findUser(String username) {
        return entityManager.createQuery("SELECT u FROM User u WHERE u.username = :username", User.class)
                .setParameter("username", username)
                .getResultStream().findFirst().orElse(null);
    }

    private AuthenticatedUser withGroups(User user) {
        Set<String> groups = new HashSet<>(entityManager.createQuery(
                        "SELECT g.userGroup FROM UserGroup g WHERE g.username = :username", String.class)
                .setParameter("username", user.getUsername())
                .getResultList());
        return new AuthenticatedUser(user.getUsername(), groups);
    }
}
