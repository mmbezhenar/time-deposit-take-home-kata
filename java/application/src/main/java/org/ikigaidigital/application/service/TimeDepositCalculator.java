package org.ikigaidigital.application.service;

import org.ikigaidigital.domain.model.TimeDeposit;

import java.time.LocalDate;
import java.util.List;

public class TimeDepositCalculator {

    public void updateBalance(List<TimeDeposit> deposits, LocalDate asOfDate) {
        deposits.forEach(deposit -> deposit.applyMonthlyInterest(asOfDate));
    }
}
