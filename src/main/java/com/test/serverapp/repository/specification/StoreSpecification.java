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
            return active(null);
        }

        Specification<Store> active = active(filter.active());
        Specification<Store> keyword = keyword(filter.keyword());
        if (Boolean.TRUE.equals(filter.whitelisted())) {
            return Specification.allOf(active, keyword, whitelisted(userId));
        }

        if (!StringUtils.hasText(filter.province())) {
            return Specification.allOf(active, keyword);
        }

        Specification<Store> province = province(filter.province());
        return Specification.allOf(
                active,
                keyword,
                (root, query, cb) -> cb.or(
                    province.toPredicate(root, query, cb),
                    whitelisted(userId).toPredicate(root, query, cb)
                )
        );
    }

    private static Specification<Store> active(Boolean active) {
        if (Boolean.FALSE.equals(active)) {
            return (root, query, cb) -> cb.isFalse(root.get("active"));
        }
        return (root, query, cb) -> cb.isTrue(root.get("active"));
    }

    private static Specification<Store> whitelisted(Long userId) {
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

    private static Specification<Store> province(String province) {
        String pattern = SpecificationSupport.containsPattern(province);

        return (root, query, cb) -> cb.like(
                cb.lower(root.get("branch").get("province").get("name")), pattern, '\\');
    }
}
