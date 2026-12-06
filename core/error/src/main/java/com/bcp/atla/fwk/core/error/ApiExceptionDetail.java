package com.bcp.atla.fwk.core.error;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.Serializable;
import lombok.Builder;

@Builder
@SuppressFBWarnings(value = {"IMC_IMMATURE_CLASS_WRONG_FIELD_ORDER"}, justification = "Lombok record")
public record ApiExceptionDetail (String code, String component, String description, boolean resolved)
    implements Serializable {
  
  private static final long serialVersionUID = 1L;
  
  public static final class ApiExceptionDetailBuilder {
    
    private ApiException.ApiExceptionBuilder builder;
    
    private ApiExceptionDetailBuilder() {}
    
    ApiExceptionDetailBuilder(ApiException.ApiExceptionBuilder builder, boolean resolved) {
      this.builder = builder;
      this.resolved = resolved;
    }
    
    public ApiException.ApiExceptionBuilder push() {
      return this.builder.exceptionDetails(build());
    }
  }
}
