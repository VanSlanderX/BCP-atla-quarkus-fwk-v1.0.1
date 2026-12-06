package com.bcp.atla.fwk.core.security.configuration;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import java.util.List;

@ConfigMapping(prefix = "atla.quarkus.authorization.gateway")
public interface AuthorizationConfigurationProperties {

    @WithDefault("true")
    boolean enabled();

    @WithDefault("Bearer")
    String prefix();

    @WithDefault("jwts")
    List<Jwt> listJwt();
  
  public static interface Jwt {
    
    @WithDefault("CA_GATEWAY")
    String issuer();
    
    String publicKey();
  }
}
