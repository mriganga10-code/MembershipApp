package com.firstclub.subscriptions.memberships.entity;

import com.firstclub.subscriptions.memberships.enums.TierLevel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "membership_tier")
@Getter
@Setter
public class MembershipTier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "tier_level", nullable = false, unique = true, length = 20)
    private TierLevel tierLevel;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "tier_rank", nullable = false, unique = true)
    private int rank;

    @Column(nullable = false)
    private boolean active = true;
}