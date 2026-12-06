package com.bcp.atla.fwk.core.error.handler.resolver;

import com.bcp.atla.fwk.core.error.ApiException;
import edu.umd.cs.findbugs.annotations.Nullable;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;

@SuppressFBWarnings({"EI_EXPOSE_REP2"})
public abstract class ExceptionHandler {
  
  private ExceptionHandler nextHandler;
  
  public abstract boolean support(Throwable throwable);
  
  public final void setNextHandler(ExceptionHandler nextHandler) {
    this.nextHandler = nextHandler;
  }
  
  @Nullable
  public ApiException handleException(Throwable throwable) {
    if (support(throwable))
      return process(throwable);
    if (this.nextHandler != null)
      return this.nextHandler.handleException(throwable);
    return null;
  }
  
  protected abstract ApiException process(Throwable throwable);
}
