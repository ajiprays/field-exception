package com.aji_prayitno.fieldexception.config;


import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;

import com.aji_prayitno.fieldexception.exception.FieldException;
import com.aji_prayitno.fieldexception.model.Field;
import com.aji_prayitno.fieldexception.model.ErrorField;
import com.aji_prayitno.fieldexception.model.ErrorFieldMessage;
import com.aji_prayitno.fieldexception.provider.FieldNameProvider;

@Aspect
public class FieldExceptionAspect {

    private final FieldNameProvider fieldNameProvider;

    public FieldExceptionAspect(FieldNameProvider fieldNameProvider) {
        this.fieldNameProvider = fieldNameProvider;
    }

    @AfterThrowing(pointcut = "within(@org.springframework.web.bind.annotation.RestController *) || within(@org.springframework.stereotype.Service *)", throwing = "ex")
    public void interceptFieldException(FieldException ex) {
    	if (ex != null && !ex.getErrorDetails().isEmpty()) {
            for (ErrorFieldMessage detail : ex.getErrorDetails()) {
                transformFieldRecursively(detail.getField());
            }
        }
    }

    private void transformFieldRecursively(Field node) {
        Field parent = node;
        while(parent != null && !parent.isTransformed()) {
            if (parent instanceof ErrorField concreteNode) {
                String jsonName = fieldNameProvider.getField(concreteNode.getClazz(), concreteNode.getJavaFieldName());
                concreteNode.changeFieldName(jsonName);
            }
            parent = parent.getParent();
        }
    }
}
