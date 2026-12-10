package org.ikigaidigital.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class TimeDeposit {

    private static final int DAYS_WITHOUT_INTEREST = 30;
    private static final int CENT_DECIMAL_PLACES = 2;

    private final int id;
    private final String planType;
    private Double balance;
    private final LocalDate openedDate;
    private LocalDate lastInterestAppliedDate;
    private final List<Withdrawal> withdrawals;

    public TimeDeposit(int id, String planType, Double balance, LocalDate openedDate) {
        this(id, planType, balance, openedDate, null);
    }

    public TimeDeposit(int id, String planType, Double balance, LocalDate openedDate,
                       LocalDate lastInterestAppliedDate) {
        this(id, planType, balance, openedDate, lastInterestAppliedDate, List.of());
    }

    public TimeDeposit(int id, String planType, Double balance, LocalDate openedDate,
                       LocalDate lastInterestAppliedDate, List<Withdrawal> withdrawals) {
        this.id = id;
        this.planType = planType;
        this.balance = balance;
        this.openedDate = openedDate;
        this.lastInterestAppliedDate = lastInterestAppliedDate;
        this.withdrawals = List.copyOf(withdrawals);
    }

    public int getId() {
        return id;
    }

    public String getPlanType() {
        return planType;
    }

    public Double getBalance() {
        return balance;
    }

    public LocalDate getOpenedDate() {
        return openedDate;
    }

    public LocalDate getLastInterestAppliedDate() {
        return lastInterestAppliedDate;
    }

    public List<Withdrawal> getWithdrawals() {
        return withdrawals;
    }

    public void applyMonthlyInterest(LocalDate asOfDate) {
        double interest = monthlyInterest(asOfDate);
        balance += roundToCents(interest);
        if (interest > 0) {
            lastInterestAppliedDate = asOfDate;
        }
    }

    private double monthlyInterest(LocalDate asOfDate) {
        long ageInDays = ChronoUnit.DAYS.between(openedDate, asOfDate);
        if (ageInDays <= DAYS_WITHOUT_INTEREST) {
            return 0;
        }
        return InterestPlans.forType(planType).monthlyInterest(balance, ageInDays);
    }

    private static double roundToCents(double amount) {
        return new BigDecimal(amount).setScale(CENT_DECIMAL_PLACES, RoundingMode.HALF_UP).doubleValue();
    }
}
