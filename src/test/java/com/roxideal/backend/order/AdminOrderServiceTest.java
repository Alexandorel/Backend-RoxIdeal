package com.roxideal.backend.order;

import com.roxideal.backend.product.Product;
import com.roxideal.backend.product.ProductRepository;
import com.roxideal.backend.user.Role;
import com.roxideal.backend.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static com.roxideal.backend.order.OrderServiceTest.product;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminOrderServiceTest {

    static final Long ORDER_ID = 5L;

    @Mock
    OrderRepository repository;

    @Mock
    ProductRepository productRepository;

    @InjectMocks
    AdminOrderService service;

    Order order;

    @BeforeEach
    void setUp() {
        User user = new User("Ana", "Pop", "ana@mail.com", "0700000000", "hash", Role.CUSTOMER);
        order = new Order(user, new DeliveryDetails("Ana Pop", "0722123456", "Cluj", "Cluj-Napoca",
                "Str. Lalelelor 5", null, null), PaymentMethod.CASH_ON_DELIVERY);
        Product panel = product(1L, "Riflaj stejar", new BigDecimal("45.00"), 10);
        Product glue = product(2L, "Adeziv montaj", new BigDecimal("30.00"), 5);
        order.addItem(panel, 2);
        order.addItem(glue, 1);
        ReflectionTestUtils.setField(order, "id", ORDER_ID);
    }

    void orderIsLocked() {
        when(repository.findForUpdate(ORDER_ID)).thenReturn(Optional.of(order));
    }

    @Test
    void cancel_returnsStockForEachProduct() {
        orderIsLocked();

        AdminOrderDto result = service.changeStatus(ORDER_ID, OrderStatus.CANCELLED);

        assertEquals(OrderStatus.CANCELLED, result.status());
        verify(productRepository).increaseStock(1L, 2);
        verify(productRepository).increaseStock(2L, 1);
    }

    @Test
    void cancel_skipsDeletedProducts() {
        // ON DELETE SET NULL: the order keeps the item, without the product
        ReflectionTestUtils.setField(order.getItems().get(0), "product", null);
        orderIsLocked();

        service.changeStatus(ORDER_ID, OrderStatus.CANCELLED);

        verify(productRepository).increaseStock(2L, 1);
        verify(productRepository, never()).increaseStock(eq(1L), anyInt());
    }

    @Test
    void confirm_doesNotTouchStock() {
        orderIsLocked();

        AdminOrderDto result = service.changeStatus(ORDER_ID, OrderStatus.CONFIRMED);

        assertEquals(OrderStatus.CONFIRMED, result.status());
        verify(productRepository, never()).increaseStock(anyLong(), anyInt());
    }

    @Test
    void forbiddenChange_throws_andKeepsStock() {
        orderIsLocked();

        assertThrows(InvalidStatusChangeException.class,
                () -> service.changeStatus(ORDER_ID, OrderStatus.DELIVERED));

        assertEquals(OrderStatus.PLACED, order.getStatus());
        verify(productRepository, never()).increaseStock(anyLong(), anyInt());
    }

    @Test
    void missingOrder_isNotFound() {
        when(repository.findForUpdate(99L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> service.changeStatus(99L, OrderStatus.CONFIRMED));
    }
}
