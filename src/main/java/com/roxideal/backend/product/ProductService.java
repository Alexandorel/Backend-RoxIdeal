package com.roxideal.backend.product;

import com.roxideal.backend.brand.Brand;
import com.roxideal.backend.brand.BrandDto;
import com.roxideal.backend.brand.BrandNotFoundException;
import com.roxideal.backend.brand.BrandRepository;
import com.roxideal.backend.category.Category;
import com.roxideal.backend.category.CategoryNotFoundException;
import com.roxideal.backend.category.CategoryRepository;
import com.roxideal.backend.finish.Finish;
import com.roxideal.backend.finish.FinishNotFoundException;
import com.roxideal.backend.finish.FinishRepository;
import com.roxideal.backend.image.ImageStorage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;
    private final FinishRepository finishRepository;
    private final BrandRepository brandRepository;
    private final ImageStorage imageStorage;

    public ProductService(ProductRepository repository, CategoryRepository categoryRepository,
                          FinishRepository finishRepository, BrandRepository brandRepository,
                          ImageStorage imageStorage) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.finishRepository = finishRepository;
        this.brandRepository = brandRepository;
        this.imageStorage = imageStorage;
    }

    public List<ProductDto> search(Long categoryId, String q, boolean inStock) {
        String text = StringUtils.hasText(q) ? q.trim() : null;
        return repository.search(categoryId, text, inStock).stream().map(ProductDto::from).toList();
    }

    @Transactional(readOnly = true)
    public Page<ProductDto> findPage(ProductFilter filter, ProductSort sort, int page, int size) {
        return repository.findAll(ProductSpecifications.matching(filter), PageRequest.of(page, size, sort.sort()))
                .map(ProductDto::from);
    }

    @Transactional(readOnly = true)
    public ProductFacets facets() {
        Map<String, Long> categories = new LinkedHashMap<>();
        repository.countByCategory().forEach(row -> categories.put(row.slug(), row.count()));
        List<BrandDto> brands = repository.findBrandsInUse().stream().map(BrandDto::from).toList();
        return new ProductFacets(repository.count(), categories, brands);
    }

    public ProductDto findById(Long id) {
        return repository.findById(id)
                .map(ProductDto::from)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public ProductDto create(ProductRequest request) {
        if (repository.existsBySku(request.sku())) {
            throw new DuplicateSkuException(request.sku());
        }
        Product product = new Product(
                request.name(), request.description(), request.price(),
                request.stock(), request.imageUrl(),
                request.unit(), findCategory(request.categoryId()),
                request.sku(), findBrand(request.brandId()), request.spec(), findFinish(request.finishId()),
                request.tag(), request.coverage(), request.care(), request.swatch(), request.specs());
        return ProductDto.from(repository.save(product));
    }

    @Transactional
    public ProductDto update(Long id, ProductRequest request) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        if (!product.getSku().equals(request.sku()) && repository.existsBySku(request.sku())) {
            throw new DuplicateSkuException(request.sku());
        }
        product.update(request.name(), request.description(), request.price(),
                request.stock(), request.imageUrl(),
                request.unit(), findCategory(request.categoryId()),
                request.sku(), findBrand(request.brandId()), request.spec(), findFinish(request.finishId()),
                request.tag(), request.coverage(), request.care(), request.swatch(), request.specs());
        return ProductDto.from(product);
    }

    public void delete(Long id) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        repository.delete(product);
        imageStorage.delete(product.getImageUrl());
    }

    // the old file is deleted before the commit;
    @Transactional
    public ProductDto changeImage(Long id, MultipartFile file) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        String old = product.getImageUrl();
        product.changeImage(imageStorage.store(file));
        imageStorage.delete(old);
        return ProductDto.from(product);
    }

    @Transactional
    public ProductDto removeImage(Long id) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        String old = product.getImageUrl();
        product.changeImage(null);
        imageStorage.delete(old);
        return ProductDto.from(product);
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    private Finish findFinish(Long id) {
        if (id == null) {
            return null;
        }
        return finishRepository.findById(id)
                .orElseThrow(() -> new FinishNotFoundException(id));
    }

    private Brand findBrand(Long id) {
        if (id == null) {
            return null;
        }
        return brandRepository.findById(id)
                .orElseThrow(() -> new BrandNotFoundException(id));
    }
}
