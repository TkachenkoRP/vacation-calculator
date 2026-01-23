package ru.my.vacationcalculator.validation;

import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;

import java.util.Collections;
import java.util.List;

public abstract class VacationRequestFieldValidationImpl implements VacationRequestFieldValidation {
    @Override
    public List<ValidationErrorDto> validateList(VacationRequestDto request) {
        return Collections.emptyList();
    }
}
