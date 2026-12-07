package com.bcp.atla.fwk.web.config;

import com.bcp.atla.fwk.core.error.ExceptionCategoryTypes;
import edu.umd.cs.findbugs.annotations.Nullable;
import jakarta.ws.rs.ext.ParamConverter;

public class ExceptionCatTypesParamConverter implements ParamConverter<ExceptionCategoryTypes> {
  
  public ExceptionCategoryTypes fromString(String value) {
    return ExceptionCategoryTypes.ofValue(value);
  }
  
  public String toString(ExceptionCategoryTypes value) {
    return value.propertyName();
  }
  
  @Nullable
  public <T> ParamConverter toConverter (Class<T> rawType) {
    return rawType.equals(ExceptionCategoryTypes.class) ? this : null;
  }
}
