package org.ikigaidigital.domain.model;

@FunctionalInterface
interface InterestPlan {

    int MONTHS_PER_YEAR = 12;

    double monthlyInterest(double balance, long ageInDays);
}
