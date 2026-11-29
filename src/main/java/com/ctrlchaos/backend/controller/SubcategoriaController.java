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
import com.ctrlchaos.backend.dto.SubcategoriaDTO;
import com.ctrlchaos.backend.dto.SubcategoriaRequest;
import com.ctrlchaos.backend.service.SubcategoriaService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SubcategoriaController {

    private final SubcategoriaService subcategoriaService;

    @GetMapping("/subcategorias")
    public ResponseEntity<List<SubcategoriaDTO>> listar() {

        return ResponseEntity.ok(
                subcategoriaService.listar());
    }

    @GetMapping("/subcategorias/{id}")
    public ResponseEntity<SubcategoriaDTO> buscarPorId(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                subcategoriaService.buscarPorId(id));
    }

    @GetMapping("/subcategorias/categoria/{categoriaId}")
    public ResponseEntity<List<SubcategoriaDTO>> listarPorCategoria(
            @PathVariable Integer categoriaId) {

        return ResponseEntity.ok(
                subcategoriaService.listarPorCategoria(categoriaId));
    }

    @PostMapping("/admin/subcategorias")
    public ResponseEntity<SubcategoriaDTO> crear(
            @Valid @RequestBody SubcategoriaRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(subcategoriaService.crear(request));
    }

    @PutMapping("/admin/subcategorias/{id}")
    public ResponseEntity<SubcategoriaDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody SubcategoriaRequest request) {

        return ResponseEntity.ok(
                subcategoriaService.actualizar(id, request));
    }

    @DeleteMapping("/admin/subcategorias/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Integer id) {

        subcategoriaService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}