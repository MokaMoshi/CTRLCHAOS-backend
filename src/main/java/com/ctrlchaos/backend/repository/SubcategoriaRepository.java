package com.ctrlchaos.backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.ctrlchaos.backend.entity.Subcategoria;

@Repository
public interface SubcategoriaRepository extends JpaRepository<Subcategoria, Integer> {

    List<Subcategoria> findByCategoriaId(Integer categoriaId);
}