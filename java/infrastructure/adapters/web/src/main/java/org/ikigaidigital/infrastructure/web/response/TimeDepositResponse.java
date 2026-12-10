package org.ikigaidigital.infrastructure.web.response;

import org.ikigaidigital.domain.model.TimeDeposit;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

public record TimeDepositResponse(
        int id,
        String planType,
        BigDecimal balance,
        LocalDate openedDate,
        LocalDate lastInterestAppliedDate,
        List<WithdrawalResponse> withdrawals) {

    private static final int MONEY_DECIMAL_PLACES = 2;

    public static TimeDepositResponse from(TimeDeposit timeDeposit) {
        return new TimeDepositResponse(
                timeDeposit.getId(),
                timeDeposit.getPlanType(),
                BigDecimal.valueOf(timeDeposit.getBalance()).setScale(MONEY_DECIMAL_PLACES, RoundingMode.HALF_UP),
                timeDeposit.getOpenedDate(),
                timeDeposit.getLastInterestAppliedDate(),
                timeDeposit.getWithdrawals().stream().map(WithdrawalResponse::from).toList());
    }
}
