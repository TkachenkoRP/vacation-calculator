package ru.my.vacationcalculator.dto.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductionCalendarResponseDto {
    private String status;
    @JsonProperty("statistic")
    private Statistic statistic;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Statistic {
        @JsonProperty("work_days")
        private Integer workDays;
    }
}
