package org.ikigaidigital.domain.model;

final class PremiumPlan implements InterestPlan {

    private static final double ANNUAL_RATE = 0.05;
    private static final int DAYS_WITHOUT_INTEREST = 45;

    @Override
    public double monthlyInterest(double balance, long ageInDays) {
        return ageInDays > DAYS_WITHOUT_INTEREST ? InterestPlan.oneMonthOfInterest(balance, ANNUAL_RATE) : 0;
    }
}
