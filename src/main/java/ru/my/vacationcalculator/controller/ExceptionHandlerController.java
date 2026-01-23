package ru.my.vacationcalculator.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.my.vacationcalculator.dto.ApiResponseDto;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ExceptionHandlerController {

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiResponseDto<Map<String, String>>> handleBindException(BindException ex) {
        Map<String, String> errors = ex.getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        this::getConversionErrorMessage
                ));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponseDto.error("Ошибка в формате данных", errors));
    }


    private String getConversionErrorMessage(FieldError fieldError) {
        String fieldName = fieldError.getField();

        if (fieldError.getCode() != null && fieldError.getCode().contains("typeMismatch")) {
            switch (fieldName) {
                case "averageSalary":
                    return "Средняя зарплата должна быть числом (например: 50000 или 50000.50)";
                case "vacationDays":
                    return "Количество дней отпуска должно быть целым числом (например: 14)";
                case "startDate":
                case "endDate":
                    return "Дата должна быть в формате ГГГГ-ММ-ДД (например: 2025-01-15)";
                default:
                    return "Некорректный формат данных";
            }
        }

        return fieldError.getDefaultMessage();
    }
}
