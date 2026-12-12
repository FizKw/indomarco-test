package com.test.serverapp.repository;

import com.test.serverapp.model.Branch;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.lang.Nullable;

import java.util.Optional;

public interface BranchRepository extends JpaRepository<Branch, Long>, JpaSpecificationExecutor<Branch> {

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Branch> findLockingPessimisticById(Long id);

    /**
     * The response carries the province name, so the join is fetched up front
     * instead of firing one extra query per row.
     */
    @Override
    @EntityGraph(attributePaths = "province")
    Page<Branch> findAll(@Nullable Specification<Branch> spec, Pageable pageable);
}
