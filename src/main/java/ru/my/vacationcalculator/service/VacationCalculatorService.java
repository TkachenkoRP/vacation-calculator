package ru.my.vacationcalculator.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class VacationCalculatorService {
    private static final BigDecimal AVERAGE_DAYS_IN_MONTH = BigDecimal.valueOf(29.3);
    private static final BigDecimal TAX_RATE = BigDecimal.valueOf(0.13);

    public BigDecimal calculateVacationPay(BigDecimal averageSalary, Integer vacationDays) {

        if (averageSalary == null || averageSalary.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Средняя зарплата должна быть больше 0");
        }

        if (vacationDays == null || vacationDays <= 0) {
            throw new IllegalArgumentException("Количество дней отпуска должно быть больше 0");
        }

        BigDecimal dailyIncome = averageSalary.divide(AVERAGE_DAYS_IN_MONTH, 10, RoundingMode.HALF_UP);
        BigDecimal vacationPayBeforeTax = dailyIncome.multiply(BigDecimal.valueOf(vacationDays));

        BigDecimal taxAmount = vacationPayBeforeTax.multiply(TAX_RATE);

        return vacationPayBeforeTax.subtract(taxAmount).setScale(2, RoundingMode.HALF_UP);
    }
}
