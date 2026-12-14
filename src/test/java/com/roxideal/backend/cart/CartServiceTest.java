package com.roxideal.backend.cart;

import com.roxideal.backend.product.Product;
import com.roxideal.backend.product.ProductNotFoundException;
import com.roxideal.backend.product.ProductRepository;
import com.roxideal.backend.product.Unit;
import com.roxideal.backend.user.Role;
import com.roxideal.backend.user.User;
import com.roxideal.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    static final String EMAIL = "ana@mail.com";
    static final Long PRODUCT_ID = 21L;

    @Mock
    CartItemRepository repository;

    @Mock
    UserRepository userRepository;

    @Mock
    ProductRepository productRepository;

    @InjectMocks
    CartService service;

    User user = new User("Ana", "Pop", EMAIL, "0700000000", "hash", Role.CUSTOMER);

    static Product product(BigDecimal price, int stock) {
        return new Product("Panou", null, price, stock, null, Unit.BUC, null, "TEST-1",
                null, null, null, null, null, null, null, null);
    }

    @BeforeEach
    void setUp() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
    }

    @Test
    void setQuantity_newProduct_savesItem() {
        Product product = product(new BigDecimal("89.00"), 50);
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(repository.findByUserIdAndProductId(any(), eq(PRODUCT_ID))).thenReturn(Optional.empty());

        service.setQuantity(EMAIL, PRODUCT_ID, 3);

        verify(repository).save(argThat(item -> item.getProduct() == product && item.getQuantity() == 3));
    }

    @Test
    void setQuantity_productAlreadyInCart_changesQuantityWithoutNewRow() {
        Product product = product(new BigDecimal("89.00"), 50);
        CartItem existing = new CartItem(user, product, 3);
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(repository.findByUserIdAndProductId(any(), eq(PRODUCT_ID))).thenReturn(Optional.of(existing));

        service.setQuantity(EMAIL, PRODUCT_ID, 5);

        assertEquals(5, existing.getQuantity());
        verify(repository, never()).save(any());
    }

    @Test
    void setQuantity_exactlyTheStock_isAllowed() {
        Product product = product(new BigDecimal("89.00"), 10);
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(repository.findByUserIdAndProductId(any(), eq(PRODUCT_ID))).thenReturn(Optional.empty());

        service.setQuantity(EMAIL, PRODUCT_ID, 10);

        verify(repository).save(any());
    }

    @Test
    void setQuantity_moreThanStock_throwsAndSavesNothing() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product(new BigDecimal("89.00"), 10)));

        ProductUnavailableException ex = assertThrows(ProductUnavailableException.class,
                () -> service.setQuantity(EMAIL, PRODUCT_ID, 11));

        assertEquals("Stoc insuficient: sunt disponibile doar 10 bucăți", ex.getMessage());
        verify(repository, never()).save(any());
    }

    @Test
    void setQuantity_productWithoutPrice_throws() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product(null, 50)));

        assertThrows(ProductUnavailableException.class, () -> service.setQuantity(EMAIL, PRODUCT_ID, 1));
        verify(repository, never()).save(any());
    }

    @Test
    void setQuantity_missingProduct_throwsNotFound() {
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> service.setQuantity(EMAIL, PRODUCT_ID, 1));
    }

    @Test
    void get_sumsSubtotalsIntoTotal() {
        when(repository.findByUserIdOrderById(any())).thenReturn(List.of(
                new CartItem(user, product(new BigDecimal("89.00"), 50), 3),
                new CartItem(user, product(new BigDecimal("120.00"), 50), 2)));

        CartDto cart = service.get(EMAIL);

        assertEquals(2, cart.count());
        assertEquals(new BigDecimal("267.00"), cart.items().get(0).subtotal());
        assertEquals(new BigDecimal("507.00"), cart.total());
    }
}
