package org.ikigaidigital.infrastructure.web.response;

import org.ikigaidigital.domain.model.Withdrawal;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WithdrawalResponse(BigDecimal amount, LocalDate date) {

    public static WithdrawalResponse from(Withdrawal withdrawal) {
        return new WithdrawalResponse(withdrawal.amount(), withdrawal.date());
    }
}
