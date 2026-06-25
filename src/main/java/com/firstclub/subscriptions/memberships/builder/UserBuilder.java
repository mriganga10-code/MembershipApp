package com.firstclub.subscriptions.memberships.builder;

import com.firstclub.subscriptions.memberships.dao.UserDao;
import com.firstclub.subscriptions.memberships.entity.User;
import com.firstclub.subscriptions.memberships.exception.ResourceNotFoundException;

import org.springframework.stereotype.Component;

@Component
public class UserBuilder {

    private final UserDao userDao;

    public UserBuilder(final UserDao userDao) {
        this.userDao = userDao;
    }

    public User requireUser(final Long userId) {
        return userDao.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }
}
