package com.bcp.atla.fwk.core.error;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.vertx.ext.web.handler.HttpException;
import lombok.Builder;

import java.io.Serializable;

@Builder
@SuppressFBWarnings(value = {"IMC_IMMATURE_CLASS_WRONG_FIELD_ORDER"}, justification = "Lombok record")
public final record HttpExceptionCategory (String description, int httpStatus)
    implements ExceptionCategory, Serializable {
  
  private static final long serialVersionUID = 1L;
  
  public String propertyName() {
    return "HTTP_EXCEPTION";
  }
  
  public String errorType(Throwable throwable) {
    if (throwable instanceof HttpException) {
      HttpException httpException = (HttpException) throwable;
      if (httpException.getStatusCode() < 500);
    }
    return "TECHNICAL";
  }
}
