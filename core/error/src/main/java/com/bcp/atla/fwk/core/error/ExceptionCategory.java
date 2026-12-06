package com.bcp.atla.fwk.core.error;

import java.io.Serializable;

public interface ExceptionCategory extends Serializable {
  
  public static final long serialVersionUID = 1L;
  
  String propertyName();
  String errorType(Throwable throwable);
}
