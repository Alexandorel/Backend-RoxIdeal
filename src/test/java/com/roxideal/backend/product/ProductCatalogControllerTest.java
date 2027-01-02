package com.roxideal.backend.product;

import com.roxideal.backend.brand.Brand;
import com.roxideal.backend.brand.BrandRepository;
import com.roxideal.backend.category.Category;
import com.roxideal.backend.category.CategoryRepository;
import com.roxideal.backend.finish.Finish;
import com.roxideal.backend.finish.FinishRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProductCatalogControllerTest {

    static final String CAT = "test-catalog";

    @Autowired
    MockMvc mockMvc;

    @Autowired
    CategoryRepository categoryRepository;

    @Autowired
    BrandRepository brandRepository;

    @Autowired
    FinishRepository finishRepository;

    @Autowired
    ProductRepository productRepository;

    Product riflaj;
    Product adeziv;

    @BeforeEach
    void catalog() {
        Category category = categoryRepository.save(new Category("Test catalog", CAT, "Test"));
        Brand brand = brandRepository.save(new Brand("Brand Test", "brand-test"));
        Finish wood = finishRepository.save(new Finish("lemn-test", "Lemn test", "sw-oak"));
        Finish marble = finishRepository.save(new Finish("marmura-test", "Marmură test", "sw-marmo"));

        riflaj = save("Riflaj Stejar Test", "50.00", 5, category, "TEST-CAT-1", brand, "perete living", wood, null);
        save("Marmură Albă Test", "30.00", 0, category, "TEST-CAT-2", null, null, marble, null);
        adeziv = save("Adeziv Test", null, 3, category, "TEST-CAT-3", brand, null, null, null);
        save("Profil Test", "10.00", 2, category, "TEST-CAT-4", null, null, wood,
                List.of(new ProductSpec("Lungime", "2,7 m")));
    }

    Product save(String name, String price, int stock, Category category, String sku, Brand brand,
                 String spec, Finish finish, List<ProductSpec> specs) {
        return productRepository.saveAndFlush(new Product(name, null, price == null ? null : new BigDecimal(price),
                stock, null, Unit.BUC, category, sku, brand, spec, finish, null, null, null, null, specs));
    }

    ResultActions catalog(String query) throws Exception {
        return mockMvc.perform(get("/api/products/catalog?category=" + CAT + "&" + query));
    }

    @Test
    void pages_splitTheResults() throws Exception {
        catalog("sort=PRICE_ASC&size=2")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].name").value(contains("Profil Test", "Marmură Albă Test")))
                .andExpect(jsonPath("$.page.totalElements").value(4))
                .andExpect(jsonPath("$.page.totalPages").value(2));

        catalog("sort=PRICE_ASC&size=2&page=1")
                .andExpect(jsonPath("$.content[*].name").value(contains("Riflaj Stejar Test", "Adeziv Test")));
    }

    @Test
    void priceDesc_keepsUnpricedLast() throws Exception {
        catalog("sort=PRICE_DESC")
                .andExpect(jsonPath("$.content[*].name")
                        .value(contains("Riflaj Stejar Test", "Marmură Albă Test", "Profil Test", "Adeziv Test")));
    }

    @Test
    void filters_combine() throws Exception {
        catalog("finish=lemn-test")
                .andExpect(jsonPath("$.content[*].name").value(containsInAnyOrder("Riflaj Stejar Test", "Profil Test")));
        catalog("brand=brand-test")
                .andExpect(jsonPath("$.content[*].name").value(containsInAnyOrder("Riflaj Stejar Test", "Adeziv Test")));
        catalog("inStock=true")
                .andExpect(jsonPath("$.page.totalElements").value(3));
        // several values of one filter: any of them
        catalog("finish=lemn-test,marmura-test")
                .andExpect(jsonPath("$.page.totalElements").value(3));
        // different filters: all of them
        catalog("finish=lemn-test,marmura-test&inStock=true")
                .andExpect(jsonPath("$.content[*].name").value(containsInAnyOrder("Riflaj Stejar Test", "Profil Test")));
    }

    @Test
    void search_ignoresCaseAndDiacritics() throws Exception {
        catalog("q=marmura")
                .andExpect(jsonPath("$.content[*].name").value(contains("Marmură Albă Test")));
        catalog("q=LIVING")
                .andExpect(jsonPath("$.content[*].name").value(contains("Riflaj Stejar Test")));
        catalog("q=brand test")
                .andExpect(jsonPath("$.content[*].name").value(containsInAnyOrder("Riflaj Stejar Test", "Adeziv Test")));
        // % is a letter here, not "anything"
        catalog("q=%25")
                .andExpect(jsonPath("$.page.totalElements").value(0));
    }

    @Test
    void favourites_byIds() throws Exception {
        catalog("ids=" + riflaj.getId() + "," + adeziv.getId())
                .andExpect(jsonPath("$.content[*].name").value(containsInAnyOrder("Riflaj Stejar Test", "Adeziv Test")));
    }

    @Test
    void specs_areLoaded() throws Exception {
        catalog("q=profil")
                .andExpect(jsonPath("$.content[0].specs[0].label").value("Lungime"))
                .andExpect(jsonPath("$.content[0].specs[0].value").value("2,7 m"));
    }

    @Test
    void outOfLimits_isBadRequest() throws Exception {
        catalog("size=61").andExpect(status().isBadRequest());
        catalog("page=-1").andExpect(status().isBadRequest());
        catalog("sort=XYZ").andExpect(status().isBadRequest());
        catalog("q=" + "a".repeat(101)).andExpect(status().isBadRequest());
        catalog("ids=abc").andExpect(status().isBadRequest());
    }

    @Test
    void facets_countCategoriesAndBrands() throws Exception {
        mockMvc.perform(get("/api/products/facets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categories['" + CAT + "']").value(4))
                .andExpect(jsonPath("$.brands[*].slug").value(hasItem("brand-test")));
    }
}
