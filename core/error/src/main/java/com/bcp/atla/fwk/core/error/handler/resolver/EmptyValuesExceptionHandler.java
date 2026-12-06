package com.bcp.atla.fwk.core.error.handler.resolver;

import com.bcp.atla.fwk.core.error.ApiException;
import com.bcp.atla.fwk.core.error.ApiExceptionDetail;
import com.bcp.atla.fwk.core.error.ExceptionCategory;
import com.bcp.atla.fwk.core.error.ExceptionCategoryTypes;
import edu.umd.cs.findbugs.annotations.Nullable;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.quarkus.vertx.http.runtime.CurrentVertxRequest;
import io.vertx.core.MultiMap;
import io.vertx.ext.web.RoutingContext;
import java.util.HashMap;
import java.util.IllformedLocaleException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.eclipse.microprofile.config.Config;
import org.jboss.logging.Logger;

@SuppressFBWarnings({"IMC_IMMATURE_CLASS_NO_TOSTRING", "BC_UNCONFIRMED_CAST", "OI_OPTIONAL_ISSUES_USES_IMMEDIATE_EXECUTION", "BL_BURYING_LOGIC", "EI_EXPOSE_REP2"})
public class EmptyValuesExceptionHandler extends ExceptionHandlerDecorator {
  
  private static final Logger LOG = Logger.getLogger(EmptyValuesExceptionHandler.class);
  
  private static final String BASE_PATH = "atla.quarkus.";
  private static final String DEFAULT_ERROR_TYPE = "unknown";
  private static final String DEFAULT_ERROR_CODE = "error-code.";
  private static final String CUSTOM_ERROR_CODE = "custom-error-code.";
  
  private final Config config;
  private final CurrentVertxRequest currentVertxRequest;
  
  public boolean support(Throwable throwable) {
    return throwable instanceof ApiException;
  }
  
  public EmptyValuesExceptionHandler(CurrentVertxRequest currentVertxRequest, Config config, ExceptionHandler decorated) {
    super(decorated);
    this.config = config;
    this.currentVertxRequest = currentVertxRequest;
  }
  
  public ApiException process(Throwable throwable) {
    ApiException ex = (ApiException) throwable;
    ApiException.ApiExceptionBuilder builder = ApiException.builder().mutated(true);
    ex.exceptionDetails().forEach(current -> {
      ApiExceptionDetail.ApiExceptionDetailBuilder detail = builder.addDetail();
      detail.code(getCode(current.code()));
      detail.description(findMessage(current.code(), current.description()));
      if (current.component() == null) {
        detail.component(this.config.getOptionalValue("quarkus.application.name", String.class).orElse(DEFAULT_ERROR_TYPE));
      } else {
        detail.component(current.component());
      }
      detail.resolved(current.resolved());
      detail.push();
    });
    Objects.requireNonNull(builder);
    ex.headers().forEach(builder::headers);
    Objects.requireNonNull(builder);
    ex.properties().forEach(builder::properties);
    ExceptionCategory category = (ExceptionCategory) Optional.ofNullable(ex.category()).orElse(ExceptionCategoryTypes.ofValue("UNEXPECTED"));
    String code = resolveIntoProperty(category, ".code", this.config, ex.code());
    builder.code(code).headers(DEFAULT_ERROR_CODE, code);
    String errorType = resolveIntoProperty(category, "error-type", this.config, ex.errorType());
    builder.errorType(errorType).headers("error-type", errorType);
    String description = resolveIntoProperty(category, "description", this.config, ex.description());
    return builder
        .category(category)
        .code(code)
        .errorType(errorType)
        .description(description)
        .build();
  }
  
  private String resolveIntoProperty(ExceptionCategory type, String path, Config config, String defValue) {
    String customPath = BASE_PATH + CUSTOM_ERROR_CODE + type.propertyName() + path;
    String defaultPath = BASE_PATH + DEFAULT_ERROR_CODE + type.propertyName() + path;
    return Optional.<String>ofNullable(defValue)
        .orElse(config.getOptionalValue(customPath, String.class)
            .orElse(config.getOptionalValue(defaultPath, String.class)
                .orElse(DEFAULT_ERROR_TYPE)));
  }
  
  private String findMessage (String code, String defaultMessage) {
    Map<String, List<String>> httpHeaders = getHeaders();
    String locale = getLocale(httpHeaders);
    String key = Optional.<String>ofNullable(code).isPresent() ? code.replace(".cve", "") : DEFAULT_ERROR_TYPE;
    String localizedKey = key.concat(".").concat(locale);
    LOG.debug("Key with locale: " + localizedKey);
    return this.config.getOptionalValue(localizedKey, String.class).orElse(defaultMessage);
  }
  
  @Nullable
  private String getCode(String code) {
    if (code != null) {
      if (code.endsWith(".cve"))
        return null;
      return code;
    }
    return null;
  }
  
  private Map<String, List<String>> getHeaders() {
    RoutingContext current = this.currentVertxRequest.getCurrent();
    if (current != null) {
      MultiMap headers = current.request().headers();
      Map<String, List<String>> result = new HashMap<>(headers.names().size() + 1);
      for (String name : headers.names())
        result.put(name, headers.getAll(name));
      return result;
    }
    return Map.of();
  }
  
  private String getLocale(Map<String, List<String>> headers) {
    Locale.Builder localeBuilder = (new Locale.Builder()).setLocale(Locale.of("en"));
    Optional.<List<String>>ofNullable(headers.get("Accept-Language"))
        .filter(list -> !list.isEmpty())
        .map(List::getFirst)
        .filter(acceptLanguage -> !acceptLanguage.isEmpty())
        .ifPresent(acceptLanguage -> {
          try {
            localeBuilder.setLocale(Locale.of(acceptLanguage));
          } catch (IllformedLocaleException e) {
            LOG.debug("Invalid local in Accept-Language header " + acceptLanguage + ", Using US as default language.", e);
          }
        });
    return localeBuilder.build().getLanguage();
  }
}
