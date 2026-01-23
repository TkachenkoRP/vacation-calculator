package ru.my.vacationcalculator.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class VacationCalculatorService {
    private static final BigDecimal AVERAGE_DAYS_IN_MONTH = BigDecimal.valueOf(29.3);
    private static final BigDecimal TAX_RATE = BigDecimal.valueOf(0.13);

    private final ProductionCalendarService productionCalendarService;

    public BigDecimal calculateVacationPay(BigDecimal averageSalary, int vacationDays) {
        return calculate(averageSalary, vacationDays);
    }

    public BigDecimal calculateVacationPay(BigDecimal averageSalary, LocalDate startDate, LocalDate endDate) {
        int workingDays = getWorkingDays(startDate, endDate);
        return calculate(averageSalary, workingDays);
    }

    private int getWorkingDays(LocalDate startDate, LocalDate endDate) {
        Integer workDays = productionCalendarService.getWorkingDays(startDate, endDate);
        return workDays != null ? workDays : 0;
    }

    private BigDecimal calculate(BigDecimal averageSalary, int workingDays) {
        BigDecimal dailyIncome = averageSalary.divide(AVERAGE_DAYS_IN_MONTH, 10, RoundingMode.HALF_UP);
        BigDecimal vacationPayBeforeTax = dailyIncome.multiply(BigDecimal.valueOf(workingDays));
        BigDecimal taxAmount = vacationPayBeforeTax.multiply(TAX_RATE);

        return vacationPayBeforeTax.subtract(taxAmount).setScale(2, RoundingMode.HALF_UP);
    }
}
