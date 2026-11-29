package com.ctrlchaos.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ctrlchaos.backend.entity.Categoria;
import com.ctrlchaos.backend.entity.Subcategoria;
import com.ctrlchaos.backend.repository.CategoriaRepository;
import com.ctrlchaos.backend.repository.SubcategoriaRepository;
import com.ctrlchaos.backend.dto.SubcategoriaDTO;
import com.ctrlchaos.backend.dto.SubcategoriaRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubcategoriaService {

    private final SubcategoriaRepository subcategoriaRepository;
    private final CategoriaRepository categoriaRepository;

    public List<SubcategoriaDTO> listar() {

        return subcategoriaRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public SubcategoriaDTO buscarPorId(Integer id) {

        return convertirDTO(obtenerSubcategoria(id));
    }

    public List<SubcategoriaDTO> listarPorCategoria(Integer categoriaId) {

        obtenerCategoria(categoriaId);

        return subcategoriaRepository.findByCategoriaId(categoriaId)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    @Transactional
    public SubcategoriaDTO crear(SubcategoriaRequest request) {

        Subcategoria subcategoria = new Subcategoria();

        subcategoria.setNombre(request.getNombre());
        subcategoria.setDescripcion(request.getDescripcion());
        subcategoria.setCategoria(
                obtenerCategoria(request.getCategoriaId()));

        return convertirDTO(subcategoriaRepository.save(subcategoria));
    }

    @Transactional
    public SubcategoriaDTO actualizar(
            Integer id, SubcategoriaRequest request) {

        Subcategoria subcategoria = obtenerSubcategoria(id);

        subcategoria.setNombre(request.getNombre());
        subcategoria.setDescripcion(request.getDescripcion());
        subcategoria.setCategoria(
                obtenerCategoria(request.getCategoriaId()));

        return convertirDTO(subcategoriaRepository.save(subcategoria));
    }

    @Transactional
    public void eliminar(Integer id) {

        Subcategoria subcategoria = obtenerSubcategoria(id);

        subcategoriaRepository.delete(subcategoria);
    }

    private Subcategoria obtenerSubcategoria(Integer id) {

        return subcategoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Subcategoria no encontrada"));
    }

    private Categoria obtenerCategoria(Integer id) {

        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Categoria no encontrada"));
    }

    private SubcategoriaDTO convertirDTO(Subcategoria subcategoria) {

        return new SubcategoriaDTO(
                subcategoria.getId(),
                subcategoria.getNombre(),
                subcategoria.getDescripcion(),
                subcategoria.getCategoria().getId(),
                subcategoria.getCategoria().getNombre()
        );
    }
}