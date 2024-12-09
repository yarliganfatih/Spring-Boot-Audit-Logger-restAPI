package com.draft.restapi.common.masking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(MaskingConfiguration.class)
@TestPropertySource("classpath:application.properties")
public class MaskingConfigurationTest {

    @Autowired
    private MaskingProperties baselineProperties;

    @AfterEach
    void restoreBaselineProperties() {
        MaskUtils.configure(baselineProperties);
    }

    @Test
    void testConfigure_withDisabledAutoMask() {
        withProperties(
                "spring.application.masking.auto-mask=false",
                "spring.application.masking.fields.full=password")
                .run(context -> {
                    assertFalse(context.getBean(MaskingProperties.class).isAutoMask());
                });
    }

    @Test
    void testConfigure_withDisabledFuzzyMatch() {
        withProperties(
                "spring.application.masking.fuzzy-match=false",
                "spring.application.masking.fields.full=access-token")
                .run(context -> {
                    assertFalse(context.getBean(MaskingProperties.class).isFuzzyMatch());
                    assertEquals(MaskType.FULL, MaskType.by("access-token"));
                    assertEquals(MaskType.NONE, MaskType.by("accessToken"));
                });
    }

    @Test
    void testConfigure_withReplacementProperty() {
        withProperties(
                "spring.application.masking.replacement=######",
                "spring.application.masking.fields.full=password",
                "spring.application.masking.fields.partial=customer-name")
                .run(context -> {
                    assertEquals("######", context.getBean(MaskingProperties.class).getReplacement());
                    assertEquals("######", MaskType.FULL.mask("secret"));
                    assertEquals("ab######xy", MaskType.PARTIAL.mask("abcdefxy"));
                    assertEquals(MaskType.PARTIAL, MaskType.by("customer-name"));
                });
    }

    private ApplicationContextRunner withProperties(String... properties) {
        return new ApplicationContextRunner()
                .withUserConfiguration(MaskingConfiguration.class)
                .withPropertyValues(properties);
    }
}
