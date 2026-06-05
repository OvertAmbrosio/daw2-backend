package com.cibertec.msauth.controller;

import com.cibertec.msauth.entity.Module;
import com.cibertec.msauth.service.ModuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/modules")
@RequiredArgsConstructor
public class ModuleController {
    private final ModuleService moduleService;

    @GetMapping
    public ResponseEntity<List<Module>> getAll() {
        return ResponseEntity.ok(moduleService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Module> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(moduleService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Module> create(@RequestBody Module module) {
        return ResponseEntity.status(HttpStatus.CREATED).body(moduleService.save(module));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Module> update(@PathVariable Integer id, @RequestBody Module module) {
        return ResponseEntity.ok(moduleService.update(id, module));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        moduleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
