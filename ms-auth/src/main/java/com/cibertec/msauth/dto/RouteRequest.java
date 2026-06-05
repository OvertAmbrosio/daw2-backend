package com.cibertec.msauth.dto;

import lombok.Data;

@Data
public class RouteRequest {
    private String alias;
    private String route;
    private String method;
    private Integer moduleId;
}
