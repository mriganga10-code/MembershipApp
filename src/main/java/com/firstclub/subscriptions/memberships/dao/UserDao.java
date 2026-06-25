package com.firstclub.subscriptions.memberships.dao;

import com.firstclub.subscriptions.memberships.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserDao extends JpaRepository<User, Long> {
}
