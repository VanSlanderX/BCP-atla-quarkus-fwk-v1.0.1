package com.bcp.atla.fwk.web.interceptor;

import com.bcp.atla.fwk.core.error.ApiException;
import com.bcp.atla.fwk.core.error.ExceptionCategory;
import com.bcp.atla.fwk.core.error.ExceptionCategoryTypes;
import com.bcp.atla.fwk.core.error.HttpExceptionCategory;
import com.bcp.atla.fwk.core.error.mapper.ApiExceptionMapper;
import com.bcp.atla.fwk.core.error.model.ApiExceptionDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.Optional;
import java.util.function.Predicate;
import org.eclipse.microprofile.rest.client.ext.ResponseExceptionMapper;
import org.mapstruct.factory.Mappers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Provider
@SuppressFBWarnings({"AI_ANNOTATION_ISSUES_NEEDS_NULLABLE", "CRLF_INJECTION_LOGS", "LSC_LITERAL_STRING_COMPARISON", "SLF4J_LOGGER_SHOULD_BE_NON_STATIC", "IMPROPER_UNICODE"})
public class ApiExceptionInterceptor implements ResponseExceptionMapper<Throwable> {
  
  private static final Logger log = LoggerFactory.getLogger(ApiExceptionInterceptor.class);
  
  private static final ObjectMapper jsonMapper = new ObjectMapper();
  private static final ApiExceptionMapper mapper = (ApiExceptionMapper) Mappers.getMapper(ApiExceptionMapper.class);
  
  private Optional<String> getBodyFromResponse(Response response) {
    return Optional.ofNullable((String) response.readEntity(String.class))
        .filter(Predicate.not(String::isBlank));
  }
  
  private Optional<ApiException> tryToMapStringToApiException(String value) {
    try {
      return Optional.ofNullable(mapper.fromApiExceptionDto((ApiExceptionDto) jsonMapper.readValue(value, ApiExceptionDto.class)));
    } catch (IOException ex) {
      log.warn("Incompatible ApiException data parsing, are you calling an Atla Quarkus service? \n{}", value, ex);
      return Optional.empty();
    }
  }
  
  private ApiException.ApiExceptionBuilder createDefaultApiExceptionFromResponse(Response response) {
    return ApiException.builder()
        .category(resolveStatusCode(response.getStatusInfo()))
        .addDetail(true)
        .description(response.getStatusInfo().getReasonPhrase())
        .push();
  }
  
  private ApiException mapResponseToApiException(Response response) {
    ApiException.ApiExceptionBuilder builder = (ApiException.ApiExceptionBuilder) getBodyFromResponse(response)
        .flatMap(this::tryToMapStringToApiException)
        .map(atx -> atx.mutate().category(resolveStatusCode(response.getStatusInfo())))
        .orElseGet(() -> createDefaultApiExceptionFromResponse(response));
    response.getHeaders()
        .forEach((header, values) -> {
          if (!"content-length".equalsIgnoreCase(String.valueOf(header)))
            builder.headers(header, String.valueOf(values.getFirst()));
        });
    return builder.build();
  }
  
  private ExceptionCategory resolveStatusCode(Response.StatusType type) {
    String status;
    switch (type.getStatusCode()) {
      case 400 -> status = "ARGUMENT_MISMATCH";
      case 401 -> status = "UNAUTHORIZED";
      case 403 -> status = "FORBIDDEN";
      case 404 -> status = "RESOURCE_NOT_FOUND";
      case 409 -> status = "CONFLICT";
      case 412 -> status = "PRECONDITION_FAILED";
      case 500 -> status = "UNEXPECTED";
      case 501 -> status = "NOT_IMPLEMENTED";
      case 503 -> status = "SERVICE_UNAVAILABLE";
      default -> status = "";
    }
    
    String category = status;
    return (ExceptionCategory) (category.isEmpty() ?
        HttpExceptionCategory
            .builder()
            .description(type.getReasonPhrase())
            .httpStatus(type.getStatusCode())
            .build() :
        ExceptionCategoryTypes.ofValue(category));
  }
  
  public Throwable toThrowable(Response response) {
    return mapResponseToApiException(response);
  }
  
//  public int getPriority() {
//    return super.getPriority();
//  }
}
