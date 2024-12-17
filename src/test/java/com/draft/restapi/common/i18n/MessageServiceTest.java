package com.draft.restapi.common.i18n;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.LocaleResolver;

import com.draft.restapi.common.config.LocaleConfig;

class MessageServiceTest {
    private MessageService messages;

    @BeforeEach
    void setUp() {
        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setFallbackToSystemLocale(false);

        LocaleResolver localeResolver = new LocaleConfig().localeResolver();
        messages = new MessageService(messageSource, localeResolver);
    }

    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void usesEnglishBundleForRegionalEnglishHeader() {
        setAcceptLanguage("en-US");

        assertEquals(
                "Validation failed for the request. Please check the provided data.",
                messages.get("error.validation"));
    }

    @Test
    void usesTurkishBundleForRegionalTurkishHeader() {
        setAcceptLanguage("tr-TR");

        assertEquals(
                "İstek doğrulanamadı. Lütfen gönderilen verileri kontrol edin.",
                messages.get("error.validation"));
    }

    private void setAcceptLanguage(String language) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Accept-Language", language);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }
}
