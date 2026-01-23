package ru.my.vacationcalculator.validation.dates;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;
import ru.my.vacationcalculator.validation.VacationRequestFieldValidationImpl;
import ru.my.vacationcalculator.validation.ValidationErrorFactory;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DateRangeConsistencyValidation extends VacationRequestFieldValidationImpl {

    private final ValidationErrorFactory errorFactory;

    @Override
    public Optional<ValidationErrorDto> validate(VacationRequestDto request) {
        if (request.isDateBasedCalculation() &&
            request.getEndDate().isBefore(request.getStartDate())) {
            return Optional.of(errorFactory.buildError("error.dates.range"));
        }
        return Optional.empty();
    }
}