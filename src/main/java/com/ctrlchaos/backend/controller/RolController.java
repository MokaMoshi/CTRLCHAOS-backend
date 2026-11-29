package com.ctrlchaos.backend.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.ctrlchaos.backend.dto.RolDTO;
import com.ctrlchaos.backend.service.RolService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RolController {

    private final RolService rolService;

    @GetMapping
    public ResponseEntity<List<RolDTO>> listar() {

        return ResponseEntity.ok(
                rolService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RolDTO> buscarPorId(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                rolService.buscarPorId(id));
    }
}