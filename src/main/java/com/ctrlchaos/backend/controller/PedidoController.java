package com.ctrlchaos.backend.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import com.ctrlchaos.backend.dto.PedidoDTO;
import com.ctrlchaos.backend.dto.PedidoRequest;
import com.ctrlchaos.backend.dto.EstadoPedidoRequest;
import com.ctrlchaos.backend.service.PedidoService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    @GetMapping
    public ResponseEntity<List<PedidoDTO>> listar() {

        return ResponseEntity.ok(
                pedidoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoDTO> buscarPorId(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                pedidoService.buscarPorId(id));
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<PedidoDTO>> listarPorUsuario(
            @PathVariable Integer usuarioId) {

        return ResponseEntity.ok(
                pedidoService.listarPorUsuario(usuarioId));
    }

    @GetMapping("/estado/{estadoId}")
    public ResponseEntity<List<PedidoDTO>> listarPorEstado(
            @PathVariable Integer estadoId) {

        return ResponseEntity.ok(
                pedidoService.listarPorEstado(estadoId));
    }

    @GetMapping("/mis-pedidos")
    public ResponseEntity<List<PedidoDTO>> misPedidos(
            @AuthenticationPrincipal Integer usuarioId) {

        return ResponseEntity.ok(
                pedidoService.listarPorUsuario(usuarioId));
    }

    @GetMapping("/mis-pedidos/{id}")
    public ResponseEntity<PedidoDTO> buscarMiPedido(
            @PathVariable Integer id,
            @AuthenticationPrincipal Integer usuarioId) {

        return ResponseEntity.ok(
                pedidoService.buscarPorIdYUsuario(
                        id, usuarioId));
    }

    @PostMapping
    public ResponseEntity<PedidoDTO> crear(
            @AuthenticationPrincipal Integer usuarioId,
            @Valid @RequestBody PedidoRequest request) {

        PedidoDTO pedido = pedidoService.crear(
                usuarioId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(pedido);
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<PedidoDTO> actualizarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody EstadoPedidoRequest request) {

        return ResponseEntity.ok(
                pedidoService.actualizarEstado(
                        id, request));
    }
}