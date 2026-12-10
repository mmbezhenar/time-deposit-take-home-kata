package org.ikigaidigital.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TimeDepositTest {

    private static final LocalDate OPENED_DATE = LocalDate.of(2024, 1, 1);
    private static final Withdrawal WITHDRAWAL = new Withdrawal(new BigDecimal("75.00"), LocalDate.of(2024, 1, 10));

    @Test
    void keepsItsOwnCopyOfTheWithdrawals() {
        List<Withdrawal> withdrawals = new ArrayList<>(List.of(WITHDRAWAL));
        TimeDeposit timeDeposit = new TimeDeposit(1, "basic", 10000.00, OPENED_DATE, null, withdrawals);

        withdrawals.clear();

        assertThat(timeDeposit.getWithdrawals()).containsExactly(WITHDRAWAL);
    }

    @Test
    void doesNotLetItsWithdrawalsBeChangedFromOutside() {
        List<Withdrawal> withdrawals = new ArrayList<>(List.of(WITHDRAWAL));
        TimeDeposit timeDeposit = new TimeDeposit(1, "basic", 10000.00, OPENED_DATE, null, withdrawals);

        assertThatThrownBy(() -> timeDeposit.getWithdrawals().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
