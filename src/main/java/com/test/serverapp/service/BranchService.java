package com.test.serverapp.service;

import com.test.serverapp.dto.PageResponse;
import com.test.serverapp.dto.filter.BranchFilter;
import com.test.serverapp.dto.request.BranchRequest;
import com.test.serverapp.dto.response.BranchResponse;
import com.test.serverapp.error.DataConflictException;
import com.test.serverapp.error.DataLockException;
import com.test.serverapp.error.DataNotFoundException;
import com.test.serverapp.mapper.BranchMapper;
import com.test.serverapp.model.Branch;
import com.test.serverapp.model.Province;
import com.test.serverapp.repository.BranchRepository;
import com.test.serverapp.repository.ProvinceRepository;
import com.test.serverapp.repository.UserRepository;
import com.test.serverapp.repository.specification.BranchSpecification;
import com.test.serverapp.security.UserPrincipal;
import jakarta.persistence.PessimisticLockException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository branchRepository;
    private final ProvinceRepository provinceRepository;
    private final UserRepository userRepository;
    private final BranchMapper branchMapper;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public PageResponse<BranchResponse> getAll(BranchFilter filter, Pageable pageable) {
        return PageResponse.of(branchRepository
                .findAll(BranchSpecification.from(filter), pageable)
                .map(branchMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public BranchResponse getById(Long id) {
        return branchMapper.toResponse(find(id));
    }

    @Transactional
    public BranchResponse create(BranchRequest request, UserPrincipal principal) {
        if (branchRepository.existsByCodeIgnoreCase(request.code())) {
            throw new DataConflictException("Branch code already exists: " + request.code());
        }

        Branch branch = branchMapper.toEntity(request);
        branch.setActive(request.active() == null || request.active());
        branch.setCreatedAt(LocalDateTime.now());
        branch.setCreatedBy(userRepository.getReferenceById(principal.id()));
        branch.setProvince(findProvince(request.provinceId()));

        BranchResponse response = branchMapper.toResponse(branchRepository.save(branch));
        auditService.record(AuditService.BRANCH, response.id(), AuditService.CREATE, response, principal);
        return response;
    }

    @Transactional
    public BranchResponse update(Long id, BranchRequest request, UserPrincipal principal) {
        Branch branch = find(id);
        if (branchRepository.existsByCodeIgnoreCaseAndIdNot(request.code(), id)) {
            throw new DataConflictException("Branch code already exists: " + request.code());
        }

        if (!branch.getVersion().equals(request.version())) {
            throw new DataLockException("Branch version mismatch: " + request.version());
        }

        branchMapper.updateEntity(request, branch);
        if (request.active() != null) {
            branch.setActive(request.active());
        }
        branch.setUpdatedAt(LocalDateTime.now());
        branch.setUpdatedBy(userRepository.getReferenceById(principal.id()));
        branch.setProvince(findProvince(request.provinceId()));

        BranchResponse response = branchMapper.toResponse(branchRepository.saveAndFlush(branch));
        auditService.record(AuditService.BRANCH, response.id(), AuditService.UPDATE, response, principal);
        return response;
    }

    @Transactional
    public void delete(Long id, UserPrincipal principal) {
        try {
            Branch branch = branchRepository.findLockingPessimisticById(id)
                    .filter(Branch::isActive)
                    .orElseThrow(
                    () -> new DataNotFoundException("Branch not found: " + id)
            );

            BranchResponse snapshot = branchMapper.toResponse(branch);
            branch.setUpdatedAt(LocalDateTime.now());
            branch.setUpdatedBy(userRepository.getReferenceById(principal.id()));
            branchRepository.saveAndFlush(branch);
            branchRepository.delete(branch);
            auditService.record(AuditService.BRANCH, id, AuditService.DELETE, snapshot, principal);
        } catch (PessimisticLockException e) {
            throw new DataLockException("Data is currently being processed by another request, please try again");
        }
    }

    private Branch find(Long id) {
        return branchRepository.findById(id)
                .filter(Branch::isActive)
                .orElseThrow(() -> new DataNotFoundException("Branch not found: " + id));
    }

    private Province findProvince(Long id) {
        return provinceRepository.findById(id)
                .filter(Province::isActive)
                .orElseThrow(() -> new DataNotFoundException("Province not found: " + id));
    }
}
