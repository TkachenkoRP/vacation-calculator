package ru.my.vacationcalculator.validation.salary;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;
import ru.my.vacationcalculator.validation.VacationRequestFieldValidationImpl;
import ru.my.vacationcalculator.validation.ValidationErrorFactory;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AverageSalaryMaxValidation extends VacationRequestFieldValidationImpl {

    @Value("${vacation.salary.max}")
    private BigDecimal maxSalary;

    private final ValidationErrorFactory errorFactory;

    @Override
    public Optional<ValidationErrorDto> validate(VacationRequestDto request) {
        if (request.getAverageSalary() != null &&
            request.getAverageSalary().compareTo(maxSalary) > 0) {
            return Optional.of(errorFactory.buildError("error.salary.max", maxSalary));
        }
        return Optional.empty();
    }
}