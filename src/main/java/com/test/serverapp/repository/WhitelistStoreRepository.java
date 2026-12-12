package com.test.serverapp.repository;

import com.test.serverapp.model.WhitelistStore;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WhitelistStoreRepository extends JpaRepository<WhitelistStore, Long> {

    boolean existsByStoreId(Long storeId);

    boolean existsByStoreIdAndIdNot(Long storeId, Long id);

    /** The response shows store code/name, so fetch the store in the same query. */
    @Override
    @EntityGraph(attributePaths = "store")
    Page<WhitelistStore> findAll(Pageable pageable);
}
