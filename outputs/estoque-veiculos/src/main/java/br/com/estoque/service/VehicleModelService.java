package br.com.estoque.service;

import br.com.estoque.domain.Brand;
import br.com.estoque.domain.VehicleModel;
import br.com.estoque.dto.ModelRequest;
import br.com.estoque.dto.ModelResponse;
import br.com.estoque.exception.BusinessException;
import br.com.estoque.exception.ResourceNotFoundException;
import br.com.estoque.repository.VehicleModelRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VehicleModelService {

    private final VehicleModelRepository repository;
    private final BrandService brandService;

    public VehicleModelService(VehicleModelRepository repository, BrandService brandService) {
        this.repository = repository;
        this.brandService = brandService;
    }

    @Transactional
    public ModelResponse create(ModelRequest request) {
        String name = normalize(request.name());
        assertUnique(name, request.brandId(), null);
        Brand brand = brandService.findEntity(request.brandId());
        return toResponse(repository.save(new VehicleModel(name, brand)));
    }

    @Transactional(readOnly = true)
    public List<ModelResponse> findAll(Long brandId) {
        List<VehicleModel> models = brandId == null
                ? repository.findAll(Sort.by("name"))
                : repository.findAllByBrandIdOrderByName(brandId);
        return models.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ModelResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public ModelResponse update(Long id, ModelRequest request) {
        VehicleModel model = findEntity(id);
        String name = normalize(request.name());
        assertUnique(name, request.brandId(), id);
        model.update(name, brandService.findEntity(request.brandId()));
        return toResponse(model);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findEntity(id));
        repository.flush();
    }

    VehicleModel findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Modelo nao encontrado: " + id));
    }

    private void assertUnique(String name, Long brandId, Long ignoredId) {
        boolean exists = ignoredId == null
                ? repository.existsByNameIgnoreCaseAndBrandId(name, brandId)
                : repository.existsByNameIgnoreCaseAndBrandIdAndIdNot(name, brandId, ignoredId);
        if (exists) {
            throw new BusinessException("Ja existe esse modelo para a marca informada");
        }
    }

    private ModelResponse toResponse(VehicleModel model) {
        return new ModelResponse(model.getId(), model.getName(),
                model.getBrand().getId(), model.getBrand().getName());
    }

    private String normalize(String value) {
        return value.trim().replaceAll("\\s+", " ");
    }
}
