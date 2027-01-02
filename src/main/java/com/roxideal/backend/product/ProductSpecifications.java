package com.roxideal.backend.product;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// the catalog's WHERE, built only from the filters that were chosen
final class ProductSpecifications {

    private ProductSpecifications() {
    }

    static Specification<Product> matching(ProductFilter f) {
        List<Specification<Product>> parts = new ArrayList<>();
        if (f.category() != null) {
            parts.add((p, q, cb) -> cb.equal(p.get("category").get("slug"), f.category()));
        }
        if (!f.finish().isEmpty()) {
            parts.add((p, q, cb) -> p.get("finish").get("slug").in(f.finish()));
        }
        if (!f.brand().isEmpty()) {
            parts.add((p, q, cb) -> p.get("brand").get("slug").in(f.brand()));
        }
        if (f.inStock()) {
            parts.add((p, q, cb) -> cb.gt(p.get("stock"), 0));
        }
        if (f.ids() != null) {
            // an empty favourites list matches nothing
            parts.add((p, q, cb) -> f.ids().isEmpty() ? cb.disjunction() : p.get("id").in(f.ids()));
        }
        if (f.q() != null) {
            parts.add(search(f.q()));
        }
        return Specification.allOf(parts);
    }

    // name, brand and spec
    // case and Romanian diacritics ignored ("marmura" finds "Marmură")
    private static Specification<Product> search(String text) {
        String pattern = "%" + escapeLike(plain(text)) + "%";
        return (p, q, cb) -> {
            Expression<String> brand = cb.coalesce(p.join("brand", JoinType.LEFT).get("name"), "");
            Expression<String> all = cb.concat(cb.concat(cb.concat(p.get("name"), " "), brand),
                    cb.concat(" ", cb.coalesce(p.get("spec"), "")));
            Expression<String> plainAll = cb.function("translate", String.class, cb.lower(all),
                    cb.literal("ăâîșşțţ"), cb.literal("aaisstt"));
            return cb.like(plainAll, pattern, '\\');
        };
    }

    private static String plain(String text) {
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    // % and _ typed by the user are letters, not wildcards
    private static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
