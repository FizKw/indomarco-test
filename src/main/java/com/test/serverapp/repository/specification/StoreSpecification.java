package com.test.serverapp.repository.specification;

import com.test.serverapp.dto.filter.StoreFilter;
import com.test.serverapp.model.Store;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class StoreSpecification {

    private StoreSpecification() {
    }

    public static Specification<Store> from(StoreFilter filter) {
        if (filter == null) {
            return Specification.unrestricted();
        }

        return Specification.allOf(
                keyword(filter.keyword())
        );
    }

    private static Specification<Store> keyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return Specification.unrestricted();
        }

        String pattern = SpecificationSupport.containsPattern(keyword);

        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("code")), pattern, '\\'),
                cb.like(cb.lower(root.get("name")), pattern, '\\'));
    }
}
