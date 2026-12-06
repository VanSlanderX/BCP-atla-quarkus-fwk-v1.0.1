package com.bcp.atla.fwk.core.error.handler.resolver;

import com.bcp.atla.fwk.core.error.ApiException;

public class AnyExceptionHandler extends ExceptionHandler {
  
  public boolean support(Throwable throwable) {
    return true;
  }
  
  public ApiException process(Throwable throwable) {
    return ApiException.builder()
        .cause(throwable)
        .description(throwable.getMessage())
        .build();
  }
}
