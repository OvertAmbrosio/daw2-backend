package com.cibertec.msauth.service;

import com.cibertec.msauth.entity.Module;
import com.cibertec.msauth.repository.ModuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ModuleService {

    private final ModuleRepository moduleRepository;

    public List<Module> findAll() {
        return moduleRepository.findAll();
    }

    public Module findById(Integer id) {
        return moduleRepository.findById(id).orElseThrow(
                () -> new RuntimeException("El modulo no existe")
        );
    }

    public Module save(Module module) {
        if (module.getAlias() != null) {
            module.setAlias(module.getAlias().toUpperCase());
        }

        return moduleRepository.save(module);
    }

    public Module update(Integer id, Module moduleDetails) {
        Module module = findById(id);
        module.setName(moduleDetails.getName());
        module.setAlias(moduleDetails.getAlias() != null ? moduleDetails.getAlias().toUpperCase() : null);

        return moduleRepository.save(module);
    }

    public void delete(Integer id) {
        Module module = findById(id);
        moduleRepository.delete(module);
    }
}
