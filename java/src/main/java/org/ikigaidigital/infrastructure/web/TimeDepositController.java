package org.ikigaidigital.infrastructure.web;

import org.ikigaidigital.application.port.in.GetTimeDepositsUseCase;
import org.ikigaidigital.application.port.in.UpdateBalancesUseCase;
import org.ikigaidigital.infrastructure.web.api.TimeDepositsApi;
import org.ikigaidigital.infrastructure.web.response.TimeDepositResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@RestController
public class TimeDepositController implements TimeDepositsApi {

    private final GetTimeDepositsUseCase getTimeDepositsUseCase;
    private final UpdateBalancesUseCase updateBalancesUseCase;
    private final Clock clock;

    public TimeDepositController(GetTimeDepositsUseCase getTimeDepositsUseCase,
                                 UpdateBalancesUseCase updateBalancesUseCase,
                                 Clock clock) {
        this.getTimeDepositsUseCase = getTimeDepositsUseCase;
        this.updateBalancesUseCase = updateBalancesUseCase;
        this.clock = clock;
    }

    @Override
    public List<TimeDepositResponse> getTimeDeposits() {
        return getTimeDepositsUseCase.getTimeDeposits().stream()
                .map(TimeDepositResponse::from)
                .toList();
    }

    @Override
    public void updateBalances(@Nullable LocalDate asOfDate) {
        updateBalancesUseCase.updateBalances(asOfDate != null ? asOfDate : LocalDate.now(clock));
    }
}
