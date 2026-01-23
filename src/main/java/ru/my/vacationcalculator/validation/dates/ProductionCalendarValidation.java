package ru.my.vacationcalculator.validation.dates;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;
import ru.my.vacationcalculator.service.ProductionCalendarService;
import ru.my.vacationcalculator.validation.VacationRequestFieldValidationImpl;
import ru.my.vacationcalculator.validation.ValidationErrorFactory;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ProductionCalendarValidation extends VacationRequestFieldValidationImpl {

    private final ProductionCalendarService productionCalendarService;
    private final ValidationErrorFactory errorFactory;

    @Override
    public Optional<ValidationErrorDto> validate(VacationRequestDto request) {
        if (request.isDateBasedCalculation()) {
            try {
                Integer workDays = productionCalendarService.getWorkingDays(
                        request.getStartDate(),
                        request.getEndDate()
                );

                if (workDays == null) {
                    return Optional.of(errorFactory.buildError("error.calendar.unavailable"));
                }

                if (workDays == 0) {
                    return Optional.of(errorFactory.buildError("error.calendar.no.workdays"));
                }

            } catch (Exception e) {
                return Optional.of(errorFactory.buildError("error.calendar.service"));
            }
        }
        return Optional.empty();
    }
}