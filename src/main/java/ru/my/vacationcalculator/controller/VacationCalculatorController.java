package ru.my.vacationcalculator.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.my.vacationcalculator.dto.ApiResponseDto;
import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.dto.VacationResponseDto;
import ru.my.vacationcalculator.service.VacationCalculatorService;

import javax.validation.Valid;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class VacationCalculatorController {
    private final VacationCalculatorService vacationCalculatorService;

    @GetMapping("/calculate")
    public ResponseEntity<ApiResponseDto<VacationResponseDto>> calculateVacationPay(@Valid VacationRequestDto request) {
        BigDecimal vacationPay = vacationCalculatorService.calculateVacationPay(request.getAverageSalary(), request.getVacationDays());
        VacationResponseDto responseDto = new VacationResponseDto(vacationPay);
        return ResponseEntity.ok(ApiResponseDto.success(responseDto));
    }
}
