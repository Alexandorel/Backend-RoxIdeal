package com.roxideal.backend;

import com.roxideal.backend.order.DeliveryDetails;
import com.roxideal.backend.order.Order;
import com.roxideal.backend.order.OrderRepository;
import com.roxideal.backend.order.PaymentMethod;
import com.roxideal.backend.user.AuthService;
import com.roxideal.backend.user.LoginRequest;
import com.roxideal.backend.user.Role;
import com.roxideal.backend.user.User;
import com.roxideal.backend.user.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Whole app on the real Postgres; @Transactional rolls back the test user after each test
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityConfigTest {

    static final String EMAIL = "securitate@test.local";
    static final String PASSWORD = "parola123";
    static final String MISSING_PRODUCT = "/api/products/999999";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    AuthService authService;

    @Autowired
    OrderRepository orderRepository;

    @BeforeEach
    void createAdmin() {
        userRepository.save(new User("Test", "Securitate", EMAIL, "0700000000",
                passwordEncoder.encode(PASSWORD), Role.ADMIN));
    }

    String token() {
        return authService.login(new LoginRequest(EMAIL, PASSWORD), Duration.ofHours(1)).token();
    }

    Cookie authCookie() {
        return new Cookie("access_token", token());
    }

    // the default test user is ADMIN; this one checks what customers can't do
    String customerToken() {
        String email = "client-securitate@test.local";
        userRepository.save(new User("Test", "Client", email, "0700000001",
                passwordEncoder.encode(PASSWORD), Role.CUSTOMER));
        return authService.login(new LoginRequest(email, PASSWORD), Duration.ofHours(1)).token();
    }

    static String loginJson(String email, String password) {
        return "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password);
    }

    @Test
    void webLogin_setsSecureCookie_andNoTokenInBody() throws Exception {
        mockMvc.perform(post("/api/auth/web/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(loginJson(EMAIL, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(cookie().httpOnly("access_token", true))
                .andExpect(cookie().secure("access_token", true))
                .andExpect(cookie().sameSite("access_token", "Strict"))
                .andExpect(cookie().path("access_token", "/api"))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    @Test
    void webLogin_withoutCsrf_isForbidden() throws Exception {
        mockMvc.perform(post("/api/auth/web/login")
                        .contentType(MediaType.APPLICATION_JSON).content(loginJson(EMAIL, PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void cookieRequest_withoutCsrf_isForbidden() throws Exception {
        mockMvc.perform(delete(MISSING_PRODUCT).cookie(authCookie()))
                .andExpect(status().isForbidden());
    }

    @Test
    void cookieRequest_withCsrf_passesSecurity() throws Exception {
        mockMvc.perform(delete(MISSING_PRODUCT).cookie(authCookie()).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void bearerRequest_withoutCsrf_passesSecurity() throws Exception {
        mockMvc.perform(delete(MISSING_PRODUCT).header(HttpHeaders.AUTHORIZATION, "Bearer " + token()))
                .andExpect(status().isNotFound());
    }

    @Test
    void me_withoutToken_isUnauthorized() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void me_withCookie_returnsUser() throws Exception {
        mockMvc.perform(get("/api/auth/me").cookie(authCookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void invalidCookie_isUnauthorized_andCleared() throws Exception {
        mockMvc.perform(get("/api/auth/me").cookie(new Cookie("access_token", "abc.def.ghi")))
                .andExpect(status().isUnauthorized())
                .andExpect(cookie().maxAge("access_token", 0));
    }

    @Test
    void logout_clearsCookie() throws Exception {
        mockMvc.perform(post("/api/auth/logout").cookie(authCookie()).with(csrf()))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge("access_token", 0));
    }

    @Test
    void cart_withoutToken_isUnauthorized() throws Exception {
        mockMvc.perform(get("/api/cart"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cart_withCookie_returnsEmptyCart() throws Exception {
        mockMvc.perform(get("/api/cart").cookie(authCookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0));
    }

    @Test
    void cartChange_withCookie_withoutCsrf_isForbidden() throws Exception {
        mockMvc.perform(put("/api/cart/items/999999").cookie(authCookie())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"quantity\":1}"))
                .andExpect(status().isForbidden());
    }

    static final String DELIVERY_JSON = """
            {"fullName":"Ion Popescu","phone":"0722123456","county":"Cluj",
             "city":"Cluj-Napoca","address":"Str. Exemplu 1","postalCode":"","notes":""}""";

    @Test
    void orders_withoutToken_isUnauthorized() throws Exception {
        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void placeOrder_withCookie_withoutCsrf_isForbidden() throws Exception {
        mockMvc.perform(post("/api/orders").cookie(authCookie())
                        .contentType(MediaType.APPLICATION_JSON).content(DELIVERY_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void placeOrder_invalidDelivery_isBadRequest() throws Exception {
        String body = DELIVERY_JSON.replace("0722123456", "123").replace("Str. Exemplu 1", "");
        mockMvc.perform(post("/api/orders").cookie(authCookie()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.phone").exists())
                .andExpect(jsonPath("$.errors.address").exists());
    }

    @Test
    void placeOrder_emptyCart_isConflict() throws Exception {
        mockMvc.perform(post("/api/orders").cookie(authCookie()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(DELIVERY_JSON))
                .andExpect(status().isConflict());
    }

    @Test
    void orders_withCookie_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/orders").cookie(authCookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void otherUsersOrder_isNotFound() throws Exception {
        User other = userRepository.save(new User("Alt", "Client", "alt@test.local", "0700000001",
                passwordEncoder.encode(PASSWORD), Role.CUSTOMER));
        Order order = orderRepository.save(new Order(other, new DeliveryDetails(
                "Alt Client", "0700000001", "Iasi", "Iasi", "Str. Alta 2", null, null),
                PaymentMethod.CASH_ON_DELIVERY));

        mockMvc.perform(get("/api/orders/" + order.getId()).cookie(authCookie()))
                .andExpect(status().isNotFound());
    }

    @Test
    void account_withoutToken_isUnauthorized() throws Exception {
        mockMvc.perform(put("/api/account/phone").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"phone\":\"0722123456\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void accountChange_withCookie_withoutCsrf_isForbidden() throws Exception {
        mockMvc.perform(put("/api/account/phone").cookie(authCookie())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"phone\":\"0722123456\"}"))
                .andExpect(status().isForbidden());
    }

    // 400, not 401: a wrong password must not log the web user out
    @Test
    void changePassword_wrongCurrent_isBadRequest() throws Exception {
        mockMvc.perform(put("/api/account/password").cookie(authCookie()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"gresit123\",\"newPassword\":\"parolaNoua1\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.currentPassword").exists());
    }

    @Test
    void changeEmail_clearsCookie() throws Exception {
        mockMvc.perform(put("/api/account/email").cookie(authCookie()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"%s\",\"email\":\"nou-securitate@test.local\"}".formatted(PASSWORD)))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge("access_token", 0));
    }

    static final String BRAND_JSON = "{\"name\":\"Brand test\",\"slug\":\"brand-test\"}";

    @Test
    void brands_withoutToken_isPublic() throws Exception {
        mockMvc.perform(get("/api/brands"))
                .andExpect(status().isOk());
    }

    @Test
    void createBrand_withoutToken_isUnauthorized() throws Exception {
        mockMvc.perform(post("/api/brands").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(BRAND_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createBrand_asCustomer_isForbidden() throws Exception {
        mockMvc.perform(post("/api/brands").header(HttpHeaders.AUTHORIZATION, "Bearer " + customerToken())
                        .contentType(MediaType.APPLICATION_JSON).content(BRAND_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void createBrand_asAdmin_isCreated() throws Exception {
        mockMvc.perform(post("/api/brands").header(HttpHeaders.AUTHORIZATION, "Bearer " + token())
                        .contentType(MediaType.APPLICATION_JSON).content(BRAND_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.slug").value("brand-test"));
    }

    @Test
    void sixthLoginAttempt_isTooManyRequests() throws Exception {
        String body = loginJson("blocat@test.local", "gresit123");
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists(HttpHeaders.RETRY_AFTER));
    }

    @Test
    void productImage_asCustomer_isForbidden() throws Exception {
        mockMvc.perform(multipart(HttpMethod.PUT, MISSING_PRODUCT + "/image").file("file", new byte[]{1})
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + customerToken()))
                .andExpect(status().isForbidden());
    }

    @Test
    void productImage_asAdmin_missingProduct_isNotFound() throws Exception {
        mockMvc.perform(multipart(HttpMethod.PUT, MISSING_PRODUCT + "/image").file("file", new byte[]{1})
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token()))
                .andExpect(status().isNotFound());
    }

    @Test
    void uploads_withoutToken_isPublic() throws Exception {
        mockMvc.perform(get("/uploads/missing.jpg"))
                .andExpect(status().isNotFound());
    }

    @Test
    void adminOrders_withoutToken_isUnauthorized() throws Exception {
        mockMvc.perform(get("/api/admin/orders"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminOrders_asCustomer_isForbidden() throws Exception {
        mockMvc.perform(get("/api/admin/orders").header(HttpHeaders.AUTHORIZATION, "Bearer " + customerToken()))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminOrders_asAdmin_isOk() throws Exception {
        mockMvc.perform(get("/api/admin/orders").header(HttpHeaders.AUTHORIZATION, "Bearer " + token()))
                .andExpect(status().isOk());
    }
}
