package com.draft.restapi.common.masking;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "spring.application.masking")
public class MaskingProperties {

    private boolean autoMask = true;
    private boolean fuzzyMatch = true;
    private String replacement = MaskUtils.MASKED_VALUE;
    private FieldRules fields = new FieldRules();

    @Getter
    @Setter
    public static class FieldRules {
        private List<String> sensitive = new ArrayList<>(MaskUtils.SENSITIVE_FIELDS);
        private List<String> excluded = new ArrayList<>(MaskUtils.EXCLUDED_FIELDS);
    }
}
