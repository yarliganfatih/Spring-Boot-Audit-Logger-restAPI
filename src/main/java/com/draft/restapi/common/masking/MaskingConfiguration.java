package com.draft.restapi.common.masking;

import javax.annotation.PostConstruct;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(MaskingProperties.class)
public class MaskingConfiguration {

    private final MaskingProperties properties;

    public MaskingConfiguration(MaskingProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    public void configureMasking() {
        MaskUtils.configure(properties);
    }
}
