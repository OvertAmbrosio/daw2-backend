package com.cibertec.msauth.service;

import com.cibertec.msauth.dto.PermissionRequest;
import com.cibertec.msauth.entity.Permission;
import com.cibertec.msauth.entity.Route;
import com.cibertec.msauth.repository.PermissionRepository;
import com.cibertec.msauth.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionService {
    private final PermissionRepository permissionRepository;
    private final RouteRepository routeRepository;

    public List<Permission> findAll() {
        return permissionRepository.findAll();
    }

    public Permission findById(Integer id) {
        return permissionRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Permiso no encontrado")
        );
    }

    public Permission save(PermissionRequest request) {
        String formattedAlias = request.getAlias().toUpperCase();

        if (permissionRepository.existsByAlias(formattedAlias)) {
            throw new RuntimeException("Existe una permision para el alias " + formattedAlias);
        }

        Permission permission = new Permission();
        permission.setAlias(formattedAlias);
        permission.setName(request.getName());

        if (request.getRouteIds() != null && !request.getRouteIds().isEmpty()) {
            List<Route> routes = routeRepository.findAllById(request.getRouteIds());
            permission.setRoutes(routes);
        }

        return permissionRepository.save(permission);
    }

    public Permission update(Integer id, PermissionRequest request) {
        Permission permission = findById(id);
        String formattedAlias = request.getAlias().toUpperCase();

        if (!permission.getAlias().equals(formattedAlias) && permissionRepository.existsByAlias(formattedAlias)) {
            throw new RuntimeException("El alias del permiso ya existe: " + formattedAlias);
        }
        permission.setAlias(formattedAlias);
        permission.setName(request.getName());
        if (request.getRouteIds() != null) {
            List<Route> routes = routeRepository.findAllById(request.getRouteIds());
            permission.setRoutes(routes);
        } else {
            permission.getRoutes().clear();
        }
        return permissionRepository.save(permission);
    }
    public void delete(Integer id) {
        Permission permission = findById(id);
        permissionRepository.delete(permission);
    }
}
