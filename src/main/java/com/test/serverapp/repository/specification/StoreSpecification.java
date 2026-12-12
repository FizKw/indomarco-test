package com.test.serverapp.repository.specification;

import com.test.serverapp.dto.filter.StoreFilter;
import com.test.serverapp.model.Store;
import com.test.serverapp.model.User;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class StoreSpecification {

    private StoreSpecification() {
    }

    public static Specification<Store> from(StoreFilter filter, Long userId) {
        if (filter == null) {
            return Specification.unrestricted();
        }

        return Specification.allOf(
                keyword(filter.keyword()),
                whitelisted(filter.whitelisted(), userId)
        );
    }

    private static Specification<Store> whitelisted(Boolean whitelisted, Long userId) {
        if (!Boolean.TRUE.equals(whitelisted)) {
            return Specification.unrestricted();
        }

        return (root, query, cb) -> {
            Subquery<Long> storeIds = query.subquery(Long.class);
            Root<User> user = storeIds.from(User.class);
            Join<User, Store> stores = user.join("whitelistedStores");
            storeIds.select(stores.get("id")).where(cb.equal(user.get("id"), userId));
            return root.get("id").in(storeIds);
        };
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
