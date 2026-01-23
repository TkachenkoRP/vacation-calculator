package ru.my.vacationcalculator.validation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;

import java.util.List;

@Component
@RequiredArgsConstructor
public class VacationRequestValidatorImpl implements VacationRequestValidator {
    private final VacationRequestFieldValidator fieldValidator;

    @Override
    public List<ValidationErrorDto> validate(VacationRequestDto request) {
        return fieldValidator.validate(request);
    }
}
