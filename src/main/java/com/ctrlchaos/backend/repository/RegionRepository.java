package com.ctrlchaos.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.ctrlchaos.backend.entity.Region;

@Repository
public interface RegionRepository extends JpaRepository<Region, Integer> {
}