package com.roxideal.backend.brand;

import com.roxideal.backend.product.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BrandServiceTest {

    @Mock
    BrandRepository repository;

    @Mock
    ProductRepository productRepository;

    @InjectMocks
    BrandService service;

    static Brand brand(Long id, String name, String slug) {
        Brand brand = new Brand(name, slug);
        ReflectionTestUtils.setField(brand, "id", id);
        return brand;
    }

    @Test
    void create_savesNewBrand() {
        when(repository.save(any(Brand.class))).thenAnswer(inv -> inv.getArgument(0));

        BrandDto created = service.create(new BrandRequest("Oikos", "oikos"));

        assertEquals("Oikos", created.name());
        assertEquals("oikos", created.slug());
    }

    @Test
    void create_duplicateName_rejected() {
        when(repository.existsByName("San Marco")).thenReturn(true);

        assertThrows(DuplicateBrandException.class,
                () -> service.create(new BrandRequest("San Marco", "san-marco-2")));
        verify(repository, never()).save(any());
    }

    @Test
    void create_duplicateSlug_rejected() {
        when(repository.existsBySlug("san-marco")).thenReturn(true);

        assertThrows(DuplicateBrandException.class,
                () -> service.create(new BrandRequest("San Marco Group", "san-marco")));
        verify(repository, never()).save(any());
    }

    @Test
    void update_sameNameAndSlug_allowed() {
        when(repository.findById(1L)).thenReturn(Optional.of(brand(1L, "San Marco", "san-marco")));

        BrandDto updated = service.update(1L, new BrandRequest("San Marco", "san-marco"));

        assertEquals("San Marco", updated.name());
    }

    @Test
    void delete_brandWithProducts_rejected() {
        when(repository.existsById(1L)).thenReturn(true);
        when(productRepository.existsByBrandId(1L)).thenReturn(true);

        assertThrows(BrandInUseException.class, () -> service.delete(1L));
        verify(repository, never()).deleteById(any());
    }

    @Test
    void delete_unknownBrand_notFound() {
        assertThrows(BrandNotFoundException.class, () -> service.delete(99L));
    }
}
