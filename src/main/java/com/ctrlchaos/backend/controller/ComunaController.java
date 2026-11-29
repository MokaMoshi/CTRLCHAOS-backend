package com.ctrlchaos.backend.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.ctrlchaos.backend.dto.ComunaDTO;
import com.ctrlchaos.backend.service.ComunaService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/comunas")
@RequiredArgsConstructor
public class ComunaController {

    private final ComunaService comunaService;

    @GetMapping
    public ResponseEntity<List<ComunaDTO>> listar() {

        return ResponseEntity.ok(
                comunaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComunaDTO> buscarPorId(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                comunaService.buscarPorId(id));
    }

    @GetMapping("/region/{regionId}")
    public ResponseEntity<List<ComunaDTO>> listarPorRegion(
            @PathVariable Integer regionId) {

        return ResponseEntity.ok(
                comunaService.listarPorRegion(regionId));
    }
}