package com.draft.restapi.common.i18n;

import java.util.Locale;

import javax.servlet.http.HttpServletRequest;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.LocaleResolver;

@Component
public class MessageService {
    private final MessageSource messageSource;
    private final LocaleResolver localeResolver;

    public MessageService(MessageSource messageSource, LocaleResolver localeResolver) {
        this.messageSource = messageSource;
        this.localeResolver = localeResolver;
    }

    public String get(String key, Object... arguments) {
        Locale locale = resolveCurrentLocale();
        return messageSource.getMessage(key, arguments, locale);
    }

    private Locale resolveCurrentLocale() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes) {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            return localeResolver.resolveLocale(request);
        }
        return LocaleContextHolder.getLocale();
    }
}
