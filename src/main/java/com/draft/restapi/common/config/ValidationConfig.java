package com.draft.restapi.common.config;

import javax.validation.Validation;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.LocaleResolver;

import com.draft.restapi.common.validation.RequestLocaleMessageInterpolator;

@Configuration
public class ValidationConfig {
    @Bean
    public LocalValidatorFactoryBean validator(LocaleResolver localeResolver) {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.setMessageInterpolator(new RequestLocaleMessageInterpolator(
                Validation.byDefaultProvider().configure().getDefaultMessageInterpolator(), localeResolver));
        return validator;
    }
}
