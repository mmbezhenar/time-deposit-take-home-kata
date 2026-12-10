package org.ikigaidigital.domain.model;

final class StudentPlan implements InterestPlan {

    private static final double ANNUAL_RATE = 0.03;
    private static final int INTEREST_STOPS_AT_DAYS = 366;

    @Override
    public double monthlyInterest(double balance, long ageInDays) {
        return ageInDays < INTEREST_STOPS_AT_DAYS ? InterestPlan.oneMonthOfInterest(balance, ANNUAL_RATE) : 0;
    }
}
