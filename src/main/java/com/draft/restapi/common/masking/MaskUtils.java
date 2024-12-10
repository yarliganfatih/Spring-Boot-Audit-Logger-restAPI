package com.draft.restapi.common.masking;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;

import org.springframework.util.StringUtils;

import com.draft.restapi.common.enums.CasePattern;
import com.draft.restapi.common.helper.RegexHelper;

public final class MaskUtils {

    public static final String MASKED_VALUE = "******";
    public static final Set<String> SENSITIVE_FIELDS = new HashSet<>(Arrays.asList(
            "cookie", "set-cookie", "session", "session-id", "csrf", "*-token", "password", "secret",
            "otp", "pin", "signature", "auth", "*-key", "first-name", "last-name", "address", "city",
            "state", "zip-code", "postal-code", "phone", "*-phone-*", "mobile-number", "contact-number",
            "email", "*-mail-*", "authorization", "*-authorization"));
    public static final Set<String> EXCLUDED_FIELDS = new HashSet<>(Arrays.asList(
            "key", "primary-key", "foreign-key", "cache-key", "idempotency-key"));

    private static volatile MaskingProperties settings = new MaskingProperties();

    private MaskUtils() {}

    static void configure(MaskingProperties properties) {
        if (properties != null) settings = properties;
    }

    public static boolean hasAutoMask() {
        return settings.isAutoMask();
    }

    public static boolean hasFuzzyMatch() {
        return settings.isFuzzyMatch();
    }

    public static String maskValue(String value) {
        return StringUtils.isEmpty(value) ? value : settings.getReplacement();
    }

    public static String maskFieldValue(String fieldName, String value) {
        return isSensitiveField(fieldName) ? maskValue(value) : value;
    }

    public static String maskJsonField(String json, String fieldName) {
        return maskJsonField(json, fieldName, !hasFuzzyMatch());
    }

    public static String maskJsonField(String json, String fieldName, boolean exactMatch) {
        return maskJsonFields(json, Collections.singleton(fieldName), exactMatch);
    }

    public static String maskJsonFields(String json) {
        return maskJsonFields(json, maskedFields(), !hasFuzzyMatch());
    }

    public static String maskJsonFields(String json, Set<String> fields, boolean exactMatch) {
        Set<String> matchingFields = exactMatch ? fields : expandWithAllCases(fields);
        return RegexHelper.replaceMatches(json, matchingFields, exactMatch, RegexHelper::getJsonPattern, m -> {
            String value = m.group(3) != null ? m.group(3) : m.group(4);
            if (isExcludedField(m.group(2))) return m.group(1) + jsonValue(m);
            return m.group(1) + "\"" + maskValue(value) + "\"";
        });
    }

    public static String maskLogField(String log, String fieldName) {
        return maskLogField(log, fieldName, !hasFuzzyMatch());
    }

    public static String maskLogField(String log, String fieldName, boolean exactMatch) {
        return maskLogFields(log, Collections.singleton(fieldName), exactMatch);
    }

    public static String maskLogFields(String log) {
        return maskLogFields(log, maskedFields(), !hasFuzzyMatch());
    }

    public static String maskLogFields(String log, Set<String> fields, boolean exactMatch) {
        Set<String> matchingFields = exactMatch ? fields : expandWithAllCases(fields);
        return RegexHelper.replaceMatches(log, matchingFields, exactMatch, RegexHelper::getLogPattern, m -> {
            String value = isExcludedField(m.group(1)) ? m.group(4) : maskValue(m.group(4));
            return m.group(1) + m.group(2) + m.group(3) + value + m.group(3);
        });
    }

    private static String jsonValue(Matcher matcher) {
        return matcher.group(3) != null ? "\"" + matcher.group(3) + "\"" : matcher.group(4);
    }

    private static Set<String> maskedFields() {
        Set<String> fields = new HashSet<>(settings.getFields().getSensitive());
        fields.removeAll(settings.getFields().getExcluded());
        return fields;
    }

    private static boolean isSensitiveField(String fieldName) {
        return !RegexHelper.matchesAny(settings.getFields().getExcluded(), fieldName, hasFuzzyMatch())
                && RegexHelper.matchesAny(settings.getFields().getSensitive(), fieldName, hasFuzzyMatch());
    }

    private static boolean isExcludedField(String fieldName) {
        return RegexHelper.matchesAny(settings.getFields().getExcluded(), fieldName, hasFuzzyMatch());
    }

    private static Set<String> expandWithAllCases(Set<String> fields) {
        Set<String> expanded = new HashSet<>(fields);
        for (CasePattern pattern : CasePattern.values()) {
            fields.forEach(field -> expanded.add(pattern.of(field)));
        }
        return expanded;
    }
}
