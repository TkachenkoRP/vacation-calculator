package ru.my.vacationcalculator.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.my.vacationcalculator.dto.util.BigDecimalSerializer;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VacationResponseDto {
    @JsonSerialize(using = BigDecimalSerializer.class)
    private BigDecimal vacationPay;
}
