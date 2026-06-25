package com.firstclub.subscriptions.memberships.entity;

import com.firstclub.subscriptions.memberships.enums.CriteriaType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(
        name = "tier_criteria",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_tier_criteria_type",
                columnNames = {"tier_id", "criteria_type"}
        )
)
@Getter
@Setter
public class TierCriteria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tier_id", nullable = false)
    private MembershipTier tier;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "criteria_type", nullable = false, length = 30)
    private CriteriaType criteriaType;

    @Column(name = "threshold_value", nullable = false, length = 50)
    private String thresholdValue;

    @Column(nullable = false)
    private boolean active = true;
}