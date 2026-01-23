package ru.my.vacationcalculator.validation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RequestModeValidation extends VacationRequestFieldValidationImpl {

    private final ValidationErrorFactory errorFactory;

    @Override
    public Optional<ValidationErrorDto> validate(VacationRequestDto request) {
        boolean hasDates = request.getStartDate() != null && request.getEndDate() != null;
        boolean hasDays = request.getVacationDays() != null;

        if (!hasDates && !hasDays) {
            return Optional.of(errorFactory.buildError("error.request.mode"));
        }

        return Optional.empty();
    }
}