package ru.my.vacationcalculator.validation.salary;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;
import ru.my.vacationcalculator.validation.VacationRequestFieldValidationImpl;
import ru.my.vacationcalculator.validation.ValidationErrorFactory;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AverageSalaryDigitsValidation extends VacationRequestFieldValidationImpl {

    private final ValidationErrorFactory errorFactory;

    @Override
    public Optional<ValidationErrorDto> validate(VacationRequestDto request) {
        if (request.getAverageSalary() != null) {
            BigDecimal salary = request.getAverageSalary();

            int integerPartLength = salary.toBigInteger().toString().length();
            if (integerPartLength > 6) {
                return Optional.of(errorFactory.buildError("error.salary.digits.integer", 6));
            }

            int scale = salary.scale();
            if (scale > 2) {
                return Optional.of(errorFactory.buildError("error.salary.digits.fraction", 2));
            }
        }
        return Optional.empty();
    }
}
