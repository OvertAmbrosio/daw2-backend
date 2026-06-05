package com.cibertec.msauth.service;

import com.cibertec.msauth.dto.RouteRequest;
import com.cibertec.msauth.entity.Module;
import com.cibertec.msauth.entity.Route;
import com.cibertec.msauth.repository.ModuleRepository;
import com.cibertec.msauth.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RouteService {
    private final RouteRepository routeRepository;
    private final ModuleRepository moduleRepository;

    public List<Route> findAll() {
        return routeRepository.findAll();
    }

    public Route findById(Integer id) {
        return routeRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Ruta no encontrada")
        );
    }

    public Route save(RouteRequest request) {
        Module module = moduleRepository.findById(request.getModuleId()).orElseThrow(
                () -> new RuntimeException("El modulo no existe")
        );

        Route route = new Route();
        route.setAlias(request.getAlias());
        route.setRoute(request.getRoute());
        route.setMethod(request.getMethod().toUpperCase());
        route.setModule(module);

        return routeRepository.save(route);
    }

    public Route update(Integer id, RouteRequest request) {
        Route route = findById(id);
        Module module = moduleRepository.findById(request.getModuleId()).orElseThrow(
                () -> new RuntimeException("El modulo no existe")
        );

        route.setAlias(request.getAlias());
        route.setRoute(request.getRoute());
        route.setMethod(request.getMethod().toUpperCase());
        route.setModule(module);

        return routeRepository.save(route);
    }

    public void delete(Integer id) {
        Route route = findById(id);
        routeRepository.delete(route);
    }
}
