package com.roxideal.backend.brand;

import com.roxideal.backend.product.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BrandService {

    private final BrandRepository repository;
    private final ProductRepository productRepository;

    public BrandService(BrandRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    public List<BrandDto> findAll() {
        return repository.findAll(Sort.by("name")).stream().map(BrandDto::from).toList();
    }

    public BrandDto create(BrandRequest request) {
        if (repository.existsByName(request.name())) {
            throw new DuplicateBrandException(request.name());
        }
        if (repository.existsBySlug(request.slug())) {
            throw new DuplicateBrandException(request.slug());
        }
        return BrandDto.from(repository.save(new Brand(request.name(), request.slug())));
    }

    @Transactional
    public BrandDto update(Long id, BrandRequest request) {
        Brand brand = repository.findById(id)
                .orElseThrow(() -> new BrandNotFoundException(id));
        // the brand's own name/slug isn't a duplicate
        if (!brand.getName().equals(request.name()) && repository.existsByName(request.name())) {
            throw new DuplicateBrandException(request.name());
        }
        if (!brand.getSlug().equals(request.slug()) && repository.existsBySlug(request.slug())) {
            throw new DuplicateBrandException(request.slug());
        }
        brand.update(request.name(), request.slug());
        return BrandDto.from(brand);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new BrandNotFoundException(id);
        }
        if (productRepository.existsByBrandId(id)) {
            throw new BrandInUseException(id);
        }
        repository.deleteById(id);
    }
}
