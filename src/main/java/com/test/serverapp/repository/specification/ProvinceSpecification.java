package com.test.serverapp.repository.specification;

import com.test.serverapp.dto.filter.ProvinceFilter;
import com.test.serverapp.model.Province;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class ProvinceSpecification {

    private ProvinceSpecification() {
    }

    public static Specification<Province> from(ProvinceFilter filter) {
        if (filter == null) {
            return Specification.unrestricted();
        }

        return Specification.allOf(
                keyword(filter.keyword())
        );
    }

    private static Specification<Province> keyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return Specification.unrestricted();
        }

        String pattern = SpecificationSupport.containsPattern(keyword);

        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("code")), pattern, '\\'),
                cb.like(cb.lower(root.get("name")), pattern, '\\'));
    }
}
