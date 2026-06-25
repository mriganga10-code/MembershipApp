package com.firstclub.subscriptions.memberships.config;

import com.firstclub.subscriptions.memberships.dao.UserDao;
import com.firstclub.subscriptions.memberships.dao.UserStatsDao;
import com.firstclub.subscriptions.memberships.entity.User;
import com.firstclub.subscriptions.memberships.entity.UserStats;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@Order(2)
public class DemoDataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final UserDao userDao;
    private final UserStatsDao userStatsDao;

    public DemoDataSeeder(final UserDao userDao, final UserStatsDao userStatsDao) {
        this.userDao = userDao;
        this.userStatsDao = userStatsDao;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seed() {
        if (userDao.count() > 0) {
            return;
        }
        log.info("Seeding demo users...");
        createUser("Rahul Sharma", "rahul@firstclub.com", null, 2, new BigDecimal("3000"));
        createUser("Priya Patel", "priya@firstclub.com", "PREMIUM", 8, new BigDecimal("12000"));
        log.info("Demo users seeded.");
    }

    private void createUser(final String name, final String email, final String cohort,
                            final int totalOrders, final BigDecimal monthlyValue) {
        final User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setCohort(cohort);
        final User saved = userDao.save(user);

        final UserStats stats = new UserStats();
        stats.setUser(saved);
        stats.setTotalOrders(totalOrders);
        stats.setMonthlyOrderValue(monthlyValue);
        userStatsDao.save(stats);
    }
}
