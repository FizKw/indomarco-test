package com.test.serverapp.repository;

import com.test.serverapp.model.Store;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface StoreRepository extends JpaRepository<Store, Long>, JpaSpecificationExecutor<Store> {

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    List<Store> findAllByIdInAndActiveTrue(Collection<Long> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Store> findLockingPessimisticById(Long id);

    @Override
    @EntityGraph(attributePaths = "branch")
    Page<Store> findAll(@Nullable Specification<Store> spec, Pageable pageable);

    @Query("""
            select store.id
            from User u join u.whitelistedStores store
            where u.id = :userId and store.id in :storeIds
            """)
    Set<Long> findWhitelistedStoreIds(@Param("userId") Long userId,
                                      @Param("storeIds") Collection<Long> storeIds);

}
