package com.bcp.atla.fwk.web.locale;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.quarkus.vertx.http.runtime.CurrentVertxRequest;
import io.vertx.core.MultiMap;
import io.vertx.ext.web.RoutingContext;
import jakarta.annotation.Priority;
import jakarta.inject.Singleton;
import java.util.*;
import java.util.stream.Stream;
import lombok.AllArgsConstructor;
import org.hibernate.validator.spi.messageinterpolation.LocaleResolver;
import org.hibernate.validator.spi.messageinterpolation.LocaleResolverContext;

@Singleton
@Priority(1000)
@AllArgsConstructor
@SuppressFBWarnings({"BL_BURYING_LOGIC", "PSC_PRESIZE_COLLECTIONS", "AI_ANNOTATION_ISSUES_NEEDS_NULLABLE", "EI_EXPOSE_REP2", "IMC_IMMATURE_CLASS_NO_TOSTRING"})
public class DefaultLocaleResolver implements LocaleResolver {

    private final CurrentVertxRequest currentVertxRequest;
    
    private Map<String, List<String>> getHeaders() {
        RoutingContext current = this.currentVertxRequest.getCurrent();
        if (current != null) {
            Map<String, List<String>> result = new HashMap<>();
            MultiMap headers = current.request().headers();
            for (String name : headers.names())
                result.put(name, headers.getAll(name));
            return result;
        }
        return Map.of();
    }

    private Optional<List<Locale.LanguageRange>> getAcceptableLanguages() {
        Map<String, List<String>> httpHeaders = getHeaders();
        if (!httpHeaders.isEmpty()) {
            List<String> acceptLanguageList = (List) httpHeaders.get("Accept-Language");
            if(acceptLanguageList != null && !acceptLanguageList.isEmpty())
                try {
                    return Optional.of(Locale.LanguageRange.parse(acceptLanguageList.get(0)));
                } catch (Exception e) {
                    return Optional.empty();
                }
        }
        return Optional.empty();
    }

    public Locale resolve(LocaleResolverContext context) {
        Optional<List<Locale.LanguageRange>> localePriorities = getAcceptableLanguages();
        if (localePriorities.isEmpty())
            return context.getDefaultLocale();
        return Optional.ofNullable(Locale.filter(localePriorities.get(), context.getSupportedLocales()))
                .map(Collection::stream)
                .flatMap(Stream::findFirst)
                .orElseGet(Locale::getDefault);
    }
}
