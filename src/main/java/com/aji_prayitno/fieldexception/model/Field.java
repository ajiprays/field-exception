package com.aji_prayitno.fieldexception.model;

import java.io.Serializable;

public interface Field extends Serializable {
    Field getParent();
    Class<?> getClazz();
    String getFieldName();
    Integer getIndex();
    String toPathString();
}
