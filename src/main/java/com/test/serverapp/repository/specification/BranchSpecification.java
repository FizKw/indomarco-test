package com.test.serverapp.repository.specification;

import com.test.serverapp.dto.filter.BranchFilter;
import com.test.serverapp.model.Branch;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class BranchSpecification {

    private BranchSpecification() {
    }

    public static Specification<Branch> from(BranchFilter filter) {
        if (filter == null) {
            return active(null);
        }

        return Specification.allOf(
                active(filter.active()),
                keyword(filter.keyword()),
                province(filter.provinceId())
        );
    }

    private static Specification<Branch> active(Boolean active) {
        if (Boolean.FALSE.equals(active)) {
            return (root, query, cb) -> cb.isFalse(root.get("active"));
        }
        return (root, query, cb) -> cb.isTrue(root.get("active"));
    }

    private static Specification<Branch> keyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return Specification.unrestricted();
        }

        String pattern = SpecificationSupport.containsPattern(keyword);

        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("code")), pattern, '\\'),
                cb.like(cb.lower(root.get("name")), pattern, '\\'));
    }

    private static Specification<Branch> province(Long provinceId) {
        if (provinceId == null) {
            return Specification.unrestricted();
        }

        return (root, query, cb) -> cb.equal(root.get("province").get("id"), provinceId);
    }
}
