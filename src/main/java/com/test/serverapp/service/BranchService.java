package com.test.serverapp.service;

import com.test.serverapp.dto.PageResponse;
import com.test.serverapp.dto.filter.BranchFilter;
import com.test.serverapp.dto.request.BranchRequest;
import com.test.serverapp.dto.response.BranchResponse;
import com.test.serverapp.error.DataConflictException;
import com.test.serverapp.error.DataNotFoundException;
import com.test.serverapp.mapper.BranchMapper;
import com.test.serverapp.model.Branch;
import com.test.serverapp.model.Province;
import com.test.serverapp.repository.BranchRepository;
import com.test.serverapp.repository.ProvinceRepository;
import com.test.serverapp.repository.specification.BranchSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository branchRepository;
    private final ProvinceRepository provinceRepository;
    private final BranchMapper branchMapper;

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
    public BranchResponse create(BranchRequest request) {
        if (branchRepository.existsByCodeIgnoreCase(request.code())) {
            throw new DataConflictException("Branch code already exists: " + request.code());
        }

        Branch branch = branchMapper.toEntity(request);
        branch.setProvince(findProvince(request.provinceId()));
        return branchMapper.toResponse(branchRepository.save(branch));
    }

    @Transactional
    public BranchResponse update(Long id, BranchRequest request) {
        Branch branch = find(id);
        if (branchRepository.existsByCodeIgnoreCaseAndIdNot(request.code(), id)) {
            throw new DataConflictException("Branch code already exists: " + request.code());
        }

        branchMapper.updateEntity(request, branch);
        branch.setProvince(findProvince(request.provinceId()));
        return branchMapper.toResponse(branchRepository.save(branch));
    }

    @Transactional
    public void delete(Long id) {
        branchRepository.delete(find(id));
    }

    private Branch find(Long id) {
        return branchRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Branch not found: " + id));
    }

    private Province findProvince(Long id) {
        return provinceRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Province not found: " + id));
    }
}
