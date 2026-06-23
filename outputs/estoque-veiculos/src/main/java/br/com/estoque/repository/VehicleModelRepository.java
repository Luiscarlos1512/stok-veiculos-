package br.com.estoque.repository;

import br.com.estoque.domain.VehicleModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleModelRepository extends JpaRepository<VehicleModel, Long> {
    List<VehicleModel> findAllByBrandIdOrderByName(Long brandId);
    boolean existsByNameIgnoreCaseAndBrandId(String name, Long brandId);
    boolean existsByNameIgnoreCaseAndBrandIdAndIdNot(String name, Long brandId, Long id);
}
