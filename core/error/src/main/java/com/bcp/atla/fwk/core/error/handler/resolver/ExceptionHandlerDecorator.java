package com.bcp.atla.fwk.core.error.handler.resolver;

import com.bcp.atla.fwk.core.error.ApiException;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public abstract class ExceptionHandlerDecorator extends ExceptionHandler {
  
  private final ExceptionHandler decorator;
  
  public final ApiException handleException(Throwable throwable) {
    ApiException exception = this.decorator.handleException(throwable);
    return process((Throwable) exception);
  }
}
