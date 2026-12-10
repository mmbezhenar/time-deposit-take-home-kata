package org.ikigaidigital.application.service;

import org.ikigaidigital.domain.model.TimeDeposit;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TimeDepositCalculatorTest {

    private static final LocalDate AS_OF = LocalDate.of(2024, 6, 30);

    private final TimeDepositCalculator calculator = new TimeDepositCalculator();

    @Nested
    class InterestByPlanAndAge {

        @ParameterizedTest(name = "{0} days old: 10000.00 becomes {1}")
        @CsvSource({
                "29,  10000.00",
                "30,  10000.00",
                "31,  10008.33",
                "366, 10008.33"
        })
        void basicPlanEarnsOnePercentAYearOnceOlderThan30Days(long ageInDays, double expectedBalance) {
            assertThat(balanceAfterUpdate("basic", ageInDays)).isEqualTo(expectedBalance);
        }

        @ParameterizedTest(name = "{0} days old: 10000.00 becomes {1}")
        @CsvSource({
                "30,  10000.00",
                "31,  10025.00",
                "365, 10025.00",
                "366, 10000.00",
                "367, 10000.00"
        })
        void studentPlanEarnsThreePercentAYearFromDay31ToDay365(long ageInDays, double expectedBalance) {
            assertThat(balanceAfterUpdate("student", ageInDays)).isEqualTo(expectedBalance);
        }

        @ParameterizedTest(name = "{0} days old: 10000.00 becomes {1}")
        @CsvSource({
                "44,  10000.00",
                "45,  10000.00",
                "46,  10041.67",
                "366, 10041.67"
        })
        void premiumPlanEarnsFivePercentAYearOnceOlderThan45Days(long ageInDays, double expectedBalance) {
            assertThat(balanceAfterUpdate("premium", ageInDays)).isEqualTo(expectedBalance);
        }

        @ParameterizedTest(name = "plan type \"{0}\" earns nothing")
        @ValueSource(strings = {"gold", "Basic", "STUDENT", "Premium"})
        void planTypesOtherThanTheThreeExactNamesEarnNothing(String planType) {
            TimeDeposit deposit = deposit(planType, 10_000.00, 100);

            calculator.updateBalance(List.of(deposit), AS_OF);

            assertThat(deposit.getBalance()).isEqualTo(10_000.00);
            assertThat(deposit.getLastInterestAppliedDate()).isNull();
        }

        private double balanceAfterUpdate(String planType, long ageInDays) {
            TimeDeposit deposit = deposit(planType, 10_000.00, ageInDays);
            calculator.updateBalance(List.of(deposit), AS_OF);
            return deposit.getBalance();
        }
    }

    @Nested
    class AgeInDays {

        @Test
        void aFullCalendarMonthIsNotEnoughWhenItIsShorterThan31Days() {
            TimeDeposit deposit = new TimeDeposit(1, "basic", 10_000.00, LocalDate.of(2024, 2, 1));

            calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 3, 1));

            assertThat(deposit.getBalance()).isEqualTo(10_000.00);
        }

        @Test
        void studentPlanStillEarnsExactlyOneNonLeapYearAfterOpening() {
            TimeDeposit deposit = new TimeDeposit(1, "student", 10_000.00, LocalDate.of(2023, 1, 1));

            calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 1, 1));

            assertThat(deposit.getBalance()).isEqualTo(10_025.00);
        }

        @Test
        void asOfDateBeforeTheOpeningDateEarnsNothing() {
            TimeDeposit deposit = new TimeDeposit(1, "basic", 10_000.00, LocalDate.of(2024, 6, 30));

            calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 1, 1));

            assertThat(deposit.getBalance()).isEqualTo(10_000.00);
            assertThat(deposit.getLastInterestAppliedDate()).isNull();
        }
    }

    @Nested
    class Rounding {

        @Test
        void onlyTheInterestIsRoundedNotTheBalance() {
            TimeDeposit deposit = deposit("basic", 1_000.125, 100);

            calculator.updateBalance(List.of(deposit), AS_OF);

            assertThat(deposit.getBalance()).isEqualTo(1_000.955);
        }

        @Test
        void interestOfExactlyHalfACentIsRoundedUp() {
            TimeDeposit deposit = deposit("basic", 150.00, 100);

            calculator.updateBalance(List.of(deposit), AS_OF);

            assertThat(deposit.getBalance()).isEqualTo(150.13);
        }

        @Test
        void halfACentThatTheDoubleHoldsJustBelowTheMidpointIsRoundedDown() {
            TimeDeposit deposit = deposit("student", 6.00, 100);

            calculator.updateBalance(List.of(deposit), AS_OF);

            assertThat(deposit.getBalance()).isEqualTo(6.01);
        }

        @ParameterizedTest(name = "{0} plan: {1} becomes {2}")
        @CsvSource({
                "basic,   30.00, 30.02",
                "student, 10.00, 10.02",
                "premium, 42.00, 42.18"
        })
        void interestIsBalanceTimesRateDividedByTwelveInThatOrder(String planType, double balance,
                                                                  double expectedBalance) {
            TimeDeposit deposit = deposit(planType, balance, 100);

            calculator.updateBalance(List.of(deposit), AS_OF);

            assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
        }
    }

    @Nested
    class LastInterestAppliedDate {

        @Test
        void isSetToTheAsOfDateWhenInterestIsEarned() {
            TimeDeposit deposit = deposit("basic", 10_000.00, 100);

            calculator.updateBalance(List.of(deposit), AS_OF);

            assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 6, 30));
        }

        @Test
        void keepsItsPreviousValueWhenNoInterestIsEarned() {
            TimeDeposit deposit = new TimeDeposit(1, "basic", 10_000.00, AS_OF.minusDays(10),
                    LocalDate.of(2024, 5, 31));

            calculator.updateBalance(List.of(deposit), AS_OF);

            assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 5, 31));
        }

        @Test
        void isOverwrittenEvenWhenThePreviousValueIsLaterThanTheAsOfDate() {
            TimeDeposit deposit = new TimeDeposit(1, "basic", 10_000.00, AS_OF.minusDays(100),
                    LocalDate.of(2024, 12, 31));

            calculator.updateBalance(List.of(deposit), AS_OF);

            assertThat(deposit.getBalance()).isEqualTo(10_008.33);
            assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 6, 30));
        }

        @Test
        void isSetEvenWhenTheInterestRoundsToZero() {
            TimeDeposit deposit = deposit("basic", 1.00, 100);

            calculator.updateBalance(List.of(deposit), AS_OF);

            assertThat(deposit.getBalance()).isEqualTo(1.00);
            assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 6, 30));
        }

        @Test
        void staysEmptyForANegativeBalanceWhichStillAccruesNegativeInterest() {
            TimeDeposit deposit = deposit("basic", -1_000.00, 100);

            calculator.updateBalance(List.of(deposit), AS_OF);

            assertThat(deposit.getBalance()).isEqualTo(-1_000.83);
            assertThat(deposit.getLastInterestAppliedDate()).isNull();
        }
    }

    @Nested
    class SeveralDepositsAndRepeatedRuns {

        @Test
        void everyDepositInTheListIsUpdatedOnItsOwnTerms() {
            TimeDeposit basic = new TimeDeposit(1, "basic", 10_000.00, AS_OF.minusDays(100));
            TimeDeposit expiredStudent = new TimeDeposit(2, "student", 20_000.00, AS_OF.minusDays(400));
            TimeDeposit premium = new TimeDeposit(3, "premium", 30_000.00, AS_OF.minusDays(100));
            TimeDeposit student = new TimeDeposit(4, "student", 40_000.00, AS_OF.minusDays(100));

            calculator.updateBalance(List.of(basic, expiredStudent, premium, student), AS_OF);

            assertThat(basic.getBalance()).isEqualTo(10_008.33);
            assertThat(expiredStudent.getBalance()).isEqualTo(20_000.00);
            assertThat(premium.getBalance()).isEqualTo(30_125.00);
            assertThat(student.getBalance()).isEqualTo(40_100.00);
            assertThat(expiredStudent.getLastInterestAppliedDate()).isNull();
            assertThat(student.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 6, 30));
        }

        @Test
        void eachRunAddsAnotherMonthOfInterestOnTheUpdatedBalance() {
            TimeDeposit deposit = deposit("basic", 10_000.00, 100);

            calculator.updateBalance(List.of(deposit), AS_OF);
            calculator.updateBalance(List.of(deposit), AS_OF);

            assertThat(deposit.getBalance()).isEqualTo(10_016.67);
        }
    }

    private static TimeDeposit deposit(String planType, double balance, long ageInDays) {
        return new TimeDeposit(1, planType, balance, AS_OF.minusDays(ageInDays));
    }
}
