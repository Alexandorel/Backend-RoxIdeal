package com.roxideal.backend.order;

import com.roxideal.backend.category.Category;
import com.roxideal.backend.category.CategoryRepository;
import com.roxideal.backend.product.Product;
import com.roxideal.backend.product.ProductRepository;
import com.roxideal.backend.product.Unit;
import com.roxideal.backend.user.Role;
import com.roxideal.backend.user.User;
import com.roxideal.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Whole app on the real Postgres; @Transactional rolls everything back after each test
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminOrderControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    CategoryRepository categoryRepository;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    UserRepository userRepository;

    @Autowired
    OrderRepository orderRepository;

    // reads the table itself: increaseStock bypasses Hibernate's cached entities
    @Autowired
    JdbcTemplate jdbc;

    Product product;
    Order order;

    @BeforeEach
    void placeOrder() {
        Category category = categoryRepository.save(new Category("Test comenzi", "test-comenzi", "Test"));
        // stock 10, then 3 ordered: placing the order left 7
        product = productRepository.saveAndFlush(new Product("Produs test comenzi", null, new BigDecimal("20.00"), 7,
                null, Unit.BUC, category, "TEST-COMENZI-1", null, null, null, null, null, null, null, null));
        User customer = userRepository.save(new User("Test", "Comenzi", "comenzi@test.local", "0700000002",
                "hash", Role.CUSTOMER));
        order = new Order(customer, new DeliveryDetails("Test Comenzi", "0722123456", "Cluj", "Cluj-Napoca",
                "Str. Test 1", null, null), PaymentMethod.CASH_ON_DELIVERY);
        order.addItem(product, 3);
        orderRepository.saveAndFlush(order);
    }

    static RequestPostProcessor admin() {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    ResultActions changeStatus(String status) throws Exception {
        return mockMvc.perform(patch("/api/admin/orders/{id}/status", order.getId())
                .with(admin())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"%s\"}".formatted(status)));
    }

    int stock() {
        return jdbc.queryForObject("select stock from products where id = ?", Integer.class, product.getId());
    }

    @Test
    void cancel_returnsStockOnce() throws Exception {
        changeStatus("CANCELLED")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.customerEmail").value("comenzi@test.local"));
        assertEquals(10, stock());

        // a second cancel (double click, second tab) must not add the stock again
        changeStatus("CANCELLED").andExpect(status().isConflict());
        assertEquals(10, stock());
    }

    @Test
    void confirm_keepsStock() throws Exception {
        changeStatus("CONFIRMED").andExpect(status().isOk());

        assertEquals(7, stock());
    }

    @Test
    void unknownStatus_isBadRequest() throws Exception {
        changeStatus("abc").andExpect(status().isBadRequest());

        assertEquals(7, stock());
    }

    @Test
    void list_returnsOnePageWithTotals() throws Exception {
        long total = jdbc.queryForObject("select count(*) from orders", Long.class);

        mockMvc.perform(get("/api/admin/orders").param("size", "1").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(order.getId()))   // newest first
                .andExpect(jsonPath("$.content[0].items.length()").value(1))   // items loaded
                .andExpect(jsonPath("$.page.totalElements").value(total))
                .andExpect(jsonPath("$.page.totalPages").value(total));
    }

    @Test
    void list_outOfLimits_isBadRequest() throws Exception {
        mockMvc.perform(get("/api/admin/orders").param("size", "101").with(admin()))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/admin/orders").param("page", "-1").with(admin()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void counts_includeEveryStatus() throws Exception {
        long placed = jdbc.queryForObject("select count(*) from orders where status = 'PLACED'", Long.class);

        mockMvc.perform(get("/api/admin/orders/counts").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.PLACED").value(placed))
                .andExpect(jsonPath("$.CANCELLED").exists());   // present even with no cancelled orders
    }
}
