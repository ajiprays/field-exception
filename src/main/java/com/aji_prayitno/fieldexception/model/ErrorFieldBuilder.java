package com.aji_prayitno.fieldexception.model;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

import com.aji_prayitno.fieldexception.exception.FieldException;


public class ErrorFieldBuilder {

    private final Class<?> clazzDTO;
    private final List<ErrorFieldMessage> details = new ArrayList<>();

    private ErrorFieldBuilder(Class<?> clazzDTO) {
        this.clazzDTO = clazzDTO;
    }

    public static ErrorFieldBuilder from(Class<?> clazzDTO) {
        return new ErrorFieldBuilder(clazzDTO);
    }

    public ErrorFieldBuilder addError(String field, String message) {
        this.details.add(new ErrorFieldMessage(new ErrorField(this.clazzDTO, field), message));
        return this;
    }

    public ErrorFieldBuilder addError(String field, int index, String message) {
        this.details.add(new ErrorFieldMessage(new ErrorField(this.clazzDTO, field, index), message));
        return this;
    }

    public ErrorFieldBuilder addError(String field, FieldException childEx) {
        if (childEx != null && !childEx.getErrorDetails().isEmpty()) {
            for (ErrorFieldMessage childDetail : childEx.getErrorDetails()) {
                Field combinedField = new ErrorField(childDetail.getField(), this.clazzDTO, field);
                this.details.add(new ErrorFieldMessage(combinedField, childDetail.getMessage()));
            }
        }
        return this;
    }
    
    public ErrorFieldBuilder check(BooleanSupplier condition, String field, String message) {
    	if(condition.getAsBoolean()) {
			addError(field, message);
    	}
		return this;
    }
    
    public ErrorFieldBuilder check(BooleanSupplier condition, String field, int index, String message) {
    	if(condition.getAsBoolean()) {
			addError(field, index, message);
    	}
		return this;
    }
    
    public boolean hasErrors() {
        return !details.isEmpty();
    }
    
    public void throwIfErrors(int code) {
        if (hasErrors()) {
            throw new FieldException(code, this.details);
        }
    }
}
