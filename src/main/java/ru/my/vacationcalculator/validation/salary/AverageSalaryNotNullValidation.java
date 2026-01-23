package ru.my.vacationcalculator.validation.salary;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;
import ru.my.vacationcalculator.validation.VacationRequestFieldValidationImpl;
import ru.my.vacationcalculator.validation.ValidationErrorFactory;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AverageSalaryNotNullValidation extends VacationRequestFieldValidationImpl {

    private final ValidationErrorFactory errorFactory;

    @Override
    public Optional<ValidationErrorDto> validate(VacationRequestDto request) {
        return request.getAverageSalary() == null
                ? Optional.of(errorFactory.buildError("error.salary.null"))
                : Optional.empty();
    }
}
