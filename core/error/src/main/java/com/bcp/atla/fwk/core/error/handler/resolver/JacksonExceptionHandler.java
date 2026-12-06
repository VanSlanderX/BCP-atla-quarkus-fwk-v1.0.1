package com.bcp.atla.fwk.core.error.handler.resolver;

import com.bcp.atla.fwk.core.error.ApiException;
import com.bcp.atla.fwk.core.error.ExceptionCategory;
import com.bcp.atla.fwk.core.error.ExceptionCategoryTypes;
import com.fasterxml.jackson.core.JacksonException;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

@SuppressFBWarnings({"IMC_IMMATURE_CLASS_NO_TOSTRING", "BC_UNCONFIRMED_CAST"})
public class JacksonExceptionHandler extends ExceptionHandler {
  
  public boolean support(Throwable throwable) {
    return throwable instanceof JacksonException;
  }
  
  protected ApiException process(Throwable throwable) {
    JacksonException ex = (JacksonException) throwable;
    return ApiException.builder()
        .category((ExceptionCategory) ExceptionCategoryTypes.ofValue("ARGUMENT_MISMATCH"))
        .addDetail()
        .description(ex.getMessage())
        .push()
        .build();
  }
}
