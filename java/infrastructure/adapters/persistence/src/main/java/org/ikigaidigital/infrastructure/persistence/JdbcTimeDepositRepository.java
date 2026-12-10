package org.ikigaidigital.infrastructure.persistence;

import org.ikigaidigital.application.port.out.TimeDepositRepository;
import org.ikigaidigital.domain.model.TimeDeposit;
import org.ikigaidigital.domain.model.Withdrawal;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.SqlArrayValue;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class JdbcTimeDepositRepository implements TimeDepositRepository {

    private static final String SELECT_TIME_DEPOSITS = """
            SELECT id, plan_type, balance, opened_date, last_interest_applied_date
            FROM time_deposits
            ORDER BY id
            """;
    private static final String SELECT_WITHDRAWALS = """
            SELECT time_deposit_id, amount, date
            FROM withdrawals
            ORDER BY id
            """;
    private static final String UPDATE_BALANCES = """
            UPDATE time_deposits
            SET balance = updated.balance,
                last_interest_applied_date = updated.last_interest_applied_date
            FROM unnest(:ids, :balances, :lastInterestAppliedDates)
                AS updated (id, balance, last_interest_applied_date)
            WHERE time_deposits.id = updated.id
              AND (time_deposits.balance, time_deposits.last_interest_applied_date)
                  IS DISTINCT FROM (updated.balance, updated.last_interest_applied_date)
            """;
    private static final String INTEGER_TYPE = "integer";
    private static final String NUMERIC_TYPE = "numeric";
    private static final String DATE_TYPE = "date";

    private final JdbcClient jdbcClient;

    public JdbcTimeDepositRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public List<TimeDeposit> findAll() {
        return findTimeDeposits(Map.of());
    }

    @Override
    public List<TimeDeposit> findAllWithWithdrawals() {
        return findTimeDeposits(findWithdrawalsByTimeDepositId());
    }

    @Override
    public int updateAll(List<TimeDeposit> timeDeposits) {
        return jdbcClient.sql(UPDATE_BALANCES)
                .param("ids", new SqlArrayValue(INTEGER_TYPE, timeDeposits.stream()
                        .map(TimeDeposit::getId)
                        .toArray()))
                .param("balances", new SqlArrayValue(NUMERIC_TYPE, timeDeposits.stream()
                        .map(timeDeposit -> BigDecimal.valueOf(timeDeposit.getBalance()))
                        .toArray()))
                .param("lastInterestAppliedDates", new SqlArrayValue(DATE_TYPE, timeDeposits.stream()
                        .map(TimeDeposit::getLastInterestAppliedDate)
                        .toArray()))
                .update();
    }

    private List<TimeDeposit> findTimeDeposits(Map<Integer, List<Withdrawal>> withdrawalsByTimeDepositId) {
        return jdbcClient.sql(SELECT_TIME_DEPOSITS)
                .query((resultSet, rowNumber) -> toTimeDeposit(resultSet, withdrawalsByTimeDepositId))
                .list();
    }

    private Map<Integer, List<Withdrawal>> findWithdrawalsByTimeDepositId() {
        return jdbcClient.sql(SELECT_WITHDRAWALS)
                .query((resultSet, rowNumber) -> toWithdrawalRow(resultSet))
                .list()
                .stream()
                .collect(Collectors.groupingBy(
                        WithdrawalRow::timeDepositId,
                        Collectors.mapping(WithdrawalRow::withdrawal, Collectors.toList())));
    }

    private static TimeDeposit toTimeDeposit(
            ResultSet resultSet, Map<Integer, List<Withdrawal>> withdrawalsByTimeDepositId) throws SQLException {
        int id = resultSet.getInt("id");
        return new TimeDeposit(
                id,
                resultSet.getString("plan_type"),
                resultSet.getDouble("balance"),
                resultSet.getObject("opened_date", LocalDate.class),
                resultSet.getObject("last_interest_applied_date", LocalDate.class),
                withdrawalsByTimeDepositId.getOrDefault(id, List.of()));
    }

    private static WithdrawalRow toWithdrawalRow(ResultSet resultSet) throws SQLException {
        return new WithdrawalRow(
                resultSet.getInt("time_deposit_id"),
                new Withdrawal(
                        resultSet.getBigDecimal("amount"),
                        resultSet.getObject("date", LocalDate.class)));
    }

    private record WithdrawalRow(int timeDepositId, Withdrawal withdrawal) {
    }
}
