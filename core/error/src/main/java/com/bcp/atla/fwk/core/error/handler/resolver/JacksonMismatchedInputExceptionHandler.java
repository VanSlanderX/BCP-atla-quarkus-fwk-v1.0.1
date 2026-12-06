package com.bcp.atla.fwk.core.error.handler.resolver;

import com.bcp.atla.fwk.core.error.ApiException;
import com.bcp.atla.fwk.core.error.ExceptionCategory;
import com.bcp.atla.fwk.core.error.ExceptionCategoryTypes;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

@SuppressFBWarnings({"IMC_IMMATURE_CLASS_NO_TOSTRING", "BC_UNCONFIRMED_CAST"})
public class JacksonMismatchedInputExceptionHandler extends ExceptionHandler {
  
  public boolean support(Throwable throwable) {
    return throwable instanceof MismatchedInputException;
  }
  
  protected ApiException process(Throwable throwable) {
    MismatchedInputException ex = (MismatchedInputException) throwable;
    return ApiException.builder()
        .code("JPE001")
        .category((ExceptionCategory) ExceptionCategoryTypes.ofValue("ARGUMENT_MISMATCH"))
        .description("Cannot be parsed")
        .addDetail()
        .description(ex.getMessage())
        .push()
        .build();
  }
}
