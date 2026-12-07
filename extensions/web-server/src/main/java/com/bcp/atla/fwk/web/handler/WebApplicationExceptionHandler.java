package com.bcp.atla.fwk.web.handler;

import com.bcp.atla.fwk.core.error.ApiException;
import com.bcp.atla.fwk.core.error.HttpExceptionCategory;
import com.bcp.atla.fwk.core.error.handler.resolver.ExceptionHandler;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import lombok.AllArgsConstructor;
import org.eclipse.microprofile.config.Config;

@AllArgsConstructor
@SuppressFBWarnings({"BC_UNCONFIRMED_CAST", "IMC_IMMATURE_CLASS_NO_TOSTRING"})
public class WebApplicationExceptionHandler extends ExceptionHandler {

    private final Config config;
    
    public boolean support(Throwable throwable) {
        return throwable instanceof WebApplicationException;
    }

    protected ApiException process(Throwable throwable) {
        WebApplicationException exception = (WebApplicationException) throwable;
        return ApiException.builder()
                .description(Response.Status.fromStatusCode(exception.getResponse()
                        .getStatus())
                        .getReasonPhrase())
                .errorType("TECHNICAL")
                .category(HttpExceptionCategory.builder()
                        .description(exception.getMessage())
                        .httpStatus(exception.getResponse().getStatus())
                        .build())
                .addDetail(true)
                .component(this.config.getOptionalValue("quarkus.application.name", String.class)
                        .orElse("unknown"))
                .description(exception.getMessage())
                .push()
                .build();
    }
}
