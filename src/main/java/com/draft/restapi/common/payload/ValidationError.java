package com.draft.restapi.common.payload;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ValidationError implements Serializable {
    private static final long serialVersionUID = 1L;

    private String field;
    private Object rejectedValue;
    private String code;
    private String message;
}
