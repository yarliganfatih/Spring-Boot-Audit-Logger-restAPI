package com.draft.restapi.common.validation;

import java.util.Locale;

import javax.validation.MessageInterpolator;
import javax.servlet.http.HttpServletRequest;

import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.LocaleResolver;

/** Uses the active request's Accept-Language when interpolating Bean Validation messages. */
public class RequestLocaleMessageInterpolator implements MessageInterpolator {
    private final MessageInterpolator delegate;
    private final LocaleResolver localeResolver;

    public RequestLocaleMessageInterpolator(MessageInterpolator delegate, LocaleResolver localeResolver) {
        this.delegate = delegate;
        this.localeResolver = localeResolver;
    }

    @Override
    public String interpolate(String messageTemplate, Context context) {
        return delegate.interpolate(messageTemplate, context, currentLocale());
    }

    @Override
    public String interpolate(String messageTemplate, Context context, Locale ignoredLocale) {
        return delegate.interpolate(messageTemplate, context, currentLocale());
    }

    private Locale currentLocale() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes) {
            HttpServletRequest request = ((ServletRequestAttributes) attributes).getRequest();
            return localeResolver.resolveLocale(request);
        }
        return LocaleContextHolder.getLocale();
    }
}
