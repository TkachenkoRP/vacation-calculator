package ru.my.vacationcalculator.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import ru.my.vacationcalculator.dto.external.ProductionCalendarResponseDto;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class ProductionCalendarService {

    private final RestTemplate restTemplate;

    @Value("${production-calendar.api.url}")
    private String apiBaseUrl;

    @Value("${production-calendar.api.token}")
    private String apiToken;

    private static final DateTimeFormatter API_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public Integer getWorkingDays(LocalDate startDate, LocalDate endDate) {
        String formattedStartDate = startDate.format(API_DATE_FORMATTER);
        String formattedEndDate = endDate.format(API_DATE_FORMATTER);
        String period = formattedStartDate + "-" + formattedEndDate;

        String url = UriComponentsBuilder.fromHttpUrl(apiBaseUrl)
                .pathSegment(apiToken, "ru", period, "json")
                .toUriString();

        try {
            ProductionCalendarResponseDto response = restTemplate.getForObject(url, ProductionCalendarResponseDto.class);

            if (response != null && "ok".equalsIgnoreCase(response.getStatus()) &&
                response.getStatistic() != null) {
                return response.getStatistic().getWorkDays();
            } else {
                return null;
            }
        } catch (Exception e) {
            return null;
        }
    }
}
