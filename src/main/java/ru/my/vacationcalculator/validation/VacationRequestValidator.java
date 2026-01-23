package ru.my.vacationcalculator.validation;

import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;

import java.util.List;

public interface VacationRequestValidator {
    List<ValidationErrorDto> validate(VacationRequestDto request);
}
