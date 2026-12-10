package org.ikigaidigital.infrastructure.web;

import org.ikigaidigital.application.port.in.GetTimeDepositsUseCase;
import org.ikigaidigital.infrastructure.web.api.TimeDepositsApi;
import org.ikigaidigital.infrastructure.web.response.TimeDepositResponse;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TimeDepositController implements TimeDepositsApi {

    private final GetTimeDepositsUseCase getTimeDepositsUseCase;

    public TimeDepositController(GetTimeDepositsUseCase getTimeDepositsUseCase) {
        this.getTimeDepositsUseCase = getTimeDepositsUseCase;
    }

    @Override
    public List<TimeDepositResponse> getTimeDeposits() {
        return getTimeDepositsUseCase.getTimeDeposits().stream()
                .map(TimeDepositResponse::from)
                .toList();
    }
}
