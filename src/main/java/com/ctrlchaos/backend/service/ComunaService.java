package com.ctrlchaos.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Sort;
import com.ctrlchaos.backend.entity.Comuna;
import com.ctrlchaos.backend.repository.ComunaRepository;
import com.ctrlchaos.backend.repository.RegionRepository;
import com.ctrlchaos.backend.dto.ComunaDTO;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ComunaService {

    private final ComunaRepository comunaRepository;
    private final RegionRepository regionRepository;

    public List<ComunaDTO> listar() {

        return comunaRepository.findAll(Sort.by("nombre"))
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public ComunaDTO buscarPorId(Integer id) {

        Comuna comuna = comunaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Comuna no encontrada"));

        return convertirDTO(comuna);
    }

    public List<ComunaDTO> listarPorRegion(Integer regionId) {

        if (!regionRepository.existsById(regionId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Region no encontrada");
        }

        return comunaRepository
                .findByRegionIdOrderByNombreAsc(regionId)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    private ComunaDTO convertirDTO(Comuna comuna) {

        return new ComunaDTO(
                comuna.getId(),
                comuna.getNombre(),
                comuna.getRegion().getId(),
                comuna.getRegion().getNombre()
        );
    }
}