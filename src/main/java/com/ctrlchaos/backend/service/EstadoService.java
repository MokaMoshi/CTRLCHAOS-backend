package com.ctrlchaos.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ctrlchaos.backend.entity.Estado;
import com.ctrlchaos.backend.repository.EstadoRepository;
import com.ctrlchaos.backend.dto.EstadoDTO;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EstadoService {

    private final EstadoRepository estadoRepository;

    public List<EstadoDTO> listar() {

        return estadoRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public EstadoDTO buscarPorId(Integer id) {

        Estado estado = estadoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Estado no encontrado"));

        return convertirDTO(estado);
    }

    private EstadoDTO convertirDTO(Estado estado) {

        return new EstadoDTO(
                estado.getId(),
                estado.getNombre()
        );
    }
}