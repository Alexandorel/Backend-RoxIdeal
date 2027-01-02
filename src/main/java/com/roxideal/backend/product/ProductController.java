package com.roxideal.backend.product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // filter
    @GetMapping
    public List<ProductDto> search(@RequestParam(required = false) Long categoryId,
                                   @RequestParam(required = false) String q,
                                   @RequestParam(defaultValue = "false") boolean inStock) {
        return service.search(categoryId, q, inStock);
    }

    // the shop: one page, with filters and sort
    @GetMapping("/catalog")
    public PagedModel<ProductDto> catalog(@Valid @ModelAttribute ProductFilter filter,
                                          @RequestParam(defaultValue = "REC") ProductSort sort,
                                          @RequestParam(defaultValue = "0") @Min(0) int page,
                                          @RequestParam(defaultValue = "12") @Min(1) @Max(60) int size) {
        return new PagedModel<>(service.findPage(filter, sort, page, size));
    }

    @GetMapping("/facets")
    public ProductFacets facets() {
        return service.facets();
    }

    @GetMapping("/{id}")
    public ProductDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDto create(@Valid @RequestBody ProductRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public ProductDto update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PutMapping(path = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductDto changeImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        return service.changeImage(id, file);
    }

    @DeleteMapping("/{id}/image")
    public ProductDto removeImage(@PathVariable Long id) {
        return service.removeImage(id);
    }
}
