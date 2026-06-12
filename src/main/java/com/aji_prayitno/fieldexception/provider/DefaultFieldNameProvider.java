package com.aji_prayitno.fieldexception.provider;

public class DefaultFieldNameProvider implements FieldNameProvider {

    @Override
    public String getField(Class<?> targetClass, String javaFieldName) {
        return javaFieldName;
    }
}
