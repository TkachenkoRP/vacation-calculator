package ru.my.vacationcalculator.validation;

import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;

import java.util.List;
import java.util.Optional;

public interface VacationRequestFieldValidation {
    Optional<ValidationErrorDto> validate(VacationRequestDto request);
    List<ValidationErrorDto> validateList(VacationRequestDto request);
}
