package com.roxideal.backend.order;

import com.roxideal.backend.cart.CartItem;
import com.roxideal.backend.cart.CartItemRepository;
import com.roxideal.backend.cart.ProductUnavailableException;
import com.roxideal.backend.product.Product;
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
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    static final String EMAIL = "ana@mail.com";
    static final Long USER_ID = 7L;

    @Mock
    OrderRepository repository;

    @Mock
    CartItemRepository cartItemRepository;

    @Mock
    ProductRepository productRepository;

    @Mock
    UserRepository userRepository;

    @InjectMocks
    OrderService service;

    User user = new User("Ana", "Pop", EMAIL, "0700000000", "hash", Role.CUSTOMER);
    DeliveryDetails delivery = new DeliveryDetails("Ana Pop", "0722123456", "Cluj", "Cluj-Napoca",
            "Str. Lalelelor 5", null, null);

    Product panel = product(1L, "Riflaj stejar", new BigDecimal("45.00"), 10);
    Product glue = product(2L, "Adeziv montaj", new BigDecimal("30.00"), 1);

    static Product product(Long id, String name, BigDecimal price, int stock) {
        Product product = new Product(name, null, price, stock, null, Unit.BUC, null, "SKU-" + id,
                null, null, null, null, null, null, null, null);
        ReflectionTestUtils.setField(product, "id", id);
        return product;
    }

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(user, "id", USER_ID);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
    }

    void cartContains(CartItem... items) {
        when(cartItemRepository.findByUserIdOrderById(USER_ID)).thenReturn(List.of(items));
    }

    @Test
    void placeFromCart_createsOrderAndClearsCart() {
        cartContains(new CartItem(user, panel, 3), new CartItem(user, glue, 2));
        when(productRepository.decreaseStock(1L, 3)).thenReturn(1);
        when(productRepository.decreaseStock(2L, 2)).thenReturn(1);

        OrderDto order = service.placeFromCart(EMAIL, delivery, PaymentMethod.CASH_ON_DELIVERY);

        assertEquals(OrderStatus.PLACED, order.status());
        assertEquals(PaymentMethod.CASH_ON_DELIVERY, order.paymentMethod());
        assertEquals(new BigDecimal("195.00"), order.total());
        assertEquals(2, order.items().size());
        assertEquals("Riflaj stejar", order.items().get(0).productName());
        assertEquals(new BigDecimal("45.00"), order.items().get(0).price());
        assertEquals("Cluj-Napoca", order.delivery().city());
        verify(repository).save(any(Order.class));
        verify(cartItemRepository).deleteByUserId(USER_ID);
    }

    @Test
    void placeFromCart_insufficientStock_throwsAndSavesNothing() {
        cartContains(new CartItem(user, panel, 3), new CartItem(user, glue, 2));
        when(productRepository.decreaseStock(1L, 3)).thenReturn(1);
        when(productRepository.decreaseStock(2L, 2)).thenReturn(0);

        ProductUnavailableException ex = assertThrows(ProductUnavailableException.class,
                () -> service.placeFromCart(EMAIL, delivery, PaymentMethod.CASH_ON_DELIVERY));

        assertTrue(ex.getMessage().contains("Adeziv montaj"));
        verify(repository, never()).save(any());
        verify(cartItemRepository, never()).deleteByUserId(anyLong());
    }

    @Test
    void placeFromCart_emptyCart_throws() {
        cartContains();

        assertThrows(EmptyCartException.class,
                () -> service.placeFromCart(EMAIL, delivery, PaymentMethod.CASH_ON_DELIVERY));

        verify(productRepository, never()).decreaseStock(anyLong(), anyInt());
        verify(repository, never()).save(any());
    }

    @Test
    void placeFromCart_productWithoutPrice_throws() {
        cartContains(new CartItem(user, product(3L, "Fără preț", null, 5), 1));

        assertThrows(ProductUnavailableException.class,
                () -> service.placeFromCart(EMAIL, delivery, PaymentMethod.CASH_ON_DELIVERY));

        verify(productRepository, never()).decreaseStock(anyLong(), anyInt());
        verify(repository, never()).save(any());
    }
}
