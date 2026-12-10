package com.dmart.dmart.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.dmart.dmart.entity.ProductDistribute;

public interface ProductDistributeRepository extends JpaRepository<ProductDistribute, Integer> {
    List<ProductDistribute> findByManufactureId(Integer manufactureId);
    List<ProductDistribute> findByProductId(Integer productId);
}
