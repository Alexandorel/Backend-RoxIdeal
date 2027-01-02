package com.roxideal.backend.product;

import com.roxideal.backend.brand.Brand;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    @EntityGraph(attributePaths = {"category", "finish", "brand", "specs"})
    @Query("""
            select p from Product p
            where (:categoryId is null or p.category.id = :categoryId)
              and (:q is null or lower(p.name) like lower(concat('%', cast(:q as String), '%')))
              and (:inStock = false or p.stock > 0)
            order by p.name
            """)
    List<Product> search(@Param("categoryId") Long categoryId,
                         @Param("q") String q,
                         @Param("inStock") boolean inStock);

    @EntityGraph(attributePaths = {"category", "finish", "brand", "specs"})
    Optional<Product> findById(Long id);

    // catalog page: category, finish and brand in the same query, specs in one extra query (@BatchSize)
    @EntityGraph(attributePaths = {"category", "finish", "brand"})
    Page<Product> findAll(Specification<Product> spec, Pageable pageable);

    // products per category, for the filter panel
    @Query("select new com.roxideal.backend.product.CategoryCount(c.slug, count(p)) from Product p join p.category c group by c.slug")
    List<CategoryCount> countByCategory();

    // brands that have at least one product
    @Query("select distinct b from Product p join p.brand b order by b.name")
    List<Brand> findBrandsInUse();

    boolean existsByCategoryId(Long categoryId);

    boolean existsByBrandId(Long brandId);

    boolean existsBySku(String sku);

    // atomic: concurrent orders can't drop stock below 0
    @Modifying
    @Query("update Product p set p.stock = p.stock - :quantity where p.id = :id and p.stock >= :quantity")
    int decreaseStock(@Param("id") Long id, @Param("quantity") int quantity);

    @Modifying
    @Query("update Product p set p.stock = p.stock + :quantity where p.id = :id")
    int increaseStock(@Param("id") Long id, @Param("quantity") int quantity);
}
