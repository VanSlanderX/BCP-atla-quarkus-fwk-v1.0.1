package com.bcp.atla.fwk.core.error.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Schema(name = "ApiExceptionDetail", description = "Datos del error de t&ecute;cnico.")
public record ApiExceptionDetailDto (
    @Schema(description = "Codigo de error del Detalle/Proveedor", examples = {"MB0008"}) String code,
    @Schema(description = "Codigo del componente de falla", examples = {"MB.CardInqV2"}) String component,
    @Schema(description = "Descripcion del detalle", examples = {"Codigo invalido para el canal"}) String description) {}
