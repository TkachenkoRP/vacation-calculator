package ru.my.vacationcalculator.validation;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import ru.my.vacationcalculator.dto.ValidationErrorDto;

import java.util.Locale;

@Component
public class ValidationErrorFactory {
    private final MessageSource messageSource;

    public ValidationErrorFactory(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public ValidationErrorDto buildError(String errorCode) {
        Locale locale = LocaleContextHolder.getLocale();
        String errorDescription = messageSource.getMessage(
                errorCode, null, "Ошибка валидации", locale
        );
        return new ValidationErrorDto(errorCode, errorDescription);
    }

    public ValidationErrorDto buildError(String errorCode, Object... args) {
        Locale locale = LocaleContextHolder.getLocale();
        String errorDescription = messageSource.getMessage(
                errorCode, args, "Ошибка валидации", locale
        );
        return new ValidationErrorDto(errorCode, errorDescription);
    }
}
