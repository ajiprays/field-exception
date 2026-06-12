package com.aji_prayitno.fieldexception.exception;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.aji_prayitno.fieldexception.model.ErrorField;
import com.aji_prayitno.fieldexception.model.ErrorFieldMessage;
import com.aji_prayitno.fieldexception.model.Field;

public class FieldException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final int code;
    private final List<ErrorFieldMessage> errorDetails = new ArrayList<>();

    public FieldException(int code, List<ErrorFieldMessage> errorDetails) {
        this.code = code;
        if (errorDetails != null) {
            this.errorDetails.addAll(errorDetails);
        }
    }
    
    public FieldException(int code, String field, String message, Class<?> clazzDTO) {
        super(message);
        this.code = code;
        this.errorDetails.add(new ErrorFieldMessage(new ErrorField(clazzDTO, field), message));
    }

    public FieldException(int code, String field, int index, String message, Class<?> clazzDTO) {
        super(message);
        this.code = code;
        this.errorDetails.add(new ErrorFieldMessage(new ErrorField(clazzDTO, field, index), message));
    }

    public FieldException(FieldException prevException, String field, Class<?> clazzDTO) {
        super(prevException);
        this.code = prevException.getCode();
        for (ErrorFieldMessage childDetail : prevException.getErrorDetails()) {
            Field parentField = new ErrorField(childDetail.getField(), clazzDTO, field);
            this.errorDetails.add(new ErrorFieldMessage(parentField, childDetail.getMessage()));
        }
    }

    public FieldException(FieldException prevException, String field, int index, Class<?> clazzDTO) {
        super(prevException);
        this.code = prevException.getCode();
        for (ErrorFieldMessage childDetail : prevException.getErrorDetails()) {
            Field parentField = new ErrorField(childDetail.getField(), clazzDTO, field, index);
            this.errorDetails.add(new ErrorFieldMessage(parentField, childDetail.getMessage()));
        }
    }

    public int getCode() {
        return code;
    }
    public List<ErrorFieldMessage> getErrorDetails() {
        return errorDetails;
    }
    public Map<String, String> getFieldMessages() {
		Map<String, String> fieldMessages = new HashMap<>();
		for (ErrorFieldMessage detail : errorDetails) {
			fieldMessages.put(detail.getField().toPathString(), detail.getMessage());
		}
		return fieldMessages;
	}
    
}
