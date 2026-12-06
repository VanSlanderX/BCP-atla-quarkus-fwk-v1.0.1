package com.bcp.atla.fwk.core.error.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Map;
import java.util.Set;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Schema(name = "ApiException", description = "Datos del error de sistema.")
@SuppressFBWarnings({"EI_EXPOSE_REP2", "EI_EXPOSE_REP"})
public record ApiExceptionDto (
    @Schema(description = "Codigo de error de Sistema", examples = {"TL0001"}, required = true) String code,
    @Schema(description = "Descripcion de error de Sistema", examples = {"Error al llamar al servicio"}, required = true) String description,
    @Schema(description = "Tipo de Error de Sistema", examples = {"TECHNICAL"}) String errorType,
    @Schema(description = "Lista de detalles del error") Set<ApiExceptionDetailDto> exceptionDetails,
    @Schema(description = "Lista de propiedades especiales") Map<String, Object> properties) {}
