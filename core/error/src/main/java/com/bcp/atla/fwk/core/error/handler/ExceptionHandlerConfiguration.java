package com.bcp.atla.fwk.core.error.handler;

import com.bcp.atla.fwk.core.error.handler.resolver.EmptyComponentHandler;
import com.bcp.atla.fwk.core.error.handler.resolver.EmptyValuesExceptionHandler;
import com.bcp.atla.fwk.core.error.handler.resolver.ExceptionHandler;
import io.quarkus.arc.All;
import io.quarkus.arc.DefaultBean;
import io.quarkus.vertx.http.runtime.CurrentVertxRequest;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Named;
import org.eclipse.microprofile.config.Config;

import java.util.Iterator;
import java.util.List;

@Dependent
public class ExceptionHandlerConfiguration {
  
  @Produces
  @DefaultBean
  @Named("emptyValuesExceptionHandler")
  public ExceptionHandler emptyValuesExceptionHandler(CurrentVertxRequest currentVertxRequest, Config configProvider, @All List<ExceptionHandler> handlers) {
    Iterator<ExceptionHandler> iterator = handlers.iterator();
    ExceptionHandler handler= null;
    while (iterator.hasNext()) {
      ExceptionHandler currentHandler = iterator.next();
      if (handler != null)
        currentHandler.setNextHandler(handler);
      handler = currentHandler;
    }
    return (ExceptionHandler) new EmptyComponentHandler(
        configProvider,
        (ExceptionHandler) new EmptyValuesExceptionHandler(currentVertxRequest, configProvider, handler));
  }
}
