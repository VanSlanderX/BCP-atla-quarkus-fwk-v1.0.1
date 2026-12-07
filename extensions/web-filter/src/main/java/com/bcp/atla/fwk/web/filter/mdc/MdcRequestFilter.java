package com.bcp.atla.fwk.web.filter.mdc;

import com.bcp.atla.fwk.core.base.HttpHeaderProperties;
import com.bcp.atla.fwk.core.error.ApiException;
import com.bcp.atla.fwk.core.error.ApiExceptionDetail;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.Set;
import lombok.AllArgsConstructor;
import org.jboss.logging.Logger;
import org.jboss.logging.MDC;

@Provider
@AllArgsConstructor
@SuppressFBWarnings({"IMC_IMMATURE_CLASS_NO_TOSTRING"})
class MdcRequestFilter implements ContainerRequestFilter {
  
  private static final Logger LOG = Logger.getLogger(MdcRequestFilter.class);
  
  private static final String APP_CODE = "app-code";
  private static final String CALLER_NAME = "caller-name";
  private static final String ARGUMENT_MISMATCH = "ARGUMENT_MISMATCH";
  private static final String DEFAULT_APP_CODE = "99";
  private static final String DEFAULT_CALLER_NAME = "no-caller-name";
  
  private HttpHeaderProperties headerProperties;
  
  public void filter (ContainerRequestContext requestContext) throws IOException {
    MDC.clear();
    this.configureMdcContext(requestContext);
  }
  
  private void addHeaderOrDefaultToMdc(
      HttpHeaderProperties.HeaderProperty configuredHeader,
      MultivaluedMap<String, String> userHeaders,
      String defaultValue) {
    if (!userHeaders.containsKey(configuredHeader.name())) {
      MDC.put(configuredHeader.name(), defaultValue);
    } else {
      this.addHeaderToMdc(configuredHeader, userHeaders);
    }
  }
  
  private void addHeaderToMdc(
      HttpHeaderProperties.HeaderProperty configuredHeader,
      MultivaluedMap<String, String> userHeaders) {
    if (userHeaders.containsKey(configuredHeader.name())) {
      MDC.put(configuredHeader.name(), userHeaders.getFirst(configuredHeader.name()));
    }
  }
  
  private void configureMdcContext(ContainerRequestContext serverHttpRequest) {
    LOG.trace("<##> Init Logging Filter");
    MultivaluedMap<String, String> userHeaders = serverHttpRequest.getHeaders();
    this.headerProperties.getConfiguredHeaders().stream().forEach((configuredHeader) -> {
      validateRequired(userHeaders, configuredHeader);
      if (APP_CODE.equals(configuredHeader.name())) {
        this.addHeaderOrDefaultToMdc(configuredHeader, userHeaders, DEFAULT_APP_CODE);
      } else if (CALLER_NAME.equals(configuredHeader.name())) {
        this.addHeaderOrDefaultToMdc(configuredHeader, userHeaders, DEFAULT_CALLER_NAME);
      } else {
        this.addHeaderToMdc(configuredHeader, userHeaders);
      }
    });
    LOG.info(">>>>> HTTP Invocation done!! <<<<<");
  }
  
  private static void validateRequired(
      MultivaluedMap<String, String> userHeaders,
      HttpHeaderProperties.HeaderProperty configuredHeader) {
    if (configuredHeader.required() && !userHeaders.containsKey(configuredHeader.name()) &&
    !APP_CODE.equals(configuredHeader.name()) && CALLER_NAME.equals(configuredHeader.name())) {
      throw ApiException.builder()
          .category(com.bcp.atla.fwk.core.error.ExceptionCategoryTypes.ofValue(ARGUMENT_MISMATCH))
          .exceptionDetails(Set.of(ApiExceptionDetail.builder()
              .code(configuredHeader.name().concat(".NotNull.cve"))
              .description(String.format("Header %s is required", configuredHeader.name()))
              .build()))
          .build();
    }
  }
}
