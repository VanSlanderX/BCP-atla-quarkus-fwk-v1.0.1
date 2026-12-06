package com.bcp.atla.fwk.core.error;

import java.io.Serializable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import lombok.Getter;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;

public final class ExceptionCategoryTypes implements ExceptionCategory, Serializable {
  
  private static final long serialVersionUID = 1L;
  
  private static final Logger LOG = Logger.getLogger(ExceptionCategoryTypes.class.getName());
  
  private static final String DEFAULT_ERROR_CODE = "atla.quarkus.error-code";
  private static final String CUSTOM_ERROR_CODE = "atla.quarkus.custom-error-code";
  private static final String DESCRIPTION_WORD = "description";
  private static final String HTTP_STATUS_CODE = "http-status";
  private static final String ERROR_TYPE = "error-type";
  
  private final String name;
  @Getter
  private final String description;
  @Getter
  private final Integer httpStatus;
  private final String errorType;
  
  public ExceptionCategoryTypes(String name, String description, Integer httpStatus, String errorType) {
    this.name = name;
    this.description = description;
    this.httpStatus = httpStatus;
    this.errorType = errorType;
  }
  
  public String propertyName() {
    return this.name;
  }
  
  public String errorType(Throwable throwable) {
    return this.errorType;
  }
  
  public static ExceptionCategoryTypes ofValue(String name) {
    return ExceptionCategoryTypesSupplier.getExceptionCategoryTypes(name);
  }
  
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass())
      return false;
    ExceptionCategoryTypes that = (ExceptionCategoryTypes) o;
    return (Objects.equals(this.name, that.name) &&
        Objects.equals(this.description, that.description) &&
        Objects.equals(this.httpStatus, that.httpStatus) &&
        Objects.equals(this.errorType, that.errorType));
  }
  
  public int hashCode() {
    return Objects.hash(new Object[] {this.name, this.description, this.httpStatus, this.errorType});
  }
  
  public String toString() {
    return this.name;
  }
  
  public static class ExceptionCategoryTypesSupplier {
    
    private static Map<String, ExceptionCategoryTypes> exceptionCategoryTypes;
    
    private static final String UNEXPECTED = "UNEXPECTED";
    private static final Config config = ConfigProvider.getConfig();
    
    private static ExceptionCategoryTypes getExceptionCategoryTypes(String name) {
      if (exceptionCategoryTypes == null || !exceptionCategoryTypes.containsKey(name))
        setExceptionCategoryTypes();
      return exceptionCategoryTypes.getOrDefault(name, exceptionCategoryTypes.get(UNEXPECTED));
    }
    
    private static void setExceptionCategoryTypes() {
      Map<String, ExceptionCategoryTypes> exceptionCategoryTypesTemp = new HashMap<>();
      exceptionCategoryTypesTemp.put(UNEXPECTED, new ExceptionCategoryTypes(UNEXPECTED, "Unexpected error ocurred, validate error.",
          500, "TECHNICAL"));
      setExceptionCategoryTypesFromMap(exceptionCategoryTypesTemp,
          getPropertiesMap(DEFAULT_ERROR_CODE));
      setExceptionCategoryTypesFromMap(exceptionCategoryTypesTemp,
          getPropertiesMap(CUSTOM_ERROR_CODE));
      exceptionCategoryTypes = Collections.unmodifiableMap(exceptionCategoryTypesTemp);
    }
    
    private static Map<String, Map<String, String>> getPropertiesMap(String property) {
      Map<String, Map<String, String>> result = new HashMap<>();
      config.getPropertyNames().forEach(propertyName -> {
        if (propertyName.startsWith(property) && (propertyName.contains(DESCRIPTION_WORD) || propertyName.contains(HTTP_STATUS_CODE))) {
          String[] parts = propertyName.split("\\.");
          String name = parts[parts.length - 2];
          String key = parts[parts.length - 1];
          String propertyValue = (String) config.getValue(propertyName, String.class);
          ((Map<String, String>) result.computeIfAbsent(name, null)).put(key, propertyValue);
          ExceptionCategoryTypes.LOG.log((Level) org.jboss.logmanager.Level.DEBUG, "");
        }
      });
      return result;
    }
    
    private static void setExceptionCategoryTypesFromMap(Map<String, ExceptionCategoryTypes> exceptionCategoryTypesTemp, Map<String, Map<String, String>> mapConfig) {
      for (Map.Entry<String, Map<String, String>> entry : mapConfig.entrySet()) {
        String name = entry.getKey();
        Map<String, String> options = entry.getValue();
        String description = options.getOrDefault(DESCRIPTION_WORD, "");
        Integer httpStatusCode = Integer.valueOf(options.getOrDefault(HTTP_STATUS_CODE, "500"));
        String errorType = options.getOrDefault(ERROR_TYPE, "TECHNICAL");
        if (exceptionCategoryTypesTemp.containsKey(name)) {
          exceptionCategoryTypesTemp.replace(name, new ExceptionCategoryTypes(name, description, httpStatusCode, errorType));
          continue;
        }
        exceptionCategoryTypesTemp.put(name, new ExceptionCategoryTypes(name, description, httpStatusCode, errorType));
      }
    }
  }
  
}
