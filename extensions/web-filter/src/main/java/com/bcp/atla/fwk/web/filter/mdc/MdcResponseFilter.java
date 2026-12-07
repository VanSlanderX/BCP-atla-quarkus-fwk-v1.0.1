package com.bcp.atla.fwk.web.filter.mdc;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;
import org.jboss.logging.MDC;

import java.io.IOException;

@Provider
public class MdcResponseFilter implements ContainerResponseFilter {
  
  private static final Logger LOG = Logger.getLogger(MdcResponseFilter.class);
  
  public void filter(
      ContainerRequestContext requestContext,
      ContainerResponseContext responseContext)
  throws IOException {
    MDC.clear();
    LOG.info(">>>>> HTTP Operation Finished!! <<<<<");
  }
}
