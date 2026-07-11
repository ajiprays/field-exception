package com.aji_prayitno.fieldexception.model;

public class ErrorField implements Field {
    private static final long serialVersionUID = 1L;
    private final Field parent;
    private final Class<?> clazz;
    private final String javaFieldName;
    private boolean isTransformed;
    private String fieldName;
    private final Integer index;

    public ErrorField(Class<?> clazz, String fieldName) {
        this(null, clazz, fieldName, null);
    }

    public ErrorField(Class<?> clazz, String fieldName, Integer index) {
        this(null, clazz, fieldName, index);
    }

    public ErrorField(Field parent, Class<?> clazz, String fieldName) {
        this(parent, clazz, fieldName, null);
    }

    public ErrorField(Field parent, Class<?> clazz, String fieldName, Integer index) {
        this.parent = parent;
        this.clazz = clazz;
        this.javaFieldName = fieldName;
        this.isTransformed = false;
        this.fieldName = fieldName;
        this.index = index;
    }

    @Override
    public Field getParent() {
        return parent;
    }

    @Override
    public Class<?> getClazz() {
        return clazz;
    }

    @Override
    public String getJavaFieldName() {
    	return javaFieldName;
    }
    @Override
    public boolean isTransformed() {
    	return isTransformed;
    }
    @Override
    public String getFieldName() {
        return fieldName;
    }

    @Override
    public Integer getIndex() {
        return index;
    }

    public void changeFieldName(String newName) {
        this.fieldName = newName;
        this.isTransformed = true;
    }

    @Override
    public String toPathString() {
        StringBuilder sb = new StringBuilder();
        buildString(this, sb);
        return sb.toString();
    }

    private void buildString(Field node, StringBuilder sb) {
        sb.append(node.getFieldName());
        if (node.getIndex() != null) {
            sb.append("[").append(node.getIndex()).append("]");
        }
        if (node.getParent() != null) {
            sb.append(".");
            buildString(node.getParent(), sb);

        }
    }
}