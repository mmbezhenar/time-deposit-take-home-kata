package org.ikigaidigital;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Testcontainers
class TimeDepositApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private JdbcClient jdbcClient;

    @TestBean
    private Clock clock;

    static Clock clock() {
        return Clock.fixed(Instant.parse("2025-01-15T12:00:00Z"), ZoneOffset.UTC);
    }

    @BeforeEach
    void emptyTheTables() {
        jdbcClient.sql("TRUNCATE time_deposits, withdrawals").update();
    }

    @Test
    void listsEveryTimeDepositWithItsWithdrawalsOrderedById() {
        jdbcClient.sql("""
                INSERT INTO time_deposits (id, plan_type, opened_date, last_interest_applied_date, balance) VALUES
                    (3, 'premium', '2023-12-01', NULL, 30000.00),
                    (2, 'student', '2024-01-15', '2024-06-30', 20050.25),
                    (1, 'basic', '2024-06-01', NULL, 10000.00)
                """).update();
        jdbcClient.sql("""
                INSERT INTO withdrawals (id, time_deposit_id, amount, date) VALUES
                    (12, 1, 75.00, '2024-06-10'),
                    (11, 2, 250.50, '2024-03-01'),
                    (10, 2, 100.00, '2024-02-01')
                """).update();

        restTestClient.get().uri("/api/v1/time-deposits")
                .exchange()
                .expectStatus().isOk()
                .expectBody().json("""
                        [
                          {
                            "id": 1,
                            "planType": "basic",
                            "balance": 10000.00,
                            "openedDate": "2024-06-01",
                            "lastInterestAppliedDate": null,
                            "withdrawals": [
                              {"amount": 75.00, "date": "2024-06-10"}
                            ]
                          },
                          {
                            "id": 2,
                            "planType": "student",
                            "balance": 20050.25,
                            "openedDate": "2024-01-15",
                            "lastInterestAppliedDate": "2024-06-30",
                            "withdrawals": [
                              {"amount": 100.00, "date": "2024-02-01"},
                              {"amount": 250.50, "date": "2024-03-01"}
                            ]
                          },
                          {
                            "id": 3,
                            "planType": "premium",
                            "balance": 30000.00,
                            "openedDate": "2023-12-01",
                            "lastInterestAppliedDate": null,
                            "withdrawals": []
                          }
                        ]
                        """, JsonCompareMode.STRICT);
    }

    @Test
    void addsAMonthOfInterestToEveryDepositThatEarnsItAsOfTheGivenDate() {
        jdbcClient.sql("""
                INSERT INTO time_deposits (id, plan_type, opened_date, last_interest_applied_date, balance) VALUES
                    (1, 'basic', '2024-03-22', NULL, 10000.00),
                    (2, 'student', '2023-05-27', '2024-05-31', 20000.00),
                    (3, 'premium', '2024-03-22', NULL, 30000.00)
                """).update();
        jdbcClient.sql("""
                INSERT INTO withdrawals (id, time_deposit_id, amount, date) VALUES
                    (10, 1, 75.00, '2024-06-10')
                """).update();

        restTestClient.post().uri("/api/v1/time-deposits/update-balances?asOfDate=2024-06-30")
                .exchange()
                .expectStatus().isNoContent();

        restTestClient.get().uri("/api/v1/time-deposits")
                .exchange()
                .expectBody().json("""
                        [
                          {
                            "id": 1,
                            "planType": "basic",
                            "balance": 10008.33,
                            "openedDate": "2024-03-22",
                            "lastInterestAppliedDate": "2024-06-30",
                            "withdrawals": [
                              {"amount": 75.00, "date": "2024-06-10"}
                            ]
                          },
                          {
                            "id": 2,
                            "planType": "student",
                            "balance": 20000.00,
                            "openedDate": "2023-05-27",
                            "lastInterestAppliedDate": "2024-05-31",
                            "withdrawals": []
                          },
                          {
                            "id": 3,
                            "planType": "premium",
                            "balance": 30125.00,
                            "openedDate": "2024-03-22",
                            "lastInterestAppliedDate": "2024-06-30",
                            "withdrawals": []
                          }
                        ]
                        """, JsonCompareMode.STRICT);
    }

    @Test
    void countsTheAgeOfDepositsToTodayWhenNoDateIsGiven() {
        jdbcClient.sql("""
                INSERT INTO time_deposits (id, plan_type, opened_date, last_interest_applied_date, balance) VALUES
                    (1, 'basic', '2024-12-15', NULL, 10000.00)
                """).update();

        restTestClient.post().uri("/api/v1/time-deposits/update-balances")
                .exchange()
                .expectStatus().isNoContent();

        restTestClient.get().uri("/api/v1/time-deposits")
                .exchange()
                .expectBody().json("""
                        [
                          {
                            "id": 1,
                            "planType": "basic",
                            "balance": 10008.33,
                            "openedDate": "2024-12-15",
                            "lastInterestAppliedDate": "2025-01-15",
                            "withdrawals": []
                          }
                        ]
                        """, JsonCompareMode.STRICT);
    }

    @Test
    void printsALargeBalanceAsAPlainDecimalWithTwoPlaces() {
        jdbcClient.sql("""
                INSERT INTO time_deposits (id, plan_type, opened_date, last_interest_applied_date, balance) VALUES
                    (1, 'basic', '2024-06-01', NULL, 12345678.90)
                """).update();

        restTestClient.get().uri("/api/v1/time-deposits")
                .exchange()
                .expectBody(String.class)
                .value(body -> assertThat(body).contains("\"balance\":12345678.90"));
    }
}
