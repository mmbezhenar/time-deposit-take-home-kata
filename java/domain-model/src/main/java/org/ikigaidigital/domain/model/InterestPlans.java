package org.ikigaidigital.domain.model;

import java.util.Map;

final class InterestPlans {

    private static final InterestPlan NO_INTEREST = (balance, ageInDays) -> 0;
    private static final Map<String, InterestPlan> PLANS_BY_TYPE = Map.of(
            "basic", new BasicPlan(),
            "student", new StudentPlan(),
            "premium", new PremiumPlan());

    private InterestPlans() {
    }

    static InterestPlan forType(String planType) {
        return PLANS_BY_TYPE.getOrDefault(planType, NO_INTEREST);
    }
}
