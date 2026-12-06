package com.bcp.atla.fwk.core.error;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.Instant;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.SequencedSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.function.Supplier;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

@Getter
@Accessors(fluent = true)     // Permite generar getters tipo code() y no getCode()
@ToString
@SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2", "DLS_DEAD_LOCALE_STORE", "OPM_OVERLY_PERMISSIVE_METHOD", "WEM_WEAK_EXCEPTION_MESSAGING"})
public abstract class ApiException extends RuntimeException {
  
  public static  final String FUNCTIONAL = "FUNCTIONAL";
  public static  final String TECHNICAL = "TECHNICAL";
  
  private final String code;
  private final String description;
  private final String errorType;
  private final SequencedSet<ApiExceptionDetail> exceptionDetails;
  private final Map<String, Object> properties;
  private final Map<String, String> headers;
  private final ExceptionCategory category;
  private final boolean isResolved;
  private final boolean mutated;
  
  @Builder
  private ApiException(
      String code,
      String description,
      String errorType,
      ExceptionCategory category,
      SequencedSet<ApiExceptionDetail> exceptionDetails,
      Map<String, Object> properties,
      Map<String, String> headers,
      Throwable cause,
      boolean isResolved,
      boolean mutated) {
    
    super(description, cause);
    
    this.code = code;
    this.description = description;
    this.errorType = errorType;
    this.category = category;
    this.exceptionDetails = (SequencedSet<ApiExceptionDetail>) ObjectUtils.defaultIfNull(exceptionDetails,
        Collections.unmodifiableSequencedSet(new LinkedHashSet<>()));
    this.properties = properties;
    this.headers = headers;
    this.isResolved = isResolved;
    this.mutated = mutated;
  }
  
  protected ApiException(String code, String description, ExceptionCategory category) {
    this(code, description, TECHNICAL, category, null, null, null, null, false, false);
  }
  
  public SequencedSet<ApiExceptionDetail> exceptionDetails() {
    Throwable throwable = getCause();
    if (throwable instanceof ApiException) {
      ApiException ex = (ApiException) throwable;
      SequencedSet<ApiExceptionDetail> newDetails = new LinkedHashSet<>();
      newDetails.addAll(this.exceptionDetails);
      newDetails.addAll(ex.exceptionDetails());
      return Collections.unmodifiableSequencedSet(newDetails);
    }
    return this.exceptionDetails;
  }
  
  public final Set<ApiExceptionDetail> unresolvedExceptionDetails() {
    return this.exceptionDetails;
  }
  
  public static ApiExceptionBuilder builder() {
    return new ApiExceptionBuilder();
  }
  
  public final ApiExceptionBuilder mutate() {
    ApiExceptionBuilder builder = builder().cause(this.isResolved ? this : getCause())
        .category(this.category)
        .errorType(this.errorType)
        .code(this.code)
        .description(this.description);
    if (this.properties != null) {
      Objects.requireNonNull(builder);
      this.properties.forEach(builder::properties);
    }
    if (this.headers != null) {
      Objects.requireNonNull(builder);
      this.headers.forEach(builder::headers);
    }
    builder.mutated(true);
    if (this.isResolved) {
      builder.isResolved(true);
    } else {
      this.exceptionDetails.forEach(detail -> builder
          .addDetail(detail.resolved())
          .component(detail.component())
          .code(detail.code())
          .description(detail.description())
          .push());
    }
    return builder;
  }
  
  public static class ApiExceptionBuilder {
    private final Queue<ApiExceptionDetail> exceptionDetails = new ConcurrentLinkedDeque<>();
    
    ApiExceptionBuilder() {
      this.properties = new ConcurrentHashMap<>();
      this.headers = new ConcurrentHashMap<>();
    }
    
    public ApiExceptionBuilder headers(String key, String value) {
      if (StringUtils.isNotBlank(key) && StringUtils.isAsciiPrintable(key))
        this.headers.put(key, value);
      return this;
    }
    
    public ApiExceptionBuilder properties(String key, Object value) {
      propertiesValidation(key, value, () -> this.properties.put(key, value));
      return this;
    }
    
    public ApiExceptionBuilder properties(Map<String, Object> properties) {
      if (Objects.nonNull(properties))
        for (Map.Entry<String, Object> kv : properties.entrySet())
          propertiesValidation(kv.getKey(), kv.getValue(), () -> this.properties.putIfAbsent((String) kv.getKey(), kv.getValue()));
      return this;
    }
    
    private void propertiesValidation(String key, Object value, Supplier<Object> sup) {
      if (StringUtils.isNotBlank(key) && StringUtils.isAsciiPrintable(key) && isValidForProperty(value))
        sup.get();
    }
    
    ApiExceptionBuilder exceptionDetails(ApiExceptionDetail exceptionDetail) {
      this.exceptionDetails.add(exceptionDetail);
      return this;
    }
    
    public ApiExceptionBuilder exceptionDetails(Set<ApiExceptionDetail> exceptionDetails) {
      this.exceptionDetails.addAll(exceptionDetails);
      return this;
    }
    
    private static boolean isValidForProperty(Object value) {
      return (value instanceof Boolean || value instanceof Calendar || value instanceof CharSequence ||
          value instanceof Date || value instanceof Instant || value instanceof Number);
    }
    
    public ApiExceptionDetail.ApiExceptionDetailBuilder addDetail() {
      return addDetail(false);
    }
    
    public ApiExceptionDetail.ApiExceptionDetailBuilder addDetail(boolean resolved) {
      return new ApiExceptionDetail.ApiExceptionDetailBuilder(this, resolved);
    }
    
    @SuppressFBWarnings(value = {"OPM_OVERLY_PERMISSIVE_METHOD", ""}, justification = "The method is an API method")
    public ApiException build() {
      if (Objects.nonNull(this.cause)) {
        Throwable throwable = this.cause;
        if (throwable instanceof ApiException) {
          ApiException ae = (ApiException) throwable;
          ae.unresolvedExceptionDetails()
              .forEach(detail -> addDetail(detail.resolved())
                  .code(detail.code())
                  .component(detail.component())
                  .description(detail.description())
                  .push());
        } else if(!this.mutated) {
          addDetail(true)
              .description(this.cause.getClass().getName()
                  .concat(Optional.<String>ofNullable(this.cause.getMessage())
                      .map(" : "::concat)
                      .orElse("")))
              .push();
        }
      }
      return new DefaultApiException(
          this.code,
          this.description,
          this.errorType,
          this.category,
          new LinkedHashSet<>(this.exceptionDetails),
          this.properties,
          this.headers,
          this.cause,
          this.isResolved,
          this.mutated);
    }
    
    static class DefaultApiException extends ApiException {
      DefaultApiException(String code,
                          String description,
                          String errorType,
                          ExceptionCategory category,
                          SequencedSet<ApiExceptionDetail> exceptionDetails,
                          Map<String, Object> properties,
                          Map<String, String> headers,
                          Throwable cause,
                          boolean isResolved,
                          boolean mutated) {
        super (code, description, errorType, category, exceptionDetails, properties, headers, cause, isResolved, mutated);
      }
    }
  }
}
