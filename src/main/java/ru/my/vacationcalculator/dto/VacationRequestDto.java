package ru.my.vacationcalculator.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VacationRequestDto {
    @NotNull(message = "Средняя зарплата не может быть null")
    @DecimalMin(value = "0.0", inclusive = false, message = "Средняя зарплата должна быть больше {value}")
    @Digits(integer = 6, fraction = 2,
            message = "Зарплата должна иметь не более {integer} целых цифр и {fraction} цифр после запятой")
    private BigDecimal averageSalary;

    @NotNull(message = "Количество дней отпуска не может быть null")
    @Min(value = 1, message = "Количество дней отпуска должно быть не менее {value}")
    private Integer vacationDays;
}
