package com.draft.restapi.common.payload;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.stereotype.Component;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import javax.validation.ConstraintViolation;

import com.draft.restapi.common.enums.ConstraintPattern;
import com.draft.restapi.common.exception.DataTruncationException;
import com.draft.restapi.common.exception.ForeignKeyException;
import com.draft.restapi.common.exception.NotNullableException;
import com.draft.restapi.common.helper.RegexHelper;
import com.draft.restapi.common.i18n.MessageService;

@Component
public class ValidationErrorFactory {

    @Autowired
    private MessageService messages;

    public ValidationError create(FieldError fieldError) {
        String message = fieldError.getDefaultMessage();
        if (fieldError.contains(TypeMismatchException.class)) {
            message = customizeErrorMsg(fieldError.unwrap(TypeMismatchException.class));
        }
        return ValidationError.builder()
                .field(fieldError.getField())
                .rejectedValue(fieldError.getRejectedValue())
                .code(fieldError.getCode())
                .message(message)
                .build();
    }

    public ValidationError create(ConstraintViolation<?> violation) {
        return ValidationError.builder()
                .field(violation.getPropertyPath().toString())
                .rejectedValue(violation.getInvalidValue())
                .code(violation.getConstraintDescriptor().getAnnotation().annotationType().getSimpleName())
                .message(violation.getMessage())
                .build();
    }

    public ValidationError create(PropertyReferenceException ex) {
        return ValidationError.builder()
                .field("sort")
                .rejectedValue(ex.getPropertyName())
                .code("invalidProperty")
                .message(messages.get("validation.invalid-property"))
                .build();
    }

    public ValidationError create(DuplicateKeyException ex) {
        return ValidationError.builder()
                .field(fieldFrom(ex))
                .rejectedValue(rejectedValueFrom(ex))
                .code("duplicate")
                .message(messages.get("validation.duplicate"))
                .build();
    }

    public ValidationError create(ForeignKeyException ex) {
        return ValidationError.builder()
                .field(fieldFrom(ex))
                .rejectedValue(null)
                .code("referenceViolation")
                .message(messages.get("validation.reference-violation"))
                .build();
    }

    public ValidationError create(NotNullableException ex) {
        return ValidationError.builder()
                .field(fieldFrom(ex))
                .rejectedValue(null)
                .code("notNullable")
                .message(messages.get("validation.not-null"))
                .build();
    }

    public ValidationError create(DataTruncationException ex) {
        return ValidationError.builder()
                .field(fieldFrom(ex))
                .rejectedValue(null)
                .code("dataTruncation")
                .message(messages.get("validation.data-truncation"))
                .build();
    }

    public ValidationError create(MissingServletRequestParameterException ex) {
        return ValidationError.builder()
                .field(ex.getParameterName())
                .rejectedValue(null)
                .code("missingParam")
                .message(messages.get("validation.missing-parameter"))
                .build();
    }

    public ValidationError create(MissingServletRequestPartException ex) {
        return ValidationError.builder()
                .field(ex.getRequestPartName())
                .rejectedValue(null)
                .code("missingPart")
                .message(messages.get("validation.missing-part"))
                .build();
    }

    public ValidationError create(MethodArgumentTypeMismatchException ex) {
        return ValidationError.builder()
                .field(ex.getName())
                .rejectedValue(ex.getValue())
                .code("typeMismatch")
                .message(customizeErrorMsg(ex))
                .build();
    }

    private String customizeErrorMsg(TypeMismatchException ex) {
        Class<?> requiredTypeClass = ex.getRequiredType();
        String requiredType = requiredTypeClass != null ? requiredTypeClass.getSimpleName() : "Unknown";
        return messages.get("validation.type-mismatch", requiredType);
    }

    private String fieldFrom(DuplicateKeyException ex) {
        ConstraintViolationException constraintViolationEx = (ConstraintViolationException) ex.getCause();
        return RegexHelper.extractKey(constraintViolationEx.getConstraintName(), ConstraintPattern.UNIQUE_KEY.getRegexPattern(), 2);
    }

    private String fieldFrom(ForeignKeyException ex) {
        ConstraintViolationException constraintViolationEx = (ConstraintViolationException) ex.getCause();
        String constraintName = constraintViolationEx.getConstraintName();
        if (constraintName == null) {
            constraintName = RegexHelper.extractKey(ex.getMessage(), "CONSTRAINT `(.+?)` FOREIGN KEY", 1);
        }
        String tableName = RegexHelper.extractKey(constraintName, ConstraintPattern.FOREIGN_KEY.getRegexPattern(), 1);
        String fieldName = RegexHelper.extractKey(constraintName, ConstraintPattern.FOREIGN_KEY.getRegexPattern(), 2);
        return tableName + "." + fieldName;
    }

    private String fieldFrom(NotNullableException ex) {
        String dbErrorMessage = ex.getMostSpecificCause().getMessage();
        String field = RegexHelper.extractKey(dbErrorMessage, "Column '(.*?)' cannot be null", 1);
        if (field == null) {
            field = RegexHelper.extractKey(dbErrorMessage, "NULL not allowed for column \"(.*?)\"", 1);
        }
        return field;
    }

    private String fieldFrom(DataTruncationException ex) {
        String dbErrorMessage = ex.getMostSpecificCause().getMessage();
        String field = RegexHelper.extractKey(dbErrorMessage, "Data too long for column '(.*?)' at row", 1);
        if (field == null) {
            field = RegexHelper.extractKey(dbErrorMessage, "Value too long for column \"(.*?) ", 1);
        }
        return field;
    }

    private Object rejectedValueFrom(DuplicateKeyException ex) {
        String dbErrorMessage = ex.getMostSpecificCause().getMessage();
        return RegexHelper.extractKey(dbErrorMessage, "Duplicate entry '(.*?)' for key", 1);
    }
}
