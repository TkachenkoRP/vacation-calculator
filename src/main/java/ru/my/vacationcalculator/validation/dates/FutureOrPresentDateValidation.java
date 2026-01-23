package ru.my.vacationcalculator.validation.dates;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;
import ru.my.vacationcalculator.validation.VacationRequestFieldValidationImpl;
import ru.my.vacationcalculator.validation.ValidationErrorFactory;

import java.time.LocalDate;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FutureOrPresentDateValidation extends VacationRequestFieldValidationImpl {

    private final ValidationErrorFactory errorFactory;

    @Override
    public Optional<ValidationErrorDto> validate(VacationRequestDto request) {
        LocalDate today = LocalDate.now();

        if (request.isDateBasedCalculation()) {
            if (request.getStartDate().isBefore(today)) {
                return Optional.of(errorFactory.buildError("error.date.start.future"));
            }

            if (request.getEndDate().isBefore(today)) {
                return Optional.of(errorFactory.buildError("error.date.end.future"));
            }
        }

        return Optional.empty();
    }
}
