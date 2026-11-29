package com.ctrlchaos.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ctrlchaos.backend.entity.Rol;
import com.ctrlchaos.backend.repository.RolRepository;
import com.ctrlchaos.backend.dto.RolDTO;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RolService {

    private final RolRepository rolRepository;

    public List<RolDTO> listar() {

        return rolRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public RolDTO buscarPorId(Integer id) {

        Rol rol = rolRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Rol no encontrado"));

        return convertirDTO(rol);
    }

    private RolDTO convertirDTO(Rol rol) {

        return new RolDTO(
                rol.getId(),
                rol.getNombre()
        );
    }
}