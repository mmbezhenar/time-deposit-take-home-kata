package org.ikigaidigital.domain.model;

final class BasicPlan implements InterestPlan {

    private static final double ANNUAL_RATE = 0.01;

    @Override
    public double monthlyInterest(double balance, long ageInDays) {
        return InterestPlan.oneMonthOfInterest(balance, ANNUAL_RATE);
    }
}
