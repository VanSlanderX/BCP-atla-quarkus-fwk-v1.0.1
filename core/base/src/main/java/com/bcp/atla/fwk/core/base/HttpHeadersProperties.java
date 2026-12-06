package com.bcp.atla.fwk.core.base;

import io.quarkus.runtime.annotations.StaticInitSafe;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@StaticInitSafe
@ConfigMapping(prefix = "atla.quarkus.http.header")
public interface HttpHeadersProperties {
  
  List<HeaderProperty> defaults();
  List<HeaderProperty> additionals();
  
    default Set<String> getHeaderNames() {
        return processHeaderNames(defaults(), additionals());
    }

    static Set<String> processHeaderNames(List<HeaderProperty> defaults, List<HeaderProperty> additionals) {
        return Collections.unmodifiableSet(
                (Set<? extends String>)Stream.concat(Stream.ofNullable(defaults), Stream.ofNullable(additionals))
                        .flatMap(Collection::stream)
                        .map(HeaderProperty::name)
                        .collect(Collectors.toCollection(() -> new TreeSet<>(String.CASE_INSENSITIVE_ORDER))));
    }

    default Set<HeaderProperty> getConfiguredHeaders() {
        return Collections.unmodifiableSet(
                (Set<? extends HeaderProperty>)Stream.concat(Stream.ofNullable(defaults()), Stream.ofNullable(additionals()))
                        .flatMap(Collection::stream)
                        .collect(Collectors.toSet()));
    }
  
  public static interface  HeaderProperty {
    String name();
    
    @WithDefault("false")
    Boolean required();
  }
}
