package com.ctrlchaos.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ctrlchaos.backend.entity.Categoria;
import com.ctrlchaos.backend.repository.CategoriaRepository;
import com.ctrlchaos.backend.dto.CategoriaDTO;
import com.ctrlchaos.backend.dto.CategoriaRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public List<CategoriaDTO> listar() {
        return categoriaRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public CategoriaDTO buscarPorId(Integer id) {
        return convertirDTO(obtenerCategoria(id));
    }

    @Transactional
    public CategoriaDTO crear(CategoriaRequest request) {

        Categoria categoria = new Categoria();

        categoria.setNombre(request.getNombre());
        categoria.setDescripcion(request.getDescripcion());

        return convertirDTO(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaDTO actualizar(Integer id, CategoriaRequest request) {

        Categoria categoria = obtenerCategoria(id);

        categoria.setNombre(request.getNombre());
        categoria.setDescripcion(request.getDescripcion());

        return convertirDTO(categoriaRepository.save(categoria));
    }

    @Transactional
    public void eliminar(Integer id) {

        Categoria categoria = obtenerCategoria(id);

        categoriaRepository.delete(categoria);
    }

    private Categoria obtenerCategoria(Integer id) {

        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Categoria no encontrada"));
    }

    private CategoriaDTO convertirDTO(Categoria categoria) {

        return new CategoriaDTO(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion()
        );
    }
}