package br.com.estoque.service;

import br.com.estoque.domain.Vehicle;
import br.com.estoque.domain.VehicleModel;
import br.com.estoque.domain.VehicleStatus;
import br.com.estoque.dto.VehicleRequest;
import br.com.estoque.dto.VehicleResponse;
import br.com.estoque.exception.ResourceNotFoundException;
import br.com.estoque.repository.VehicleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class VehicleService {

    private final VehicleRepository repository;
    private final VehicleModelService modelService;

    public VehicleService(VehicleRepository repository, VehicleModelService modelService) {
        this.repository = repository;
        this.modelService = modelService;
    }

    @Transactional
    public VehicleResponse create(VehicleRequest request) {
        VehicleModel model = modelService.findEntity(request.modelId());
        Vehicle vehicle = new Vehicle(model, request.year(), normalize(request.color()),
                request.price(), request.mileage(), request.status());
        return toResponse(repository.save(vehicle));
    }

    @Transactional(readOnly = true)
    public Page<VehicleResponse> findAll(Long brandId, Long modelId, BigDecimal minPrice,
                                         BigDecimal maxPrice, Integer year, VehicleStatus status,
                                         Pageable pageable) {
        Specification<Vehicle> filters = Specification.allOf(
                VehicleSpecifications.brand(brandId), VehicleSpecifications.model(modelId),
                VehicleSpecifications.minimumPrice(minPrice), VehicleSpecifications.maximumPrice(maxPrice),
                VehicleSpecifications.year(year), VehicleSpecifications.status(status));
        return repository.findAll(filters, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public VehicleResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public VehicleResponse update(Long id, VehicleRequest request) {
        Vehicle vehicle = findEntity(id);
        vehicle.update(modelService.findEntity(request.modelId()), request.year(),
                normalize(request.color()), request.price(), request.mileage(), request.status());
        return toResponse(vehicle);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findEntity(id));
    }

    private Vehicle findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Veiculo nao encontrado: " + id));
    }

    private VehicleResponse toResponse(Vehicle vehicle) {
        VehicleModel model = vehicle.getModel();
        return new VehicleResponse(vehicle.getId(), model.getId(), model.getName(),
                model.getBrand().getId(), model.getBrand().getName(), vehicle.getYear(),
                vehicle.getColor(), vehicle.getPrice(), vehicle.getMileage(), vehicle.getStatus());
    }

    private String normalize(String value) {
        return value.trim().replaceAll("\\s+", " ");
    }
}
