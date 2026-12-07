package com.parking.parkinglot.ejb;

import com.parking.parkinglot.common.UserDto;
import com.parking.parkinglot.entities.User;
import com.parking.parkinglot.entities.UserGroup;
import jakarta.ejb.EJBException;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.validation.Validator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;

@Stateless
public class UsersBean {

    private static final Logger LOG = Logger.getLogger(UsersBean.class.getName());

    @PersistenceContext
    EntityManager entityManager;

    @Inject
    PasswordBean passwordBean;

    @Inject
    Validator validator;

    public boolean isValidEmail(String email) {
        User user = new User();
        user.setEmail(email);
        return validator.validateProperty(user, "email").isEmpty();
    }

    public List<UserDto> findAllUsers() {
        LOG.info("findAllUsers");
        try {
            TypedQuery<User> typedQuery = entityManager.createQuery("SELECT u FROM User u", User.class);
            List<User> users = typedQuery.getResultList();
            return copyUsersToDto(users);
        } catch (Exception ex) {
            throw new EJBException(ex);
        }

    }

    public List<String> findUsernamesByUserIds(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return new ArrayList<>();
        }
        return entityManager.createQuery(
                        "SELECT u.username FROM User u WHERE u.id IN :ids ORDER BY u.id", String.class)
                .setParameter("ids", userIds)
                .getResultList();
    }

    public UserDto findById(Long userId) {
        User user = entityManager.find(User.class, userId);
        return user == null ? null : new UserDto(user.getId(), user.getUsername(), user.getEmail());
    }

    private List<UserDto> copyUsersToDto(List<User> users) {
        List<UserDto> userDtoList = new ArrayList<>();
        for (User user : users) {
            UserDto userDto = new UserDto(
                    user.getId(),
                    user.getUsername(),
                    user.getEmail()
            );
            userDtoList.add(userDto);
        }
        return userDtoList;
    }

    public void createUser(String username, String email, String password, Collection<String> groups) {
        LOG.info("createUser");
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setEmail(email);
        if (password != null && !password.isBlank()) {
            newUser.setPassword(passwordBean.convertToSha256(password));
        } else {
            throw new IllegalArgumentException("Password is required");
        }
        entityManager.persist(newUser);
        assignGroupsToUser(username, groups);
    }

    public void updateUser(Long userId, String username, String email, String password) {
        User user = entityManager.find(User.class, userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }
        String oldUsername = user.getUsername();
        user.setUsername(username);
        user.setEmail(email);
        if (!oldUsername.equals(username)) {
            entityManager.createQuery("UPDATE UserGroup g SET g.username = :newUsername WHERE g.username = :oldUsername")
                    .setParameter("newUsername", username)
                    .setParameter("oldUsername", oldUsername)
                    .executeUpdate();
        }
        if (password != null && !password.isBlank()) {
            user.setPassword(passwordBean.convertToSha256(password));
        }
    }

    private void assignGroupsToUser(String username, Collection<String> groups) {
        LOG.info("assignGroupsToUser");
        if (groups == null) {
            return;
        }
        for (String group : groups) {
            UserGroup userGroup = new UserGroup();
            userGroup.setUsername(username);
            userGroup.setUserGroup(group);
            entityManager.persist(userGroup);
        }
    }
}
