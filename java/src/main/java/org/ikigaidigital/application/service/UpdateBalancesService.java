package org.ikigaidigital.application.service;

import org.ikigaidigital.application.port.in.UpdateBalancesUseCase;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.model.TimeDeposit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;

public class UpdateBalancesService implements UpdateBalancesUseCase {

    private static final Logger log = LoggerFactory.getLogger(UpdateBalancesService.class);

    private final TimeDepositRepository timeDepositRepository;
    private final TimeDepositCalculator timeDepositCalculator;

    public UpdateBalancesService(TimeDepositRepository timeDepositRepository,
                                 TimeDepositCalculator timeDepositCalculator) {
        this.timeDepositRepository = timeDepositRepository;
        this.timeDepositCalculator = timeDepositCalculator;
    }

    @Override
    public void updateBalances(LocalDate asOfDate) {
        List<TimeDeposit> timeDeposits = timeDepositRepository.findAll();
        timeDepositCalculator.updateBalance(timeDeposits, asOfDate);
        int changedTimeDeposits = timeDepositRepository.updateAll(timeDeposits);
        log.info("Updated balances as of {}: {} of {} time deposits changed",
                asOfDate, changedTimeDeposits, timeDeposits.size());
    }
}
