package com.ctrlchaos.backend.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.ctrlchaos.backend.dto.RegionDTO;
import com.ctrlchaos.backend.service.RegionService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/regiones")
@RequiredArgsConstructor
public class RegionController {

    private final RegionService regionService;

    @GetMapping
    public ResponseEntity<List<RegionDTO>> listar() {

        return ResponseEntity.ok(
                regionService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegionDTO> buscarPorId(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                regionService.buscarPorId(id));
    }
}