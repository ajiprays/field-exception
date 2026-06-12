package com.aji_prayitno.fieldexception.provider;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.introspect.BeanPropertyDefinition;

@Component
public class JacksonFieldNameProvider implements FieldNameProvider {

    private final ObjectMapper objectMapper;

    public JacksonFieldNameProvider(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }
    
    @Override
    public String getField(Class<?> targetClass, String javaFieldName) {
        if (targetClass == null || javaFieldName == null || javaFieldName.isEmpty()) {
            return javaFieldName;
        }

        try {
            JavaType javaType = objectMapper.getTypeFactory().constructType(targetClass);
            BeanDescription beanDescription = objectMapper.getDeserializationConfig()
                    .introspect(javaType);
            List<BeanPropertyDefinition> jacksonProperties = beanDescription.findProperties();
            for (BeanPropertyDefinition jacksonProp : jacksonProperties) {
                if (Objects.equals(jacksonProp.getInternalName(), javaFieldName)) {
                    return jacksonProp.getName();
                }
            }
        } catch (Exception e) {
            return javaFieldName;
        }
        return javaFieldName;
    }
}
