package com.ctrlchaos.backend.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.ctrlchaos.backend.dto.EstadoDTO;
import com.ctrlchaos.backend.service.EstadoService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/estados")
@RequiredArgsConstructor
public class EstadoController {

    private final EstadoService estadoService;

    @GetMapping
    public ResponseEntity<List<EstadoDTO>> listar() {

        return ResponseEntity.ok(
                estadoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstadoDTO> buscarPorId(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                estadoService.buscarPorId(id));
    }
}