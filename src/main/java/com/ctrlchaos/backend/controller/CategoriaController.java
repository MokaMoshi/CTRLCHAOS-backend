package com.ctrlchaos.backend.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import com.ctrlchaos.backend.dto.CategoriaDTO;
import com.ctrlchaos.backend.dto.CategoriaRequest;
import com.ctrlchaos.backend.service.CategoriaService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CategoriaController {

    private final CategoriaService categoriaService;

    @GetMapping("/categorias")
    public ResponseEntity<List<CategoriaDTO>> listar() {

        return ResponseEntity.ok(
                categoriaService.listar());
    }

    @GetMapping("/categorias/{id}")
    public ResponseEntity<CategoriaDTO> buscarPorId(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                categoriaService.buscarPorId(id));
    }

    @PostMapping("/admin/categorias")
    public ResponseEntity<CategoriaDTO> crear(
            @Valid @RequestBody CategoriaRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoriaService.crear(request));
    }

    @PutMapping("/admin/categorias/{id}")
    public ResponseEntity<CategoriaDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody CategoriaRequest request) {

        return ResponseEntity.ok(
                categoriaService.actualizar(id, request));
    }

    @DeleteMapping("/admin/categorias/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Integer id) {

        categoriaService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}