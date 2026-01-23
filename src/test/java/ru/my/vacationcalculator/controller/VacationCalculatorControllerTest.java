package ru.my.vacationcalculator.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.my.vacationcalculator.dto.VacationRequestDto;
import ru.my.vacationcalculator.service.VacationCalculatorService;
import ru.my.vacationcalculator.validation.VacationRequestValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VacationCalculatorController.class)
class VacationCalculatorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VacationCalculatorService vacationCalculatorService;

    @MockBean
    private VacationRequestValidator requestValidator;

    @Nested
    @DisplayName("Успешные запросы на расчет отпускных")
    class SuccessfulCalculations {

        @Test
        @DisplayName("Расчет по количеству дней - должен вернуть OK и правильную сумму")
        void calculateVacationPay_withValidDaysRequest_shouldReturnOkAndCorrectAmount() throws Exception {
            BigDecimal expectedResult = new BigDecimal("83139.93");
            given(requestValidator.validate(any(VacationRequestDto.class)))
                    .willReturn(Collections.emptyList());
            given(vacationCalculatorService.calculateVacationPay(
                    new BigDecimal("100000"),
                    28))
                    .willReturn(expectedResult);

            mockMvc.perform(get("/api/calculate")
                            .param("averageSalary", "100000")
                            .param("vacationDays", "28")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.vacationPay").value("83139.93"));
        }

        @Test
        @DisplayName("Расчет по датам - должен вернуть OK и правильную сумму")
        void calculateVacationPay_withValidDatesRequest_shouldReturnOkAndCorrectAmount() throws Exception {
            BigDecimal expectedResult = new BigDecimal("41569.97");
            given(requestValidator.validate(any(VacationRequestDto.class)))
                    .willReturn(Collections.emptyList());
            given(vacationCalculatorService.calculateVacationPay(
                    new BigDecimal("100000"),
                    LocalDate.of(2024, 12, 1),
                    LocalDate.of(2024, 12, 14)))
                    .willReturn(expectedResult);

            mockMvc.perform(get("/api/calculate")
                            .param("averageSalary", "100000")
                            .param("startDate", "2024-12-01")
                            .param("endDate", "2024-12-14")
                            .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.vacationPay").value("41569.97"));
        }

        @ParameterizedTest(name = "Зарплата: {0}, Дни: {1}, Ожидаемый результат: {2}")
        @CsvSource({
                "100000, 28, 83139.93",
                "123456.78, 15, 54986.72",
                "50000, 14, 20784.98",
                "75000, 21, 46766.21"
        })
        @DisplayName("Расчет с различными входными данными - должен вернуть правильные результаты")
        void calculateVacationPay_withVariousInputs_shouldReturnCorrectValues(
                String salary, String days, String expectedAmount) throws Exception {

            BigDecimal expectedResult = new BigDecimal(expectedAmount);
            given(requestValidator.validate(any(VacationRequestDto.class)))
                    .willReturn(Collections.emptyList());
            given(vacationCalculatorService.calculateVacationPay(
                    new BigDecimal(salary),
                    Integer.parseInt(days)))
                    .willReturn(expectedResult);

            mockMvc.perform(get("/api/calculate")
                            .param("averageSalary", salary)
                            .param("vacationDays", days))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.vacationPay").value(expectedAmount));
        }
    }

    @Nested
    @DisplayName("Валидация входных параметров")
    class InputValidation {

        @Nested
        @DisplayName("Ошибки преобразования типов")
        class TypeConversionErrors {

            @Test
            @DisplayName("Некорректный формат зарплаты - должна быть ошибка")
            void calculateVacationPay_withInvalidSalaryFormat_shouldReturnBadRequest() throws Exception {
                mockMvc.perform(get("/api/calculate")
                                .param("averageSalary", "не число")
                                .param("vacationDays", "28"))
                        .andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.success").value(false))
                        .andExpect(jsonPath("$.message").value("Ошибка в формате данных"))
                        .andExpect(jsonPath("$.data.averageSalary")
                                .value("Средняя зарплата должна быть числом (например: 50000 или 50000.50)"));
            }

            @Test
            @DisplayName("Некорректный формат дней - должна быть ошибка")
            void calculateVacationPay_withInvalidDaysFormat_shouldReturnBadRequest() throws Exception {
                mockMvc.perform(get("/api/calculate")
                                .param("averageSalary", "100000")
                                .param("vacationDays", "не число"))
                        .andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.success").value(false))
                        .andExpect(jsonPath("$.message").value("Ошибка в формате данных"))
                        .andExpect(jsonPath("$.data.vacationDays")
                                .value("Количество дней отпуска должно быть целым числом (например: 14)"));
            }

            @Test
            @DisplayName("Некорректный формат даты - должна быть ошибка")
            void calculateVacationPay_withInvalidDateFormat_shouldReturnBadRequest() throws Exception {
                mockMvc.perform(get("/api/calculate")
                                .param("averageSalary", "100000")
                                .param("startDate", "не дата")
                                .param("endDate", "2024-12-31"))
                        .andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.success").value(false))
                        .andExpect(jsonPath("$.message").value("Ошибка в формате данных"))
                        .andExpect(jsonPath("$.data.startDate")
                                .value("Дата должна быть в формате ГГГГ-ММ-ДД (например: 2025-01-15)"));
            }
        }
    }

    @Nested
    @DisplayName("Бизнес-валидация")
    class BusinessValidation {

        @Test
        @DisplayName("Отрицательная зарплата - должна быть ошибка валидации")
        void calculateVacationPay_withNegativeSalary_shouldReturnBadRequest() throws Exception {
            given(requestValidator.validate(any(VacationRequestDto.class)))
                    .willReturn(Collections.singletonList(
                            new ru.my.vacationcalculator.dto.ValidationErrorDto(
                                    "error.salary.positive",
                                    "Средняя зарплата должна быть больше 0"
                            )
                    ));

            mockMvc.perform(get("/api/calculate")
                            .param("averageSalary", "-1000")
                            .param("vacationDays", "28"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Ошибка валидации"))
                    .andExpect(jsonPath("$.data['error.salary.positive']").value("Средняя зарплата должна быть больше 0"));
        }

        @Test
        @DisplayName("Нулевые дни отпуска - должна быть ошибка валидации")
        void calculateVacationPay_withZeroVacationDays_shouldReturnBadRequest() throws Exception {
            given(requestValidator.validate(any(VacationRequestDto.class)))
                    .willReturn(Collections.singletonList(
                            new ru.my.vacationcalculator.dto.ValidationErrorDto(
                                    "error.days.positive",
                                    "Количество дней отпуска должно быть не менее 1"
                            )
                    ));

            mockMvc.perform(get("/api/calculate")
                            .param("averageSalary", "100000")
                            .param("vacationDays", "0"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Ошибка валидации"))
                    .andExpect(jsonPath("$.data['error.days.positive']").value("Количество дней отпуска должно быть не менее 1"));
        }

        @Test
        @DisplayName("Не указан режим расчета - должна быть ошибка валидации")
        void calculateVacationPay_withoutCalculationMode_shouldReturnBadRequest() throws Exception {
            given(requestValidator.validate(any(VacationRequestDto.class)))
                    .willReturn(Collections.singletonList(
                            new ru.my.vacationcalculator.dto.ValidationErrorDto(
                                    "error.request.mode",
                                    "Укажите либо количество дней отпуска, либо даты отпуска"
                            )
                    ));

            mockMvc.perform(get("/api/calculate")
                            .param("averageSalary", "100000"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Ошибка валидации"))
                    .andExpect(jsonPath("$.data['error.request.mode']").value("Укажите либо количество дней отпуска, либо даты отпуска"));
        }
    }
}