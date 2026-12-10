package org.ikigaidigital.application.service;

import org.ikigaidigital.application.port.in.GetTimeDepositsUseCase;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.model.TimeDeposit;

import java.util.List;

public class GetTimeDepositsService implements GetTimeDepositsUseCase {

    private final TimeDepositRepository timeDepositRepository;

    public GetTimeDepositsService(TimeDepositRepository timeDepositRepository) {
        this.timeDepositRepository = timeDepositRepository;
    }

    @Override
    public List<TimeDeposit> getTimeDeposits() {
        return timeDepositRepository.findAllWithWithdrawals();
    }
}
