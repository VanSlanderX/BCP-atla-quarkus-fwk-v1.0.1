package com.bcp.atla.fwk.web.exception.mapper;

import com.bcp.atla.fwk.core.error.ApiException;
import com.bcp.atla.fwk.core.error.ExceptionCategory;
import com.bcp.atla.fwk.core.error.handler.resolver.ExceptionHandler;
import com.bcp.atla.fwk.core.error.mapper.ApiExceptionMapper;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.enterprise.inject.Instance;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Objects;
import java.util.function.Function;
import org.eclipse.microprofile.config.Config;
import org.mapstruct.factory.Mappers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SuppressFBWarnings({"IMC_IMMATURE_CLASS_NO_TOSTRING", "SLF4J_LOGGER_SHOULD_BE_NON_STATIC", "ITC_INHERITANCE_TYPE_CHECKING", "EI_EXPOSE_REP2", "LSC_LITERAL_STRING_COMPARISON", "NAB_NEEDLESS_BOOLEAN_CONSTANT_CONVERSION", "OI_OPTIONAL_ISSUES_USES_IMMEDIATE_EXECUTION", "IMPROPER_UNICODE"})
public class AbstractDefaultExceptionMapper {
  
    private static final Logger log = LoggerFactory.getLogger(AbstractDefaultExceptionMapper.class);

    private final HttpHeaders httpHeaders;
    private final Config config;
    private final ExceptionHandler handler;
    private final Function<ApiException, Object> errorRenderer;
    private final Function<ExceptionCategory, Response.ResponseBuilder> statusCodeServerResolver;

    protected AbstractDefaultExceptionMapper(
            HttpHeaders httpHeaders,
            Config config,
            ExceptionHandler handler,
            Instance<Function<ApiException, Object>> customErrorRenderer,
            Function<ExceptionCategory, Response.ResponseBuilder> statusCodeServerResolver) {
        this.httpHeaders = httpHeaders;
        this.config = config;
        this.errorRenderer = customErrorRenderer.stream().findFirst().orElse(this::defaultErrorRender);
        this.statusCodeServerResolver = statusCodeServerResolver;
        this.handler = handler;
    }

    protected Response render(Throwable throwable) {
        ApiException ex = (ApiException) Objects.requireNonNull(this.handler.handleException(throwable));
        Response.ResponseBuilder response = this.statusCodeServerResolver.apply(ex.category());
        HashMap<String, String> headers = new HashMap<>();
        this.httpHeaders.getRequestHeaders().forEach((k, v) -> headers.put(k, v.getFirst()));
        headers.forEach((k, v) -> {
            if (!"Content-Length".equalsIgnoreCase(k))
                response.header(k, v);
        });
        Objects.requireNonNull(response);
        ex.headers().forEach(response::header);
        try {
            return response.entity(this.errorRenderer.apply(ex))
                    .type("application/json")
                    .build();
        } finally {
            log.error("Exception handled: ", (Throwable) ex);
        }
    }

    private Object defaultErrorRender(ApiException ex) {
        return ((ApiExceptionMapper) Mappers.getMapper(ApiExceptionMapper.class))
                .fromApiException(this.config.getOptionalValue("atla.quarkus.exception.show-detail", Boolean.class)
                        .orElse(Boolean.valueOf(true)), ex);
    }
}
