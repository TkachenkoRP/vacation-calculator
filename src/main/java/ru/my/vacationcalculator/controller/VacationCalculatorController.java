package ru.my.vacationcalculator.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.my.vacationcalculator.dto.ApiResponseDto;
import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.VacationResponseDto;
import ru.my.vacationcalculator.dto.ValidationErrorDto;
import ru.my.vacationcalculator.service.VacationCalculatorService;
import ru.my.vacationcalculator.validation.VacationRequestValidator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class VacationCalculatorController {
    private final VacationRequestValidator requestValidator;
    private final VacationCalculatorService vacationCalculatorService;

    @GetMapping("/calculate")
    public ResponseEntity<ApiResponseDto<?>> calculateVacationPay(VacationRequestDto request) {

        List<ValidationErrorDto> errors = requestValidator.validate(request);

        if (!errors.isEmpty()) {
            Map<String, String> errorMap = errors.stream()
                    .collect(Collectors.toMap(
                            ValidationErrorDto::getErrorCode,
                            ValidationErrorDto::getDescription
                    ));
            return ResponseEntity.badRequest().body(ApiResponseDto.error("Ошибка валидации", errorMap));
        }

        BigDecimal vacationPay;
        if (request.isDateBasedCalculation()) {
            vacationPay = vacationCalculatorService.calculateVacationPay(
                    request.getAverageSalary(),
                    request.getStartDate(),
                    request.getEndDate()
            );
        } else {
            vacationPay = vacationCalculatorService.calculateVacationPay(
                    request.getAverageSalary(),
                    request.getVacationDays()
            );
        }

        VacationResponseDto responseDto = new VacationResponseDto(vacationPay);

        return ResponseEntity.ok(ApiResponseDto.success(responseDto));
    }
}
