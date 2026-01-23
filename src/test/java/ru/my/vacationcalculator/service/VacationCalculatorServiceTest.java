package ru.my.vacationcalculator.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VacationCalculatorServiceTest {

    @Mock
    private ProductionCalendarService productionCalendarService;

    @InjectMocks
    private VacationCalculatorService vacationCalculatorService;

    @Nested
    @DisplayName("Расчет по количеству дней")
    class CalculateByDays {

        @Test
        @DisplayName("Стандартный расчет - должен вернуть правильную сумму")
        void calculateVacationPay_byDays_shouldReturnCorrectAmount() {
            BigDecimal result = vacationCalculatorService.calculateVacationPay(
                    new BigDecimal("100000"), 28);

            assertThat(result).isEqualByComparingTo("83139.93");
        }

        @Test
        @DisplayName("Минимальные значения - должен вернуть корректный результат")
        void calculateVacationPay_withMinValues_shouldReturnCorrectAmount() {
            BigDecimal result = vacationCalculatorService.calculateVacationPay(
                    new BigDecimal("0.01"), 1);

            assertThat(result).isEqualByComparingTo("0.00");
        }

        @Test
        @DisplayName("Максимальные значения - должен вернуть корректный результат")
        void calculateVacationPay_withMaxValues_shouldReturnCorrectAmount() {
            BigDecimal result = vacationCalculatorService.calculateVacationPay(
                    new BigDecimal("999999.99"), 365);

            assertThat(result).isEqualByComparingTo("10837883.85");
        }
    }

    @Nested
    @DisplayName("Расчет по датам")
    class CalculateByDates {

        @Test
        @DisplayName("Расчет с производственным календарем - должен вернуть правильную сумму")
        void calculateVacationPay_byDates_shouldReturnCorrectAmount() {
            LocalDate startDate = LocalDate.of(2024, 12, 1);
            LocalDate endDate = LocalDate.of(2024, 12, 14);

            when(productionCalendarService.getWorkingDays(startDate, endDate))
                    .thenReturn(10);

            BigDecimal result = vacationCalculatorService.calculateVacationPay(
                    new BigDecimal("100000"), startDate, endDate);

            assertThat(result).isEqualByComparingTo("29692.83");
        }

        @Test
        @DisplayName("Когда Production Calendar недоступен - должен использовать 0 рабочих дней")
        void calculateVacationPay_whenCalendarUnavailable_shouldUseZeroWorkDays() {
            LocalDate startDate = LocalDate.of(2024, 12, 1);
            LocalDate endDate = LocalDate.of(2024, 12, 14);

            when(productionCalendarService.getWorkingDays(startDate, endDate))
                    .thenReturn(null);

            BigDecimal result = vacationCalculatorService.calculateVacationPay(
                    new BigDecimal("100000"), startDate, endDate);

            assertThat(result).isEqualByComparingTo("0.00");
        }
    }

    @Nested
    @DisplayName("Бизнес-логика")
    class BusinessLogic {

        @Test
        @DisplayName("Проверка расчета налога (13%)")
        void calculateVacationPay_verifyTaxCalculation() {
            BigDecimal salary = new BigDecimal("29300");

            BigDecimal result = vacationCalculatorService.calculateVacationPay(
                    salary, 10);

            assertThat(result).isEqualByComparingTo("8700.00");
        }
    }
}