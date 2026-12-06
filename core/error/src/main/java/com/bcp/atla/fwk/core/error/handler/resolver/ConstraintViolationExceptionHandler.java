package com.bcp.atla.fwk.core.error.handler.resolver;

import com.bcp.atla.fwk.core.error.ApiException;
import com.bcp.atla.fwk.core.error.ApiExceptionDetail;
import com.bcp.atla.fwk.core.error.ExceptionCategory;
import com.bcp.atla.fwk.core.error.ExceptionCategoryTypes;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.validation.ConstraintViolationException;
import java.util.Set;
import lombok.AllArgsConstructor;
import org.eclipse.microprofile.config.Config;

import java.util.LinkedHashSet;
import java.util.stream.Collectors;

@AllArgsConstructor
@SuppressFBWarnings({"IMC_IMMATURE_CLASS_NO_TOSTRING", "BC_UNCONFIRMED_CAST"})
public class ConstraintViolationExceptionHandler extends ExceptionHandler {
  
  private final Config config;
  
  public boolean support(Throwable throwable) {
    return throwable instanceof ConstraintViolationException;
  }
  
  public ApiException process(Throwable throwable) {
    ConstraintViolationException ex = (ConstraintViolationException) throwable;
    String splitValue = "<toSplit>";
    String category = "INVALID_REQUEST";
    return ApiException.builder()
        .category((ExceptionCategory) ExceptionCategoryTypes.ofValue(category))
        .exceptionDetails((Set) ex
            .getConstraintViolations()
            .stream()
            .map(ce -> new ApiExceptionDetail(((ce.getMessage().split(splitValue)).length > 1) ?
                    ce.getMessage().split(splitValue)[1].concat(".cve") :
                    null,
                (String) this.config.getValue("quarkus.application.name", String.class),
                ce.getMessage().split(splitValue)[0],
                true))
        .collect(Collectors.toCollection(LinkedHashSet::new)))
    .build();
  }
}
