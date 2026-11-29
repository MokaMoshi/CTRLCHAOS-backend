package com.ctrlchaos.backend.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.ctrlchaos.backend.entity.Detalle;

@Repository
public interface DetalleRepository extends JpaRepository<Detalle, Integer> {

    List<Detalle> findByPedidoId(Integer pedidoId);
}