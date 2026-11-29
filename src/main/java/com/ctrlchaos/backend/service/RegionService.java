package com.ctrlchaos.backend.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Sort;
import com.ctrlchaos.backend.entity.Region;
import com.ctrlchaos.backend.repository.RegionRepository;
import com.ctrlchaos.backend.dto.RegionDTO;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RegionService {

    private final RegionRepository regionRepository;

    public List<RegionDTO> listar() {

        return regionRepository.findAll(Sort.by("id"))
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public RegionDTO buscarPorId(Integer id) {

        Region region = regionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Region no encontrada"));

        return convertirDTO(region);
    }

    private RegionDTO convertirDTO(Region region) {

        return new RegionDTO(
                region.getId(),
                region.getNombre()
        );
    }
}