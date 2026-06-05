package com.cibertec.msauth.config;

import com.cibertec.msauth.entity.Module;
import com.cibertec.msauth.entity.Permission;
import com.cibertec.msauth.entity.Route;
import com.cibertec.msauth.entity.User;
import com.cibertec.msauth.repository.ModuleRepository;
import com.cibertec.msauth.repository.PermissionRepository;
import com.cibertec.msauth.repository.RouteRepository;
import com.cibertec.msauth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DatabaseSeeder implements CommandLineRunner {

    private final ModuleRepository moduleRepository;
    private final RouteRepository routeRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {

        if (moduleRepository.count() == 0) {
            System.out.println(">>> Base de datos vacía. Iniciando la siembra del Administrador y Rutas del Sistema...");

            // 1. Crear el Módulo de Seguridad (Administración del Motor de Autenticación)
            Module securityModule = new Module();
            securityModule.setName("Administración de Seguridad");
            securityModule.setAlias("SECURITY");
            moduleRepository.save(securityModule);

            // 2. Crear las Rutas de Administración de Módulos
            Route getModules = new Route(); getModules.setAlias("LISTAR_MODULOS"); getModules.setRoute("/api/modules"); getModules.setMethod("GET"); getModules.setModule(securityModule);
            Route createModule = new Route(); createModule.setAlias("CREAR_MODULO"); createModule.setRoute("/api/modules"); createModule.setMethod("POST"); createModule.setModule(securityModule);
            Route updateModule = new Route(); updateModule.setAlias("MODIFICAR_MODULO"); updateModule.setRoute("/api/modules/*"); updateModule.setMethod("PUT"); updateModule.setModule(securityModule);
            Route deleteModule = new Route(); deleteModule.setAlias("ELIMINAR_MODULO"); deleteModule.setRoute("/api/modules/*"); deleteModule.setMethod("DELETE"); deleteModule.setModule(securityModule);

            // 3. Crear las Rutas de Administración de Rutas
            Route getRoutes = new Route(); getRoutes.setAlias("LISTAR_RUTAS"); getRoutes.setRoute("/api/routes"); getRoutes.setMethod("GET"); getRoutes.setModule(securityModule);
            Route createRoute = new Route(); createRoute.setAlias("CREAR_RUTA"); createRoute.setRoute("/api/routes"); createRoute.setMethod("POST"); createRoute.setModule(securityModule);
            Route updateRoute = new Route(); updateRoute.setAlias("MODIFICAR_RUTA"); updateRoute.setRoute("/api/routes/*"); updateRoute.setMethod("PUT"); updateRoute.setModule(securityModule);
            Route deleteRoute = new Route(); deleteRoute.setAlias("ELIMINAR_RUTA"); deleteRoute.setRoute("/api/routes/*"); deleteRoute.setMethod("DELETE"); deleteRoute.setModule(securityModule);

            // 4. Crear las Rutas de Administración de Permisos
            Route getPermissions = new Route(); getPermissions.setAlias("LISTAR_PERMISOS"); getPermissions.setRoute("/api/permissions"); getPermissions.setMethod("GET"); getPermissions.setModule(securityModule);
            Route createPermission = new Route(); createPermission.setAlias("CREAR_PERMISO"); createPermission.setRoute("/api/permissions"); createPermission.setMethod("POST"); createPermission.setModule(securityModule);
            Route updatePermission = new Route(); updatePermission.setAlias("MODIFICAR_PERMISO"); updatePermission.setRoute("/api/permissions/*"); updatePermission.setMethod("PUT"); updatePermission.setModule(securityModule);
            Route deletePermission = new Route(); deletePermission.setAlias("ELIMINAR_PERMISO"); deletePermission.setRoute("/api/permissions/*"); deletePermission.setMethod("DELETE"); deletePermission.setModule(securityModule);

            // Guardar todas las rutas en la BD
            List<Route> allAdminRoutes = routeRepository.saveAll(Arrays.asList(
                    getModules, createModule, updateModule, deleteModule,
                    getRoutes, createRoute, updateRoute, deleteRoute,
                    getPermissions, createPermission, updatePermission, deletePermission
            ));

            // 5. Crear el Permiso/Rol ADMIN asociando físicamente todas las rutas administrativas
            Permission adminPermission = new Permission();
            adminPermission.setAlias("ADMIN");
            adminPermission.setName("Administrador");
            adminPermission.setRoutes(allAdminRoutes); // El administrador puede gestionar la seguridad
            permissionRepository.save(adminPermission);

            // 6. Crear el Usuario Administrador inicial
            User adminUser = new User();
            adminUser.setEmail("admin@admin.com");
            adminUser.setPassword(passwordEncoder.encode("admin123"));
            adminUser.setFullName("Admin");
            adminUser.setActive(true);
            adminUser.setPermission(adminPermission);
            userRepository.save(adminUser);

            System.out.println(">>> ¡Administrador y rutas administrativas sembrados con éxito!");
        } else {
            System.out.println(">>> Base de datos ya inicializada. Omitiendo la siembra (Seed).");
        }
    }
}
