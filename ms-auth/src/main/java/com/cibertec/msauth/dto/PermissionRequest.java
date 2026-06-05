package com.cibertec.msauth.dto;

import lombok.Data;

import java.util.List;

@Data
public class PermissionRequest {
    private String alias;
    private String name;
    private List<Integer> routeIds;
}
