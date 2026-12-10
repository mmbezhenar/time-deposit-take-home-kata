package org.ikigaidigital.domain.model;

@FunctionalInterface
interface InterestPlan {

    int MONTHS_PER_YEAR = 12;

    double monthlyInterest(double balance, long ageInDays);

    static double oneMonthOfInterest(double balance, double annualRate) {
        return balance * annualRate / MONTHS_PER_YEAR;
    }
}
