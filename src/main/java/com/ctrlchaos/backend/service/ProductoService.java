package com.ctrlchaos.backend.service;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ctrlchaos.backend.entity.Producto;
import com.ctrlchaos.backend.entity.Subcategoria;
import com.ctrlchaos.backend.repository.ProductoRepository;
import com.ctrlchaos.backend.repository.SubcategoriaRepository;
import com.ctrlchaos.backend.dto.ProductoDTO;
import com.ctrlchaos.backend.dto.ProductoRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final SubcategoriaRepository subcategoriaRepository;
    private final EntityManager entityManager;

    public List<ProductoDTO> listar() {

        return productoRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public List<ProductoDTO> listarActivos() {

        return productoRepository.findByActivoTrue()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public ProductoDTO buscarPorId(Integer id) {

        return convertirDTO(obtenerProducto(id));
    }

    public ProductoDTO buscarActivoPorId(Integer id) {

        Producto producto = obtenerProducto(id);

        if (!Boolean.TRUE.equals(producto.getActivo())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Producto no disponible");
        }

        return convertirDTO(producto);
    }

    public List<ProductoDTO> listarPorSubcategoria(
            Integer subcategoriaId) {

        obtenerSubcategoria(subcategoriaId);

        return productoRepository
                .findBySubcategoriaIdAndActivoTrue(subcategoriaId)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public List<ProductoDTO> buscarPorNombre(String nombre) {

        return productoRepository
                .findByNombreContainingIgnoreCaseAndActivoTrue(nombre)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    @Transactional
    public ProductoDTO crear(ProductoRequest request) {

        Producto producto = new Producto();

        asignarDatos(producto, request);

        return convertirDTO(productoRepository.save(producto));
    }

    @Transactional
    public ProductoDTO actualizar(
            Integer id, ProductoRequest request) {

        Producto producto = obtenerProductoBloqueado(id);

        asignarDatos(producto, request);

        return convertirDTO(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(Integer id) {

        Producto producto = obtenerProductoBloqueado(id);

        producto.setActivo(false);

        productoRepository.save(producto);
    }

    @Transactional
    public ProductoDTO reactivar(Integer id) {

        Producto producto = obtenerProductoBloqueado(id);

        producto.setActivo(true);

        return convertirDTO(productoRepository.save(producto));
    }

    private void asignarDatos(
            Producto producto, ProductoRequest request) {

        Map<String, Integer> tallas = validarTallas(request);

        if (producto.getId() != null) {

            validarTallasConPedidos(producto.getId(), tallas);
        }

        producto.setNombre(request.getNombre());
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());
        producto.setTallas(tallas);
        producto.setImagenUrl(request.getImagenUrl());
        producto.setActivo(request.getActivo());

        producto.setSubcategoria(
                obtenerSubcategoria(request.getSubcategoriaId()));
    }

    private Map<String, Integer> validarTallas(
            ProductoRequest request) {

        Map<String, Integer> inventario = request.getTallas();

        if (inventario == null
                || inventario.isEmpty()
                || inventario.size() > 10) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe ingresar entre 1 y 10 tallas");
        }

        Map<String, Integer> tallas = new LinkedHashMap<>();

        long stockTotal = 0;

        for (Map.Entry<String, Integer> item
                : inventario.entrySet()) {

            String talla = item.getKey();

            Integer cantidad = item.getValue();

            if (talla == null
                    || talla.isBlank()
                    || talla.length() > 10
                    || cantidad == null
                    || cantidad < 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Talla o stock invalido");
            }

            String tallaLimpia = talla.trim();

            if (tallas.containsKey(tallaLimpia)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "No se permiten tallas duplicadas");
            }

            tallas.put(tallaLimpia, cantidad);

            stockTotal += cantidad;
        }

        if (stockTotal > Integer.MAX_VALUE) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El stock supera el limite permitido");
        }

        if (request.getStock() == null
                || stockTotal != request.getStock()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El stock total debe coincidir con la suma de las tallas");
        }

        return tallas;
    }

    private void validarTallasConPedidos(
            Integer productoId,
            Map<String, Integer> tallas) {

        Long cantidad = entityManager.createQuery(
                """
                SELECT COUNT(d)
                FROM Detalle d
                WHERE d.producto.id = :productoId
                AND d.talla NOT IN :tallas
                AND d.pedido.estado.nombre IN :estados
                """,
                Long.class)
                .setParameter("productoId", productoId)
                .setParameter("tallas", tallas.keySet())
                .setParameter("estados", List.of(
                        "PENDIENTE",
                        "PAGADO",
                        "EN PREPARACION"))
                .getSingleResult();

        if (cantidad > 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No puede eliminar tallas asociadas a pedidos activos");
        }
    }

    private Producto obtenerProducto(Integer id) {

        return productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no encontrado"));
    }

    private Producto obtenerProductoBloqueado(Integer id) {

        Producto producto = entityManager.find(
                Producto.class,
                id,
                LockModeType.PESSIMISTIC_WRITE);

        if (producto == null) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Producto no encontrado");
        }

        return producto;
    }

    private Subcategoria obtenerSubcategoria(Integer id) {

        return subcategoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Subcategoria no encontrada"));
    }

    private ProductoDTO convertirDTO(Producto producto) {

        return new ProductoDTO(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getStock(),
                producto.getImagenUrl(),
                producto.getActivo(),
                producto.getSubcategoria().getId(),
                producto.getSubcategoria().getNombre(),
                producto.getSubcategoria().getCategoria().getId(),
                producto.getSubcategoria().getCategoria().getNombre(),
                producto.getTallas()
        );
    }
}