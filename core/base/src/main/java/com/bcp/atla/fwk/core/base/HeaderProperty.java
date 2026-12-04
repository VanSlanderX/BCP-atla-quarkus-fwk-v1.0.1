package com.bcp.atla.fwk.core.base;

import io.smallrye.config.WithDefault;

public interface  HeaderProperty {
    String name();

    @WithDefault("false")
    Boolean required();
}