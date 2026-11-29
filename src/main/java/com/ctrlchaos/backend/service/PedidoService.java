package com.ctrlchaos.backend.service;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;
import java.time.LocalDate;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ctrlchaos.backend.entity.Pedido;
import com.ctrlchaos.backend.entity.Detalle;
import com.ctrlchaos.backend.entity.Producto;
import com.ctrlchaos.backend.entity.Usuario;
import com.ctrlchaos.backend.entity.Estado;
import com.ctrlchaos.backend.repository.PedidoRepository;
import com.ctrlchaos.backend.repository.DetalleRepository;
import com.ctrlchaos.backend.repository.UsuarioRepository;
import com.ctrlchaos.backend.repository.EstadoRepository;
import com.ctrlchaos.backend.dto.PedidoDTO;
import com.ctrlchaos.backend.dto.PedidoRequest;
import com.ctrlchaos.backend.dto.DetalleRequest;
import com.ctrlchaos.backend.dto.EstadoPedidoRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final DetalleRepository detalleRepository;
    private final UsuarioRepository usuarioRepository;
    private final EstadoRepository estadoRepository;
    private final DetalleService detalleService;
    private final EntityManager entityManager;

    public List<PedidoDTO> listar() {

        return pedidoRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public PedidoDTO buscarPorId(Integer id) {

        return convertirDTO(obtenerPedido(id));
    }

    public List<PedidoDTO> listarPorUsuario(Integer usuarioId) {

        obtenerUsuario(usuarioId);

        return pedidoRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public List<PedidoDTO> listarPorEstado(Integer estadoId) {

        obtenerEstado(estadoId);

        return pedidoRepository.findByEstadoId(estadoId)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public PedidoDTO buscarPorIdYUsuario(
            Integer id, Integer usuarioId) {

        Pedido pedido = obtenerPedido(id);

        if (!pedido.getUsuario().getId().equals(usuarioId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Pedido no encontrado");
        }

        return convertirDTO(pedido);
    }

    @Transactional
    public PedidoDTO crear(
            Integer usuarioId, PedidoRequest request) {

        Usuario usuario = obtenerUsuario(usuarioId);

        if (!Boolean.TRUE.equals(usuario.getActivo())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "La cuenta se encuentra desactivada");
        }

        if (!"USUARIO".equals(usuario.getRol().getNombre())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo los clientes pueden realizar compras");
        }

        if (request.getDetalles() == null
                || request.getDetalles().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El pedido debe contener productos");
        }

        Estado estado = obtenerEstadoPorNombre("PENDIENTE");

        Map<Integer, Integer> cantidades = new TreeMap<>();

        for (DetalleRequest item : request.getDetalles()) {

            if (item == null
                    || item.getProductoId() == null
                    || item.getProductoId() <= 0
                    || item.getCantidad() == null
                    || item.getCantidad() <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Producto o cantidad invalida");
            }

            cantidades.merge(
                    item.getProductoId(),
                    item.getCantidad(),
                    this::sumarSeguro
            );
        }

        Pedido pedido = new Pedido();

        pedido.setFecha(LocalDate.now());
        pedido.setUsuario(usuario);
        pedido.setEstado(estado);

        List<Detalle> detalles = new ArrayList<>();

        Integer total = 0;

        for (Map.Entry<Integer, Integer> item
                : cantidades.entrySet()) {

            Producto producto = obtenerProductoBloqueado(
                    item.getKey());

            Integer cantidad = item.getValue();

            if (!Boolean.TRUE.equals(producto.getActivo())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Producto no disponible: "
                                + producto.getNombre());
            }

            if (producto.getStock() < cantidad) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Stock insuficiente para: "
                                + producto.getNombre());
            }

            Integer precioUnitario = producto.getPrecio();

            Integer subtotal;

            try {

                subtotal = Math.multiplyExact(
                        precioUnitario, cantidad);

            } catch (ArithmeticException ex) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El subtotal supera el monto permitido");
            }

            total = sumarSeguro(total, subtotal);

            Detalle detalle = new Detalle();

            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precioUnitario);
            detalle.setSubtotal(subtotal);
            detalle.setPedido(pedido);

            detalles.add(detalle);

            producto.setStock(
                    producto.getStock() - cantidad);
        }

        pedido.setTotal(total);

        Pedido pedidoGuardado = pedidoRepository.save(pedido);

        detalleRepository.saveAll(detalles);

        return convertirDTO(pedidoGuardado);
    }

    @Transactional
    public PedidoDTO actualizarEstado(
            Integer id, EstadoPedidoRequest request) {

        Pedido pedido = entityManager.find(
                Pedido.class,
                id,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (pedido == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Pedido no encontrado");
        }

        Estado nuevoEstado = obtenerEstado(
                request.getEstadoId());

        String estadoActual = pedido.getEstado().getNombre();
        String estadoNuevo = nuevoEstado.getNombre();

        if (estadoActual.equals(estadoNuevo)) {

            return convertirDTO(pedido);
        }

        if (!transicionValida(estadoActual, estadoNuevo)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se permite cambiar de "
                            + estadoActual + " a " + estadoNuevo);
        }

        if ("CANCELADO".equals(estadoNuevo)) {

            devolverStock(pedido);
        }

        pedido.setEstado(nuevoEstado);

        return convertirDTO(pedidoRepository.save(pedido));
    }

    private boolean transicionValida(
            String actual, String nuevo) {

        return switch (actual) {

            case "PENDIENTE" ->
                    "PAGADO".equals(nuevo)
                    || "CANCELADO".equals(nuevo);

            case "PAGADO" ->
                    "EN PREPARACION".equals(nuevo)
                    || "CANCELADO".equals(nuevo);

            case "EN PREPARACION" ->
                    "ENVIADO".equals(nuevo)
                    || "CANCELADO".equals(nuevo);

            case "ENVIADO" ->
                    "ENTREGADO".equals(nuevo);

            default -> false;
        };
    }

    private void devolverStock(Pedido pedido) {

        List<Detalle> detalles =
                detalleRepository.findByPedidoId(pedido.getId());

        Map<Integer, Integer> cantidades = new TreeMap<>();

        for (Detalle detalle : detalles) {

            cantidades.merge(
                    detalle.getProducto().getId(),
                    detalle.getCantidad(),
                    this::sumarSeguro
            );
        }

        for (Map.Entry<Integer, Integer> item
                : cantidades.entrySet()) {

            Producto producto = obtenerProductoBloqueado(
                    item.getKey());

            producto.setStock(
                    sumarSeguro(
                            producto.getStock(),
                            item.getValue()
                    )
            );
        }
    }

    private Integer sumarSeguro(Integer a, Integer b) {

        try {

            return Math.addExact(a, b);

        } catch (ArithmeticException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El valor supera el limite permitido");
        }
    }

    private Pedido obtenerPedido(Integer id) {

        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Pedido no encontrado"));
    }

    private Usuario obtenerUsuario(Integer id) {

        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"));
    }

    private Estado obtenerEstado(Integer id) {

        return estadoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Estado no encontrado"));
    }

    private Estado obtenerEstadoPorNombre(String nombre) {

        return estadoRepository.findByNombre(nombre)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Estado no configurado"));
    }

    private Producto obtenerProductoBloqueado(Integer id) {

        Producto producto = entityManager.find(
                Producto.class,
                id,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (producto == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Producto no encontrado");
        }

        return producto;
    }

    private PedidoDTO convertirDTO(Pedido pedido) {

        return new PedidoDTO(
                pedido.getId(),
                pedido.getFecha(),
                pedido.getTotal(),
                pedido.getUsuario().getId(),
                pedido.getUsuario().getNombre(),
                pedido.getUsuario().getApellido(),
                pedido.getEstado().getId(),
                pedido.getEstado().getNombre(),
                detalleService.listarPorPedido(pedido.getId())
        );
    }
}