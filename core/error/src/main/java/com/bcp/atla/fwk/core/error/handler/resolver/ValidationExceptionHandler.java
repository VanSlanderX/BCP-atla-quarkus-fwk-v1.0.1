package com.bcp.atla.fwk.core.error.handler.resolver;

import com.bcp.atla.fwk.core.error.ApiException;
import com.bcp.atla.fwk.core.error.ExceptionCategory;
import com.bcp.atla.fwk.core.error.ExceptionCategoryTypes;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.validation.ValidationException;

@SuppressFBWarnings({"IMC_IMMATURE_CLASS_NO_TOSTRING", "BC_UNCONFIRMED_CAST"})
public class ValidationExceptionHandler extends ExceptionHandler {
  
  public boolean support(Throwable throwable) {
    return throwable instanceof ValidationException;
  }
  
  protected ApiException process(Throwable throwable) {
    ValidationException ex = (ValidationException) throwable;
    String causeDesc = (ex.getCause() != null) ? ("Cause: " + ex.getCause().getMessage()) : ex.getMessage();
    return ApiException.builder()
        .code("VE001")
        .category((ExceptionCategory) ExceptionCategoryTypes.ofValue("UNEXPECTED"))
        .description(ex.getMessage())
        .addDetail()
        .description(causeDesc)
        .push()
        .build();
  }
}
