package com.ctrlchaos.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ctrlchaos.backend.entity.Detalle;
import com.ctrlchaos.backend.repository.DetalleRepository;
import com.ctrlchaos.backend.repository.PedidoRepository;
import com.ctrlchaos.backend.dto.DetalleDTO;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DetalleService {

    private final DetalleRepository detalleRepository;
    private final PedidoRepository pedidoRepository;

    public List<DetalleDTO> listarPorPedido(Integer pedidoId) {

        if (!pedidoRepository.existsById(pedidoId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Pedido no encontrado");
        }

        return detalleRepository.findByPedidoId(pedidoId)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    private DetalleDTO convertirDTO(Detalle detalle) {

        return new DetalleDTO(
                detalle.getId(),
                detalle.getProducto().getId(),
                detalle.getProducto().getNombre(),
                detalle.getProducto().getImagenUrl(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getSubtotal(),
                detalle.getTalla()
        );
    }
}