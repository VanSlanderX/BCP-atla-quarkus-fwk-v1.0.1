package com.bcp.atla.fwk.core.security.filter;

import com.bcp.atla.fwk.core.error.ApiException;
import com.bcp.atla.fwk.core.error.ExceptionCategory;
import com.bcp.atla.fwk.core.error.ExceptionCategoryTypes;
import com.bcp.atla.fwk.core.security.configuration.AuthorizationConfigurationProperties;
import com.bcp.atla.fwk.core.security.support.PemUtils;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.smallrye.common.function.Functions;
import io.vavr.control.Try;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;
import java.security.interfaces.RSAPublicKey;
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import lombok.Generated;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.jboss.logging.Logger;

@Provider
@ApplicationScoped
@Priority(1)
@RequiredArgsConstructor
@SuppressFBWarnings({"ITC_INHERITANCE_TYPE_CHECKING", "IMC_IMMATURE_CLASS_NO_TOSTRING", "USBR_UNNECESSARY_STORE_BEFORE_RETURN"})
public class SecurityFilter implements ContainerRequestFilter {
  
  private static final Logger LOG = Logger.getLogger(SecurityFilter.class);
  
  private static final ExceptionCategoryTypes UNAUTHORIZED = ExceptionCategoryTypes.ofValue("UNAUTHORIZED");
  
  private final AuthorizationConfigurationProperties properties;
  
  private final Map<String, JWSVerifier> issueVerifier = new HashMap<>();
  Function<Throwable, ApiException> exceptionMapper = (Throwable th) -> {
    if (th instanceof ParseException) {
      return getApiException("Error to Java parser access token", UNAUTHORIZED);
    }
    if (th instanceof JOSEException) {
      return getApiException("Error to JWT parser of authorization", UNAUTHORIZED);
    }
    if (th instanceof ApiException) {
      return (ApiException) th;
    } else {
      LOG.error("<##> Error verifying the authorization");
      return this.getApiException("Error verifying the authorization", UNAUTHORIZED)
          .mutate()
          .cause(th)
          .build();
    }
  };
  Function<String, SignedJWT> parseToken = (String token) -> (SignedJWT) Try.of(() -> SignedJWT.parse(token))
      .getOrElseThrow((throwable) -> (ApiException) this.exceptionMapper.apply(throwable));
  Function<SignedJWT, JWTClaimsSet> checkAndGetClaims = (claim) -> (JWTClaimsSet) Try.of(() -> this.validateAndGetClaims(claim))
      .getOrElseThrow((throwable -> (ApiException) this.exceptionMapper.apply(throwable)));
  Function<JWTClaimsSet, String> checkExpirationTime = (set) -> (String) Try.of(() -> this.validateExpired(set))
      .getOrElseThrow((throwable -> (ApiException) this.exceptionMapper.apply(throwable)));
  
  @PostConstruct
  void init() {
    if (checkStatusSecurityEnabled(this.properties.enabled())) {
      LOG.debug("Mapping issuer from properties");
      mapIssuerFromProperties();
    }
  }
  
  private void mapIssuerFromProperties() {
    LOG.debug("Issuer loads: " + this.properties.listJwt().size());
    this.properties.listJwt().forEach(jwt -> {
      try {
        RSAPublicKey rpk = (RSAPublicKey) PemUtils.readPublicKeyFromString(jwt.publicKey(), "RSA");
        RSAKey jwk = (new RSAKey.Builder(rpk)).build();
        this.issueVerifier.put(jwt.issuer(), new RSASSAVerifier(jwk.toPublicJWK()));
      } catch (JOSEException e) {
        LOG.error("Error loading public key");
        throw getApiException("Error loading public key", UNAUTHORIZED);
      }
    });
  }
  
  public void filter(ContainerRequestContext containerRequestContext) {
    if (checkStatusSecurityEnabled(this.properties.enabled()))
      processAuthorization(containerRequestContext);
  }
  
  private void processAuthorization(ContainerRequestContext containerRequestContext) {
    LOG.info("<##> Init Authorization Filter <##>");
    Optional.ofNullable(containerRequestContext.getHeaderString("Authorization"))
        .filter(header -> StringUtils
            .startsWith(header, this.properties.prefix()))
        .map(authorizationStream -> authorizationStream.replace(this.properties.prefix(), ""))
        .map(token -> (SignedJWT) this.parseToken.apply(token))
        .map(claim -> (JWTClaimsSet) this.checkAndGetClaims.apply(claim))
        .map(set -> (String) this.checkExpirationTime.apply(set))
        .ifPresentOrElse(Functions.discardingConsumer(), () -> {
          throw getApiException("Header authorization not detected", UNAUTHORIZED);
        });
    LOG.info("<##> End-authorization-filter <##>");
  }
  
  private JWTClaimsSet validateAndGetClaims(SignedJWT sjwt) throws ParseException, JOSEException {
    LOG.trace("<##> Header Authorization detected <##>");
    JWTClaimsSet claims = sjwt.getJWTClaimsSet();
    String claimIssuer = claims.getIssuer();
    JWSVerifier verifier = this.issueVerifier.get(claimIssuer);
    if (Objects.isNull(verifier)) {
      LOG.error("<##> Issuer {} not configured: " + claimIssuer);
      throw getApiException(String.format("Issuer %s non available", new Object[]{claimIssuer}), ExceptionCategoryTypes.ofValue("FORBIDDEN"));
    }
    if (!sjwt.verify(verifier)) {
      LOG.error("<##> Wrong access token");
      throw getApiException("Wrong access token", UNAUTHORIZED);
    }
    return claims;
  }
  
  private boolean checkStatusSecurityEnabled(boolean status) {
    return status;
  }
  
  private String validateExpired(JWTClaimsSet claims) {
    Date expirationTime = claims.getExpirationTime();
    LOG.trace("<##> token expire in: {}" + String.valueOf(expirationTime));
    if (Objects.isNull(expirationTime) || (new Date()).after(expirationTime)) {
      LOG.error("<##> Expired access token");
      throw getApiException("Access token expired or not valid", UNAUTHORIZED);
    } else {
      return "Validate token Sucess";
    }
  }
  
  private ApiException getApiException(String description, ExceptionCategory errorCategory) {
    return ApiException.builder()
        .addDetail()
        .description(description)
        .push()
        .category(errorCategory)
        .build();
  }
}
