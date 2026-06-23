package br.com.estoque.service;

import br.com.estoque.domain.Brand;
import br.com.estoque.dto.BrandRequest;
import br.com.estoque.dto.BrandResponse;
import br.com.estoque.exception.BusinessException;
import br.com.estoque.exception.ResourceNotFoundException;
import br.com.estoque.repository.BrandRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BrandService {

    private final BrandRepository repository;

    public BrandService(BrandRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public BrandResponse create(BrandRequest request) {
        String name = normalize(request.name());
        if (repository.existsByNameIgnoreCase(name)) {
            throw new BusinessException("Ja existe uma marca com esse nome");
        }
        return toResponse(repository.save(new Brand(name)));
    }

    @Transactional(readOnly = true)
    public List<BrandResponse> findAll() {
        return repository.findAll(Sort.by("name")).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BrandResponse findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public BrandResponse update(Long id, BrandRequest request) {
        Brand brand = findEntity(id);
        String name = normalize(request.name());
        if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new BusinessException("Ja existe uma marca com esse nome");
        }
        brand.rename(name);
        return toResponse(brand);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findEntity(id));
        repository.flush();
    }

    Brand findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marca nao encontrada: " + id));
    }

    private BrandResponse toResponse(Brand brand) {
        return new BrandResponse(brand.getId(), brand.getName());
    }

    private String normalize(String value) {
        return value.trim().replaceAll("\\s+", " ");
    }
}
