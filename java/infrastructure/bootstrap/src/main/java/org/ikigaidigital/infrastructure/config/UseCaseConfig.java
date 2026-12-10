package org.ikigaidigital.infrastructure.config;

import org.ikigaidigital.application.port.in.GetTimeDepositsUseCase;
import org.ikigaidigital.application.port.in.UpdateBalancesUseCase;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.application.service.GetTimeDepositsService;
import org.ikigaidigital.application.service.TimeDepositCalculator;
import org.ikigaidigital.application.service.UpdateBalancesService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public GetTimeDepositsUseCase getTimeDepositsUseCase(TimeDepositRepository timeDepositRepository) {
        return new GetTimeDepositsService(timeDepositRepository);
    }

    @Bean
    public UpdateBalancesUseCase updateBalancesUseCase(TimeDepositRepository timeDepositRepository) {
        return new UpdateBalancesService(timeDepositRepository, new TimeDepositCalculator());
    }
}
