package org.ikigaidigital.infrastructure.web.response;

import org.ikigaidigital.domain.model.TimeDeposit;

import java.time.LocalDate;
import java.util.List;

public record TimeDepositResponse(
        int id,
        String planType,
        double balance,
        LocalDate openedDate,
        LocalDate lastInterestAppliedDate,
        List<WithdrawalResponse> withdrawals) {

    public static TimeDepositResponse from(TimeDeposit timeDeposit) {
        return new TimeDepositResponse(
                timeDeposit.getId(),
                timeDeposit.getPlanType(),
                timeDeposit.getBalance(),
                timeDeposit.getOpenedDate(),
                timeDeposit.getLastInterestAppliedDate(),
                timeDeposit.getWithdrawals().stream().map(WithdrawalResponse::from).toList());
    }
}
