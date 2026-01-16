package ru.my.vacationcalculator.dto;

import lombok.Data;

@Data
public class ApiResponseDto<T> {
    private final boolean success;
    private final String message;
    private final T data;

    public ApiResponseDto(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static <T> ApiResponseDto<T> success(T data) {
        return new ApiResponseDto<>(true, "Success", data);
    }

    public static <T> ApiResponseDto<T> success(String message, T data) {
        return new ApiResponseDto<>(true, message, data);
    }

    public static ApiResponseDto<Void> success(String message) {
        return new ApiResponseDto<>(true, message, null);
    }

    public static ApiResponseDto<Void> error(String message) {
        return new ApiResponseDto<>(false, message, null);
    }

    public static <T> ApiResponseDto<T> error(String message, T errorData) {
        return new ApiResponseDto<>(false, message, errorData);
    }
}
