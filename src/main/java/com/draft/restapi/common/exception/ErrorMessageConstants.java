package com.draft.restapi.common.exception;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Maps Spring exception types to message bundle keys used by the API response. */
public final class ErrorMessageConstants {
    private ErrorMessageConstants() { }

    public static final String DEFAULT_MESSAGE_KEY = "error.invalid-request";
    public static final Map<String, String> EXCEPTION_MESSAGES;

    static {
        Map<String, String> messages = new HashMap<>();
        messages.put("MethodArgumentNotValidException", "error.validation");
        messages.put("BindException", "error.validation");
        messages.put("HttpMessageNotReadableException", "error.malformed-json");
        messages.put("HttpMediaTypeNotSupportedException", "error.media-type-unsupported");
        messages.put("HttpMediaTypeNotAcceptableException", "error.media-type-not-acceptable");
        messages.put("MissingServletRequestParameterException", "error.parameter-missing");
        messages.put("MissingPathVariableException", "error.parameter-missing");
        messages.put("MissingServletRequestPartException", "error.parameter-missing");
        messages.put("TypeMismatchException", "error.type-mismatch");
        messages.put("MethodArgumentTypeMismatchException", "error.type-mismatch");
        messages.put("NoHandlerFoundException", "error.endpoint-not-found");
        messages.put("HttpRequestMethodNotSupportedException", "error.method-not-supported");
        EXCEPTION_MESSAGES = Collections.unmodifiableMap(messages);
    }
}
