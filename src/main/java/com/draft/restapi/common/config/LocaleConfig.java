package com.draft.restapi.common.config;

import java.util.Locale;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;
import javax.servlet.http.HttpServletRequest;

@Configuration
public class LocaleConfig {
    @Bean
    public LocaleResolver localeResolver() {
        return new AcceptHeaderLocaleResolver() {
            @Override
            @NonNull
            public Locale resolveLocale(@NonNull HttpServletRequest request) {
                String acceptLanguage = request.getHeader("Accept-Language");
                if (acceptLanguage != null && !acceptLanguage.trim().isEmpty()) {
                    try {
                        List<Locale.LanguageRange> ranges = Locale.LanguageRange.parse(acceptLanguage);
                        for (Locale.LanguageRange range : ranges) {
                            String language = Locale.forLanguageTag(range.getRange()).getLanguage();
                            if ("tr".equalsIgnoreCase(language)) {
                                return new Locale("tr");
                            }
                            if ("en".equalsIgnoreCase(language)) {
                                return Locale.ENGLISH;
                            }
                        }
                    } catch (IllegalArgumentException ignored) {
                        // Invalid Accept-Language headers fall back to the application default.
                    }
                }
                return Locale.ENGLISH;
            }
        };
    }
}
