package com.bcp.atla.fwk.core.error.handler.resolver;

import com.bcp.atla.fwk.core.error.ApiException;
import com.bcp.atla.fwk.core.error.ApiExceptionDetail;
import com.bcp.atla.fwk.core.error.ExceptionCategoryTypes;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Objects;
import java.util.Optional;
import java.util.SequencedSet;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.microprofile.config.Config;

@SuppressFBWarnings({"IMC_IMMATURE_CLASS_NO_TOSTRING", "BC_UNCONFIRMED_CAST"})
public class EmptyComponentHandler extends ExceptionHandlerDecorator{
  
  private static final String QUARKUS_APP_NAME = "quarkus.application.name";
  
  private final Config config;
  
  public EmptyComponentHandler(Config config, ExceptionHandler decorated) {
    super(decorated);
    this.config = config;
  }
  
  public boolean support(Throwable throwable) {
    return throwable instanceof ApiException;
  }
  
  @SuppressFBWarnings({"PRMC_POSSIBLY_REDUNDANT_METHOD_CALLS"})
  public ApiException process(Throwable throwable) {
    ApiException apiException = (ApiException) throwable;
    SequencedSet<ApiExceptionDetail> details = apiException.exceptionDetails();
    if (details.isEmpty())
      return modifyApiExceptionWithAppCode(apiException);
    Optional<ApiExceptionDetail> detail = details.stream().skip(details.size() - 1L).findFirst();
    if (detail.isEmpty())
      throw ApiException.builder().category(ExceptionCategoryTypes.ofValue("UNEXPECTED")).build();
    if (StringUtils.isBlank(((ApiExceptionDetail) detail.get()).component())) {
      ApiException.ApiExceptionBuilder builder = ApiException.builder()
          .cause(apiException.getCause())
          .category(apiException.category())
          .errorType(apiException.errorType())
          .code(apiException.code())
          .description(apiException.description());
      if (apiException.properties() != null) {
        Objects.requireNonNull(builder);
        apiException.properties().forEach(builder::properties);
      }
      if (apiException.headers() != null) {
        Objects.requireNonNull(builder);
        apiException.headers().forEach(builder::headers);
      }
      ApiExceptionDetail firstDetail = detail.get();
      builder.addDetail(firstDetail.resolved())
          .component((String) this.config.getValue(QUARKUS_APP_NAME, String.class))
          .code(firstDetail.code())
          .description(firstDetail.description())
          .push();
      details.stream().skip(1L).forEach(detail2 -> builder.addDetail(detail2.resolved())
          .component(detail2.component())
          .code(detail2.code())
          .description(detail2.description())
          .push());
      return builder.build();
    }
    if (!((String) this.config.getValue(QUARKUS_APP_NAME, String.class)).equals(((ApiExceptionDetail) detail.get()).component()))
      return modifyApiExceptionWithAppCode(apiException);
    return apiException;
  }
  
  private ApiException modifyApiExceptionWithAppCode(ApiException apiException) {
    return apiException.mutate()
        .addDetail(true)
        .component((String) this.config.getValue(QUARKUS_APP_NAME, String.class))
        .push()
        .isResolved(true)
        .build();
  }
}
