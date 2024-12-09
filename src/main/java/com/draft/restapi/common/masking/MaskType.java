package com.draft.restapi.common.masking;

import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;

import com.draft.restapi.common.enums.CasePattern;
import com.draft.restapi.common.helper.RegexHelper;

public enum MaskType {
    NONE(MaskUtils.UNMASKED_FIELDS) { // to match excluded fields firstly
        @Override
        public String mask(String value) {
            return value;
        }
    },
    FULL(MaskUtils.FULL_MASKED_FIELDS) {
        @Override
        public String mask(String value) {
            return (value == null || value.isEmpty()) ? value : MaskUtils.getReplacement();
        }
    },
    PARTIAL(MaskUtils.PARTIAL_MASKED_FIELDS) {
        @Override
        public String mask(String value) {
            if (value == null || value.isEmpty()) return value;
            if (value.length() <= 4) return MaskUtils.getReplacement();
            return value.replaceAll("(?<=^.{2}).*(?=.{2}$)", Matcher.quoteReplacement(MaskUtils.getReplacement()));
        }
    },
    PARTIAL_EMAIL(MaskUtils.PARTIAL_EMAIL_MASKED_FIELDS) {
        @Override
        public String mask(String value) {
            if (value == null || value.indexOf("@") < 4) return PARTIAL.mask(value);
            return value.replaceAll("(?<=^.{2})[^@]+(?=[^@]@)", Matcher.quoteReplacement(MaskUtils.getReplacement()));
        }
    },
    PARTIAL_AUTH(MaskUtils.PARTIAL_AUTH_MASKED_FIELDS) {
        @Override
        public String mask(String value) {
            if (value == null || !value.contains(" ")) return PARTIAL.mask(value);
            return value.replaceAll("(?<=^\\S+\\s)\\S+", Matcher.quoteReplacement(MaskUtils.getReplacement()));
        }
    };

    public Set<String> maskedFields = Collections.emptySet();

    public abstract String mask(String value);

    MaskType() {
    }

    MaskType(Set<String> maskedFields) {
        this.maskedFields = maskedFields;
    }

    public boolean contains(String fieldName) {
        for (String maskedField : this.maskedFields) {
            boolean isMatch = maskedField.contains("*")
                    ? fieldName.toLowerCase(Locale.ENGLISH).matches("^" + RegexHelper.getWildcardPattern(maskedField) + "$")
                    : MaskUtils.hasFuzzyMatch()
                            ? CasePattern.equalsIgnoreCase(maskedField, fieldName)
                            : maskedField.equalsIgnoreCase(fieldName);
            if (isMatch) return true;
        }
        return false;
    }

    public static MaskType by(String fieldName) {
        if (fieldName == null) return NONE;
        for (MaskType maskType : MaskType.values()) {
            if (maskType.contains(fieldName)) {
                return maskType;
            }
        }
        return NONE;
    }
}
