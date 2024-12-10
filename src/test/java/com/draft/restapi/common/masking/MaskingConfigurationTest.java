package com.draft.restapi.common.masking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class MaskingConfigurationTest {

    @AfterEach
    void restoreBaselineProperties() {
        MaskUtils.configure(new MaskingProperties());
    }

    @Test
    void disablesAutomaticMaskingFromConfiguration() {
        withProperties("spring.application.masking.auto-mask=false")
                .run(context -> {
                    assertFalse(context.getBean(MaskingProperties.class).isAutoMask());
                    assertFalse(MaskUtils.hasAutoMask());
                    // Check MaskingPatternConverterTest.testLogObjectToString_withDisabledAutoMask
                });
    }

    @Test
    void configuresExactFieldMatching() {
        withProperties(
                "spring.application.masking.fuzzy-match=false",
                "spring.application.masking.fields.sensitive=access-token")
                .run(context -> {
                    assertFalse(context.getBean(MaskingProperties.class).isFuzzyMatch());
                    assertEquals("{\"access-token\":\"******\",\"accessToken\":\"visible\"}",
                            MaskUtils.maskJsonFields("{\"access-token\":\"secret\",\"accessToken\":\"visible\"}"));
                });
    }

    @Test
    void configuresSensitiveAndExcludedFields() {
        withProperties(
                "spring.application.masking.fields.sensitive=*-key",
                "spring.application.masking.fields.excluded=key,idempotency-key")
                .run(context -> {
                        assertEquals("{\"password-key\":\"******\",\"idempotency-key\":\"visible\",\"key\":\"visible\"}",
                        MaskUtils.maskJsonFields("{\"password-key\":\"secret\",\"idempotency-key\":\"visible\",\"key\":\"visible\"}"));
                });
    }

    @Test
    void testConfigure_withReplacementProperty() {
        withProperties(
                "spring.application.masking.replacement=######",
                "spring.application.masking.fields.sensitive=password")
                .run(context -> {
                    assertEquals("######", context.getBean(MaskingProperties.class).getReplacement());
                    assertEquals("######", MaskUtils.maskValue("secret"));
                    assertEquals("######", MaskUtils.maskFieldValue("password", "secret"));
                    assertEquals("password=######", MaskUtils.maskLogFields("password=secret"));
                    assertEquals("{\"password\":\"######\"}", MaskUtils.maskJsonFields("{\"password\":\"secret\"}"));
                });
    }

    private ApplicationContextRunner withProperties(String... properties) {
        return new ApplicationContextRunner()
                .withUserConfiguration(MaskingConfiguration.class)
                .withPropertyValues(properties);
    }
}
