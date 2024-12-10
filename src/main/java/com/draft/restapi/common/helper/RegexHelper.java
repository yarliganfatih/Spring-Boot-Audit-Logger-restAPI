package com.draft.restapi.common.helper;

import lombok.extern.slf4j.Slf4j;

import java.util.Collection;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.draft.restapi.common.enums.CasePattern;

@Slf4j
public class RegexHelper {

    public static final String CASE_SEPERATORS = "[-_]";

    private RegexHelper() {
        // Private constructor to prevent instantiation of static helper class
    }

    public static String extractKey(String fullText, String regex, Integer groupIndex) {
        try {
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(fullText);
            if (matcher.find()) {
                return matcher.group(groupIndex != null ? groupIndex : 1);
            }
            return null;
        } catch (Exception e) {
            log.warn("Error extracting key with regex: {}", regex, e);
            return null;
        }
    }

    public static String getWildcardPattern(String regex) {
        return regex.toLowerCase(Locale.ENGLISH).replaceAll(CASE_SEPERATORS, "").replace("*", "[\\w-]*");
    }

    public static String getJsonPattern(Set<String> fieldNames) {
        return "(?i)(\"(" + getFieldNamesPattern(fieldNames) + ")\"\\s*:\\s*)(?:\"((?:\\\\.|[^\"\\\\])*)\"|(-?(?:0|[1-9]\\d*)(?:\\.\\d+)?(?:[eE][+-]?\\d+)?)(?=\\s*[,}]))";
    }

    public static String getLogPattern(Set<String> fieldNames) {
        return "(?i)\\b(" + getFieldNamesPattern(fieldNames) + ")(\\s*[=:]\\s*|\\s+)(['\"]?)([^\\s,)\\]]+|.*?)\\3(?=[,)\\]]|\\s|$)";
    }

    private static String getFieldNamesPattern(Set<String> fieldNames) {
        return fieldNames.stream()
                .map(field -> field.contains("*") ? getWildcardPattern(field) : Pattern.quote(field))
                .collect(Collectors.joining("|"));
    }

    public static boolean matchesAny(Collection<String> patterns, String fieldName, boolean fuzzyMatch) {
        if (fieldName == null) return false;
        for (String pattern : patterns) {
            if (pattern.contains("*") && fieldName.toLowerCase(Locale.ENGLISH)
                    .matches("^" + RegexHelper.getWildcardPattern(pattern) + "$")) return true;
            if (!pattern.contains("*") && (fuzzyMatch
                    ? CasePattern.equalsIgnoreCase(pattern, fieldName)
                    : pattern.equalsIgnoreCase(fieldName))) return true;
        }
        return false;
    }

    public static String replaceMatches(String text, Set<String> fields, boolean exactMatch,
            Function<Set<String>, String> pattern, Function<Matcher, String> replacement) {
        if (StringUtils.isEmpty(text) || CollectionUtils.isEmpty(fields)) return text;
        Matcher matcher = Pattern.compile(pattern.apply(fields)).matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement.apply(matcher)));
        }
        matcher.appendTail(result);
        return result.toString();
    }
}
