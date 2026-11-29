package com.ctrlchaos.backend.service;

import java.util.List;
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

        Producto producto = obtenerProducto(id);

        asignarDatos(producto, request);

        return convertirDTO(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(Integer id) {

        Producto producto = obtenerProducto(id);

        producto.setActivo(false);

        productoRepository.save(producto);
    }

    @Transactional
    public ProductoDTO reactivar(Integer id) {

        Producto producto = obtenerProducto(id);

        producto.setActivo(true);

        return convertirDTO(productoRepository.save(producto));
    }

    private void asignarDatos(
            Producto producto, ProductoRequest request) {

        producto.setNombre(request.getNombre());
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());
        producto.setImagenUrl(request.getImagenUrl());
        producto.setActivo(request.getActivo());

        producto.setSubcategoria(
                obtenerSubcategoria(request.getSubcategoriaId()));
    }

    private Producto obtenerProducto(Integer id) {

        return productoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no encontrado"));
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
                producto.getSubcategoria().getCategoria().getNombre()
        );
    }
}