package org.ikigaidigital.infrastructure.config;

import org.ikigaidigital.application.port.in.GetTimeDepositsUseCase;
import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.application.service.GetTimeDepositsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public GetTimeDepositsUseCase getTimeDepositsUseCase(TimeDepositRepository timeDepositRepository) {
        return new GetTimeDepositsService(timeDepositRepository);
    }
}
