package com.bcp.atla.fwk.core.error.mapper;

import com.bcp.atla.fwk.core.error.ApiException;
import com.bcp.atla.fwk.core.error.ApiExceptionDetail;
import com.bcp.atla.fwk.core.error.model.ApiExceptionDetailDto;
import com.bcp.atla.fwk.core.error.model.ApiExceptionDto;
import java.util.Set;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper
public interface ApiExceptionMapper {
  
  @Mappings({
      @Mapping(target = "code", expression = "java(entity.code())"),
      @Mapping(target = "description", expression = "java(entity.description())"),
      @Mapping(target = "errorType", expression = "java(entity.errorType())"),
      @Mapping(target = "exceptionDetails", expression = "java(details ? fromApiExceptionDetail(entity.exceptionDetails()) : null)"),
      @Mapping(target = "properties", expression = "java(entity.properties())")})
  ApiExceptionDto fromApiException(Boolean details, ApiException entity);
  
  @Mapping(target = "properties", expression = "java(dto.properties())")
  ApiException fromApiExceptionDto(ApiExceptionDto dto);
  
  Set<ApiExceptionDetailDto> fromApiExceptionDetail(Set<ApiExceptionDetail> entity);
  
  Set<ApiExceptionDetail> fromApiExceptionDetailDto(Set<ApiExceptionDetailDto> dto);
}
