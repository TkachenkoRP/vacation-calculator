package ru.my.vacationcalculator.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class VacationCalculatorServiceTest {

    private VacationCalculatorService vacationCalculatorService;

    @BeforeEach
    void setUp() {
        vacationCalculatorService = new VacationCalculatorService();
    }

    @Nested
    @DisplayName("Успешные расчеты отпускных")
    class SuccessfulCalculations {

        @Test
        @DisplayName("Расчет с корректными данными - должен вернуть правильную сумму")
        void calculateVacationPay_withValidData_shouldReturnCorrectAmount() {
            BigDecimal averageSalary = new BigDecimal("100000");
            int vacationDays = 28;

            BigDecimal result = vacationCalculatorService.calculateVacationPay(averageSalary, vacationDays);

            assertThat(result).isNotNull();

            BigDecimal expected = averageSalary
                    .divide(BigDecimal.valueOf(29.3), 10, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(vacationDays))
                    .multiply(BigDecimal.valueOf(0.87))
                    .setScale(2, RoundingMode.HALF_UP);

            assertThat(result)
                    .isEqualTo(expected)
                    .isEqualByComparingTo(expected);
        }

        @ParameterizedTest(name = "Зарплата: {0}, Дни: {1}, Ожидаемый результат: {2}")
        @CsvSource({
                "100000, 28, 83139.93",
                "50000, 14, 20784.98",
                "75000, 21, 46766.21",
                "120000, 30, 106894.20",
                "123456.78, 15, 54986.72",
                "1.00, 1, 0.03",
                "29300, 1, 870.00"
        })
        @DisplayName("Расчет с различными входными данными - должен вернуть правильные результаты")
        void calculateVacationPay_withDifferentInputs_shouldReturnCorrectAmount(String salary, Integer days, String expectedAmount) {

            BigDecimal averageSalary = new BigDecimal(salary);

            BigDecimal result = vacationCalculatorService.calculateVacationPay(averageSalary, days);

            BigDecimal expected = new BigDecimal(expectedAmount);

            assertThat(result)
                    .isEqualTo(expected)
                    .isEqualByComparingTo(expected);
        }

        @ParameterizedTest(name = "Дни отпуска: {0}")
        @ValueSource(ints = {1, 2, 5, 10, 28, 30, 365})
        @DisplayName("Расчет с разным количеством дней отпуска - должен обрабатываться корректно")
        void calculateVacationPay_withVariousVacationDays_shouldCalculateCorrectly(Integer vacationDays) {
            BigDecimal salary = new BigDecimal("50000");

            BigDecimal result = vacationCalculatorService.calculateVacationPay(salary, vacationDays);

            assertThat(result)
                    .isNotNull()
                    .isGreaterThanOrEqualTo(BigDecimal.ZERO);
        }
    }

    @Nested
    @DisplayName("Валидация входных данных")
    class InputValidation {

        @Nested
        @DisplayName("Некорректное количество дней отпуска")
        class InvalidVacationDays {

            @ParameterizedTest(name = "Некорректные дни отпуска: {0}")
            @ValueSource(ints = {0, -1, -5, -10, -100})
            @DisplayName("Некорректное количество дней отпуска - должно выбрасывать исключение")
            void calculateVacationPay_withInvalidVacationDays_shouldThrowException(Integer vacationDays) {
                BigDecimal averageSalary = new BigDecimal("100000");

                assertThatThrownBy(() -> vacationCalculatorService.calculateVacationPay(averageSalary, vacationDays))
                        .isInstanceOf(IllegalArgumentException.class)
                        .hasMessage("Количество дней отпуска должно быть больше 0");
            }

            @Test
            @DisplayName("Null количество дней отпуска - должно выбрасывать исключение")
            void calculateVacationPay_withNullVacationDays_shouldThrowException() {
                BigDecimal averageSalary = new BigDecimal("100000");

                assertThatThrownBy(() -> vacationCalculatorService.calculateVacationPay(averageSalary, null))
                        .isInstanceOf(IllegalArgumentException.class)
                        .hasMessage("Количество дней отпуска должно быть больше 0");
            }
        }

        @Nested
        @DisplayName("Некорректная зарплата")
        class InvalidSalary {

            @ParameterizedTest(name = "Некорректная зарплата: {0}")
            @ValueSource(strings = {"0", "-0.01", "-1000", "-999999.99"})
            @DisplayName("Некорректная зарплата - должно выбрасывать исключение")
            void calculateVacationPay_withInvalidSalary_shouldThrowException(String invalidSalary) {
                BigDecimal salary = new BigDecimal(invalidSalary);
                Integer vacationDays = 28;

                assertThatThrownBy(() -> vacationCalculatorService.calculateVacationPay(salary, vacationDays))
                        .isInstanceOf(IllegalArgumentException.class)
                        .hasMessage("Средняя зарплата должна быть больше 0");
            }

            @ParameterizedTest(name = "Некорректная зарплата: {0}")
            @NullSource
            @DisplayName("Null зарплата - должно выбрасывать исключение")
            void calculateVacationPay_withNullSalary_shouldThrowException(BigDecimal salary) {
                Integer vacationDays = 28;

                assertThatThrownBy(() -> vacationCalculatorService.calculateVacationPay(salary, vacationDays))
                        .isInstanceOf(IllegalArgumentException.class)
                        .hasMessage("Средняя зарплата должна быть больше 0");
            }
        }
    }

    @Nested
    @DisplayName("Проверка бизнес-логики")
    class BusinessLogicVerification {

        @Test
        @DisplayName("Проверка расчета налога")
        void calculateVacationPay_verifyTaxCalculation() {
            BigDecimal salary = new BigDecimal("1000");
            int days = 10;

            BigDecimal result = vacationCalculatorService.calculateVacationPay(salary, days);

            BigDecimal expectedWithoutTax = salary
                    .divide(new BigDecimal("29.3"), 10, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(days));
            BigDecimal expectedWithTax = expectedWithoutTax
                    .multiply(new BigDecimal("0.87"))
                    .setScale(2, RoundingMode.HALF_UP);

            assertThat(result).isEqualByComparingTo(expectedWithTax);
        }

        @Test
        @DisplayName("Проверка расчета среднедневного заработка")
        void calculateVacationPay_verifyDailyIncomeCalculation() {
            BigDecimal salary = new BigDecimal("29300");
            Integer days = 1;

            BigDecimal result = vacationCalculatorService.calculateVacationPay(salary, days);

            BigDecimal expected = new BigDecimal("870.00");
            assertThat(result).isEqualByComparingTo(expected);
        }
    }
}