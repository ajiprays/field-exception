package com.aji_prayitno.fieldexception.model;

import java.io.Serializable;

public class ErrorFieldMessage implements Serializable {
	private static final long serialVersionUID = 1L;

	private final Field field;
	private final String message;

	public ErrorFieldMessage(Field field, String message) {
		this.field = field;
		this.message = message;
	}
	public Field getField() {
		return field;
	}
	public String getMessage() {
		return message;
	}
}
