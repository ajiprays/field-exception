package com.aji_prayitno.fieldexception.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import com.aji_prayitno.fieldexception.provider.DefaultFieldNameProvider;
import com.aji_prayitno.fieldexception.provider.FieldNameProvider;


@Configuration
@EnableAspectJAutoProxy
public class FieldExceptionConfiguration {

    @Bean
    @ConditionalOnMissingBean
    FieldNameProvider fieldNameProvider() {
        return new DefaultFieldNameProvider();
    }

    @Bean
    FieldExceptionAspect fieldExceptionAspect(FieldNameProvider provider) {
        return new FieldExceptionAspect(provider);
    }
}
