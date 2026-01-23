package ru.my.vacationcalculator.validation.dates;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;
import ru.my.vacationcalculator.validation.VacationRequestFieldValidationImpl;
import ru.my.vacationcalculator.validation.ValidationErrorFactory;

import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DateRangeMaxDurationValidation extends VacationRequestFieldValidationImpl {

    @Value("${vacation.duration.max}")
    private int maxDuration;

    private final ValidationErrorFactory errorFactory;

    @Override
    public Optional<ValidationErrorDto> validate(VacationRequestDto request) {
        if (request.isDateBasedCalculation()) {
            long days = ChronoUnit.DAYS.between(
                    request.getStartDate(),
                    request.getEndDate()
            ) + 1;

            if (days > maxDuration) {
                return Optional.of(errorFactory.buildError("error.duration.max", maxDuration));
            }
        }
        return Optional.empty();
    }
}