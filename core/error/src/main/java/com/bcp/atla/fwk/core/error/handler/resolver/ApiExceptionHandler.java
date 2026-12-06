package com.bcp.atla.fwk.core.error.handler.resolver;

import com.bcp.atla.fwk.core.error.ApiException;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Map;
import java.util.Objects;

@SuppressFBWarnings({"BC_UNCONFIRMED_CAST"})
public class ApiExceptionHandler extends ExceptionHandler {
  
  public boolean support(Throwable throwable) {
    return throwable instanceof ApiException;
  }
  
  public ApiException process(Throwable throwable) {
    ApiException ex = (ApiException) throwable;
    ApiException.ApiExceptionBuilder builder = prepareBuilder(ex);
    if (ex.isResolved()) {
      ex.unresolvedExceptionDetails()
          .forEach(detail -> builder.addDetail(true)
              .code(detail.code())
              .component(detail.component())
              .description(detail.description())
              .push());
    } else {
      builder.exceptionDetails(ex.exceptionDetails());
    }
    return builder.build();
  }
  
  @SuppressFBWarnings(value = {"CE_CLASS_ENVY"}, justification = "It is filling an api object")
  private ApiException.ApiExceptionBuilder prepareBuilder(ApiException exception) {
    ApiException.ApiExceptionBuilder builder = ApiException.builder()
        .cause(exception.getCause())
        .code(exception.code())
        .errorType(exception.errorType())
        .category(exception.category())
        .description(exception.description());
    Map<String, Object> properties = exception.properties();
    if (properties != null && !properties.isEmpty()) {
      Objects.requireNonNull(builder);
      properties.forEach(builder::properties);
    }
    return builder;
  }
}
