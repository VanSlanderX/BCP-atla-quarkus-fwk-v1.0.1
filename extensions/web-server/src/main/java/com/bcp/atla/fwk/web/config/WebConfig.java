package com.bcp.atla.fwk.web.config;

import com.bcp.atla.fwk.core.error.ExceptionCategory;
import com.bcp.atla.fwk.core.error.ExceptionCategoryTypes;
import com.bcp.atla.fwk.core.error.HttpExceptionCategory;
import com.bcp.atla.fwk.core.error.handler.resolver.ExceptionHandler;
import com.bcp.atla.fwk.web.handler.WebApplicationExceptionHandler;
import io.quarkus.arc.DefaultBean;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Named;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.Config;

import java.util.Objects;
import java.util.function.Function;

@Dependent
public class WebConfig {
  
  @Named("webApplicationExceptionHandler")
  @Produces
  @Priority(850)
  public ExceptionHandler webApplicationExceptionHandler(Config config) {
    return new WebApplicationExceptionHandler(config);
  }
  
  @DefaultBean
  @Produces
  @Named("statusCodeServerResolver")
  public Function<ExceptionCategory, Response.ResponseBuilder> statusCodeServerResolver() {
    return (ExceptionCategory value) -> {
      Objects.requireNonNull(value);
      return switch (value) {
        case ExceptionCategoryTypes categoryTypes -> Response.status(categoryTypes.getHttpStatus());
        case HttpExceptionCategory http -> Response.status(http.httpStatus());
        default -> throw new MatchException((String) null, (Throwable) null);
      };
    };
  }
}
