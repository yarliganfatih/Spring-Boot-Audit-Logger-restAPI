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
        private List<String> full = new ArrayList<>(MaskUtils.FULL_MASKED_FIELDS);
        private List<String> partial = new ArrayList<>(MaskUtils.PARTIAL_MASKED_FIELDS);
        private List<String> partialEmail = new ArrayList<>(MaskUtils.PARTIAL_EMAIL_MASKED_FIELDS);
        private List<String> partialAuth = new ArrayList<>(MaskUtils.PARTIAL_AUTH_MASKED_FIELDS);
        private List<String> excluded = new ArrayList<>(MaskUtils.UNMASKED_FIELDS);
    }
}
