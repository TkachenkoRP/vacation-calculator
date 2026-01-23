package ru.my.vacationcalculator.validation;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class VacationRequestFieldValidator {
    private final List<VacationRequestFieldValidation> fieldValidations;

    public List<ValidationErrorDto> validate(VacationRequestDto request) {
        List<ValidationErrorDto> singleErrors = collectSingleErrors(request);
        List<ValidationErrorDto> listErrors = collectListErrors(request);
        return concatenateLists(singleErrors, listErrors);
    }

    private List<ValidationErrorDto> collectSingleErrors(VacationRequestDto request) {
        return fieldValidations.stream()
                .map(validation -> validation.validate(request))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
    }

    private List<ValidationErrorDto> collectListErrors(VacationRequestDto request) {
        return fieldValidations.stream()
                .map(validation -> validation.validateList(request))
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    private List<ValidationErrorDto> concatenateLists(List<ValidationErrorDto> singleErrors,
                                                      List<ValidationErrorDto> listErrors) {
        return Stream.concat(singleErrors.stream(), listErrors.stream()).collect(Collectors.toList());
    }
}
