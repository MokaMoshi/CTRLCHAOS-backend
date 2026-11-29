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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import com.ctrlchaos.backend.dto.ProductoDTO;
import com.ctrlchaos.backend.dto.ProductoRequest;
import com.ctrlchaos.backend.service.ProductoService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping("/productos")
    public ResponseEntity<List<ProductoDTO>> listarActivos() {

        return ResponseEntity.ok(
                productoService.listarActivos());
    }

    @GetMapping("/productos/{id}")
    public ResponseEntity<ProductoDTO> buscarActivoPorId(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                productoService.buscarActivoPorId(id));
    }

    @GetMapping("/productos/subcategoria/{subcategoriaId}")
    public ResponseEntity<List<ProductoDTO>> listarPorSubcategoria(
            @PathVariable Integer subcategoriaId) {

        return ResponseEntity.ok(
                productoService.listarPorSubcategoria(subcategoriaId));
    }

    @GetMapping("/productos/buscar")
    public ResponseEntity<List<ProductoDTO>> buscarPorNombre(
            @RequestParam String nombre) {

        return ResponseEntity.ok(
                productoService.buscarPorNombre(nombre));
    }

    @GetMapping("/admin/productos")
    public ResponseEntity<List<ProductoDTO>> listar() {

        return ResponseEntity.ok(
                productoService.listar());
    }

    @GetMapping("/admin/productos/{id}")
    public ResponseEntity<ProductoDTO> buscarPorId(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                productoService.buscarPorId(id));
    }

    @PostMapping("/admin/productos")
    public ResponseEntity<ProductoDTO> crear(
            @Valid @RequestBody ProductoRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productoService.crear(request));
    }

    @PutMapping("/admin/productos/{id}")
    public ResponseEntity<ProductoDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ProductoRequest request) {

        return ResponseEntity.ok(
                productoService.actualizar(id, request));
    }

    @DeleteMapping("/admin/productos/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Integer id) {

        productoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/admin/productos/{id}/reactivar")
    public ResponseEntity<ProductoDTO> reactivar(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                productoService.reactivar(id));
    }
}