package ru.my.vacationcalculator.validation.days;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;
import ru.my.vacationcalculator.validation.VacationRequestFieldValidationImpl;
import ru.my.vacationcalculator.validation.ValidationErrorFactory;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class VacationDaysMaxValidation extends VacationRequestFieldValidationImpl {

    @Value("${vacation.days.max}")
    private int maxDays;

    private final ValidationErrorFactory errorFactory;

    @Override
    public Optional<ValidationErrorDto> validate(VacationRequestDto request) {
        if (!request.isDateBasedCalculation() &&
            request.getVacationDays() != null &&
            request.getVacationDays() > maxDays) {
            return Optional.of(errorFactory.buildError("error.days.max", maxDays));
        }
        return Optional.empty();
    }
}