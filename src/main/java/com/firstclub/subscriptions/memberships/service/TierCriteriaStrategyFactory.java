package com.firstclub.subscriptions.memberships.service;

import com.firstclub.subscriptions.memberships.enums.CriteriaType;
import com.firstclub.subscriptions.memberships.exception.CatalogException;

import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Resolves the right TierCriteriaStrategy for a CriteriaType. Spring injects every
 * strategy bean; the factory indexes them by their declared type. Adding a new
 * criterion type = add a new enum constant + a new strategy @Component. No edits here.
 */
@Component
public class TierCriteriaStrategyFactory {

    private final Map<CriteriaType, TierCriteriaStrategy> strategies = new EnumMap<>(CriteriaType.class);

    public TierCriteriaStrategyFactory(final List<TierCriteriaStrategy> strategyBeans) {
        for (final TierCriteriaStrategy strategy : strategyBeans) {
            strategies.put(strategy.getType(), strategy);
        }
    }

    public TierCriteriaStrategy getStrategy(final CriteriaType type) {
        final TierCriteriaStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new CatalogException("No strategy registered for criteria type: " + type);
        }
        return strategy;
    }
}
