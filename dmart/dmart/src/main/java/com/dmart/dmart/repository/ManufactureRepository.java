package com.dmart.dmart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.dmart.dmart.entity.Manufacture;

public interface ManufactureRepository extends JpaRepository<Manufacture, Integer> {
}
