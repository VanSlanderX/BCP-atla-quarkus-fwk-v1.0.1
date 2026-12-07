package com.bcp.atla.fwk.web.config;

import jakarta.ws.rs.ext.ParamConverter;
import jakarta.ws.rs.ext.ParamConverterProvider;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;


public class ExceptionCategoryTypesParamConverterProvider implements ParamConverterProvider {
    public <T> ParamConverter<T> getConverter(Class<T> rawType, Type genericType, Annotation[] annotations) {
        return (new ExceptionCatTypesParamConverter()).<T>toConverter(rawType);
    }
}
