package com.bcp.atla.fwk.web.exception.mapper;

import com.bcp.atla.fwk.core.error.ApiException;
import com.bcp.atla.fwk.core.error.ExceptionCategory;
import com.bcp.atla.fwk.core.error.handler.resolver.ExceptionHandler;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ValidationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.function.Function;
import org.eclipse.microprofile.config.Config;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Provider
@SuppressFBWarnings({"IMC_IMMATURE_CLASS_NO_TOSTRING", "SLF4J_LOGGER_SHOULD_BE_NON_STATIC", "ITC_INHERITANCE_TYPE_CHECKING", "EI_EXPOSE_REP2", "LSC_LITERAL_STRING_COMPARISON", "NAB_NEEDLESS_BOOLEAN_CONSTANT_CONVERSION", "OI_OPTIONAL_ISSUES_USES_IMMEDIATE_EXECUTION"})
public class DefaultExceptionMapper extends AbstractDefaultExceptionMapper implements ExceptionMapper<Throwable> {
  
    private static final Logger log = LoggerFactory.getLogger(DefaultExceptionMapper.class);

    @Inject
    public DefaultExceptionMapper(
            @Context HttpHeaders httpHeaders,
            Config config,
            @Named("emptyValuesExceptionHandler") ExceptionHandler handler,
            Instance<Function<ApiException, Object>> customErrorRenderer,
            @Named("statusCodeServerResolver") Function<ExceptionCategory, Response.ResponseBuilder> statusCodeServerResolver) {
        super(httpHeaders, config, handler, customErrorRenderer, statusCodeServerResolver);
    }

    @ServerExceptionMapper
    public Response jacksonException(MismatchedInputException throwable) {
        log.info("JacksonException handler: {}", throwable.getClass().getSimpleName());
        return render(throwable);
    }

    @ServerExceptionMapper
    public Response constraintViolationException(ConstraintViolationException throwable) {
        log.info("constraintViolationException handler: {}", throwable.getClass().getSimpleName());
        return render(throwable);
    }

    @ServerExceptionMapper
    public Response validationException(ValidationException throwable) {
        log.info("validationException handler: {}", throwable.getClass().getSimpleName());
        return render(throwable);
    }

    public Response toResponse(Throwable throwable) {
        log.info("generic handler: {}", throwable.getClass().getSimpleName());
        return render(throwable);
    }
}
