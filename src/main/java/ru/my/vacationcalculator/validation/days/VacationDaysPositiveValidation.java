package ru.my.vacationcalculator.validation.days;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;
import ru.my.vacationcalculator.validation.VacationRequestFieldValidationImpl;
import ru.my.vacationcalculator.validation.ValidationErrorFactory;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class VacationDaysPositiveValidation extends VacationRequestFieldValidationImpl {

    private final ValidationErrorFactory errorFactory;

    @Override
    public Optional<ValidationErrorDto> validate(VacationRequestDto request) {
        if (!request.isDateBasedCalculation() &&
            request.getVacationDays() != null &&
            request.getVacationDays() < 1) {
            return Optional.of(errorFactory.buildError("error.days.positive"));
        }
        return Optional.empty();
    }
}