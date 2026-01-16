package ru.my.vacationcalculator.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import ru.my.vacationcalculator.service.VacationCalculatorService;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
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

    @Nested
    @DisplayName("Успешные запросы на расчет отпускных")
    class SuccessfulCalculations {

        @Test
        @DisplayName("Расчет с корректными данными - должен вернуть OK и правильную сумму")
        void calculateVacationPay_withValidRequest_shouldReturnOkAndCorrectAmount() throws Exception {
            BigDecimal expectedResult = new BigDecimal("83139.93");
            given(vacationCalculatorService.calculateVacationPay(any(BigDecimal.class), any(Integer.class)))
                    .willReturn(expectedResult);

            ResultActions result = mockMvc.perform(get("/api/calculate")
                    .param("averageSalary", "100000")
                    .param("vacationDays", "28")
                    .contentType(MediaType.APPLICATION_JSON));

            result.andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.data.vacationPay").value("83139.93"));

            verify(vacationCalculatorService).calculateVacationPay(new BigDecimal("100000"), 28);
        }

        @ParameterizedTest(name = "Зарплата: {0}, Дни: {1}, Ожидаемый результат: {2}")
        @CsvSource({
                "100000, 28, 83139.93",
                "123456.78, 15, 54986.72",
                "0.01, 1, 0.30",
                "999999.99, 365, 899999.91",
                "50000, 14, 20784.98",
                "75000, 21, 46766.21"
        })
        @DisplayName("Расчет с различными входными данными - должен вернуть правильные результаты")
        void calculateVacationPay_withVariousInputs_shouldReturnCorrectValues(
                String salary, String days, String expectedAmount) throws Exception {

            BigDecimal expectedResult = new BigDecimal(expectedAmount);
            given(vacationCalculatorService.calculateVacationPay(any(BigDecimal.class), any(Integer.class)))
                    .willReturn(expectedResult);

            ResultActions result = mockMvc.perform(get("/api/calculate")
                    .param("averageSalary", salary)
                    .param("vacationDays", days));

            result.andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.vacationPay").value(expectedAmount));

            verify(vacationCalculatorService).calculateVacationPay(new BigDecimal(salary), Integer.parseInt(days));
        }
    }

    @Nested
    @DisplayName("Валидация входных параметров")
    class InputValidation {

        @Nested
        @DisplayName("Отсутствующие параметры")
        class MissingParameters {

            @Test
            @DisplayName("Отсутствует зарплата - должна быть ошибка валидации")
            void calculateVacationPay_withMissingSalaryParameter_shouldReturnBadRequest() throws Exception {
                ResultActions result = mockMvc.perform(get("/api/calculate")
                        .param("vacationDays", "28")
                        .contentType(MediaType.APPLICATION_JSON));

                result.andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.success").value(false))
                        .andExpect(jsonPath("$.message").value("Validation failed"))
                        .andExpect(jsonPath("$.data.averageSalary").value("Средняя зарплата не может быть null"));
            }

            @Test
            @DisplayName("Отсутствуют дни отпуска - должна быть ошибка валидации")
            void calculateVacationPay_withMissingVacationDaysParameter_shouldReturnBadRequest() throws Exception {
                ResultActions result = mockMvc.perform(get("/api/calculate")
                        .param("averageSalary", "100000")
                        .contentType(MediaType.APPLICATION_JSON));

                result.andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.success").value(false))
                        .andExpect(jsonPath("$.message").value("Validation failed"))
                        .andExpect(jsonPath("$.data.vacationDays").value("Количество дней отпуска не может быть null"));
            }

            @Test
            @DisplayName("Отсутствуют все параметры - должны быть обе ошибки")
            void calculateVacationPay_withEmptyParameters_shouldReturnBadRequest() throws Exception {
                ResultActions result = mockMvc.perform(get("/api/calculate")
                        .contentType(MediaType.APPLICATION_JSON));

                result.andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.success").value(false))
                        .andExpect(jsonPath("$.message").value("Validation failed"))
                        .andExpect(jsonPath("$.data").isMap())
                        .andExpect(jsonPath("$.data.*", hasSize(2)))
                        .andExpect(jsonPath("$.data.averageSalary").exists())
                        .andExpect(jsonPath("$.data.vacationDays").exists());
            }
        }

        @Nested
        @DisplayName("Некорректное значение зарплаты")
        class InvalidSalary {

            @ParameterizedTest(name = "Некорректная зарплата: {0}")
            @ValueSource(strings = {"0", "-1000", "-0.01"})
            @DisplayName("Некорректная зарплата - должна быть ошибка валидации")
            void calculateVacationPay_withInvalidSalary_shouldReturnBadRequest(String invalidSalary) throws Exception {
                ResultActions result = mockMvc.perform(get("/api/calculate")
                        .param("averageSalary", invalidSalary)
                        .param("vacationDays", "28")
                        .contentType(MediaType.APPLICATION_JSON));

                result.andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.success").value(false))
                        .andExpect(jsonPath("$.message").value("Validation failed"))
                        .andExpect(jsonPath("$.data.averageSalary").value(containsString("должна быть больше 0.0")));
            }

            @ParameterizedTest(name = "Зарплата с некорректным форматом: {0}")
            @CsvSource({
                    "100000.123, 'не более 6 целых цифр и 2 цифр после запятой'",
                    "1000000, 'не более 6 целых цифр и 2 цифр после запятой'",
                    "1234567.89, 'не более 6 целых цифр и 2 цифр после запятой'"
            })
            @DisplayName("Зарплата с некорректным форматом - должна быть ошибка валидации")
            void calculateVacationPay_withInvalidSalaryFormat_shouldReturnBadRequest(
                    String invalidSalary, String expectedErrorContains) throws Exception {

                ResultActions result = mockMvc.perform(get("/api/calculate")
                        .param("averageSalary", invalidSalary)
                        .param("vacationDays", "28")
                        .contentType(MediaType.APPLICATION_JSON));

                result.andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.success").value(false))
                        .andExpect(jsonPath("$.message").value("Validation failed"))
                        .andExpect(jsonPath("$.data.averageSalary").value(containsString(expectedErrorContains)));
            }
        }

        @Nested
        @DisplayName("Некорректное количество дней отпуска")
        class InvalidVacationDays {

            @ParameterizedTest(name = "Некорректные дни отпуска: {0}")
            @ValueSource(strings = {"0", "-1", "-5", "-100"})
            @DisplayName("Некорректные дни отпуска - должна быть ошибка валидации")
            void calculateVacationPay_withInvalidVacationDays_shouldReturnBadRequest(String invalidDays) throws Exception {
                ResultActions result = mockMvc.perform(get("/api/calculate")
                        .param("averageSalary", "100000")
                        .param("vacationDays", invalidDays)
                        .contentType(MediaType.APPLICATION_JSON));

                result.andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.success").value(false))
                        .andExpect(jsonPath("$.message").value("Validation failed"))
                        .andExpect(jsonPath("$.data.vacationDays").value("Количество дней отпуска должно быть не менее 1"));
            }
        }

        @Nested
        @DisplayName("Комбинации ошибок валидации")
        class CombinedValidationErrors {

            @ParameterizedTest(name = "Зарплата: {0}, Дни: {1}")
            @CsvSource({
                    "0, 0",
                    "-100, -5",
                    "1000000, 0",
                    "0, -10"
            })
            @DisplayName("Несколько ошибок валидации - должны быть все ошибки")
            void calculateVacationPay_withMultipleErrors_shouldReturnAllErrors(
                    String salary, String days) throws Exception {

                ResultActions result = mockMvc.perform(get("/api/calculate")
                        .param("averageSalary", salary)
                        .param("vacationDays", days)
                        .contentType(MediaType.APPLICATION_JSON));

                result.andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.success").value(false))
                        .andExpect(jsonPath("$.message").value("Validation failed"))
                        .andExpect(jsonPath("$.data").isMap());

                if (salary != null && (salary.equals("0") || salary.startsWith("-") || salary.length() > 6)) {
                    result.andExpect(jsonPath("$.data.averageSalary").exists());
                }
                if (days != null && (days.equals("0") || days.startsWith("-"))) {
                    result.andExpect(jsonPath("$.data.vacationDays").exists());
                }
            }
        }
    }
}