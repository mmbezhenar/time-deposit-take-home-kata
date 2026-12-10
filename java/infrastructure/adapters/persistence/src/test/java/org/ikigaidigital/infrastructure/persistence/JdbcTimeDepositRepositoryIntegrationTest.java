package org.ikigaidigital.infrastructure.persistence;

import org.ikigaidigital.domain.model.TimeDeposit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureDataSourceInitialization;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

@JdbcTest
@AutoConfigureDataSourceInitialization
@Import(JdbcTimeDepositRepository.class)
@Testcontainers
class JdbcTimeDepositRepositoryIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    private JdbcTimeDepositRepository repository;

    @Autowired
    private JdbcClient jdbcClient;

    @Test
    void findsTimeDepositsOrderedByIdWithoutTheirWithdrawals() {
        jdbcClient.sql("""
                INSERT INTO time_deposits (id, plan_type, opened_date, last_interest_applied_date, balance) VALUES
                    (2, 'student', '2024-01-15', '2024-06-30', 20050.25),
                    (1, 'basic', '2024-06-01', NULL, 10000.00)
                """).update();
        jdbcClient.sql("""
                INSERT INTO withdrawals (id, time_deposit_id, amount, date) VALUES
                    (10, 1, 75.00, '2024-06-10')
                """).update();

        assertThat(repository.findAll())
                .extracting(TimeDeposit::getId, TimeDeposit::getPlanType, TimeDeposit::getBalance,
                        TimeDeposit::getOpenedDate, TimeDeposit::getLastInterestAppliedDate,
                        TimeDeposit::getWithdrawals)
                .containsExactly(
                        tuple(1, "basic", 10000.00, LocalDate.of(2024, 6, 1), null, List.of()),
                        tuple(2, "student", 20050.25, LocalDate.of(2024, 1, 15), LocalDate.of(2024, 6, 30),
                                List.of()));
    }

    @Test
    void writesBackOnlyTheTimeDepositsThatChangedAndCountsThem() {
        jdbcClient.sql("""
                INSERT INTO time_deposits (id, plan_type, opened_date, last_interest_applied_date, balance) VALUES
                    (1, 'basic', '2024-03-22', NULL, 10000.00),
                    (2, 'student', '2023-05-27', '2024-05-31', 20000.00),
                    (3, 'premium', '2024-03-22', NULL, 30000.00)
                """).update();

        int changedTimeDeposits = repository.updateAll(List.of(
                new TimeDeposit(1, "basic", 10008.33, LocalDate.of(2024, 3, 22), LocalDate.of(2024, 6, 30)),
                new TimeDeposit(2, "student", 20000.00, LocalDate.of(2023, 5, 27), LocalDate.of(2024, 5, 31)),
                new TimeDeposit(3, "premium", 30125.00, LocalDate.of(2024, 3, 22), LocalDate.of(2024, 6, 30))));

        assertThat(changedTimeDeposits).isEqualTo(2);
        assertThat(repository.findAll())
                .extracting(TimeDeposit::getId, TimeDeposit::getBalance, TimeDeposit::getLastInterestAppliedDate)
                .containsExactly(
                        tuple(1, 10008.33, LocalDate.of(2024, 6, 30)),
                        tuple(2, 20000.00, LocalDate.of(2024, 5, 31)),
                        tuple(3, 30125.00, LocalDate.of(2024, 6, 30)));
    }

    @Test
    void writesBackATimeDepositWhoseOnlyChangeIsItsFirstInterestDate() {
        jdbcClient.sql("""
                INSERT INTO time_deposits (id, plan_type, opened_date, balance) VALUES
                    (1, 'basic', '2024-03-22', 0.01)
                """).update();

        int changedTimeDeposits = repository.updateAll(List.of(
                new TimeDeposit(1, "basic", 0.01, LocalDate.of(2024, 3, 22), LocalDate.of(2024, 6, 30))));

        assertThat(changedTimeDeposits).isEqualTo(1);
        assertThat(repository.findAll())
                .extracting(TimeDeposit::getBalance, TimeDeposit::getLastInterestAppliedDate)
                .containsExactly(tuple(0.01, LocalDate.of(2024, 6, 30)));
    }

    @Test
    void writesNothingWhenThereAreNoTimeDeposits() {
        assertThat(repository.updateAll(List.of())).isZero();
    }

    @SpringBootConfiguration
    static class TestApplication {
    }
}
