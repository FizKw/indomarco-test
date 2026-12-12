package com.test.serverapp.service;

import com.test.serverapp.dto.PageResponse;
import com.test.serverapp.dto.filter.ProvinceFilter;
import com.test.serverapp.dto.request.ProvinceRequest;
import com.test.serverapp.dto.response.ProvinceResponse;
import com.test.serverapp.error.DataConflictException;
import com.test.serverapp.error.DataNotFoundException;
import com.test.serverapp.mapper.ProvinceMapper;
import com.test.serverapp.model.Province;
import com.test.serverapp.repository.ProvinceRepository;
import com.test.serverapp.repository.specification.ProvinceSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProvinceService {

    private final ProvinceRepository provinceRepository;
    private final ProvinceMapper provinceMapper;

    @Transactional(readOnly = true)
    public PageResponse<ProvinceResponse> getAll(ProvinceFilter filter, Pageable pageable) {
        return PageResponse.of(provinceRepository
                .findAll(ProvinceSpecification.from(filter), pageable)
                .map(provinceMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ProvinceResponse getById(Long id) {
        return provinceMapper.toResponse(find(id));
    }

    @Transactional
    public ProvinceResponse create(ProvinceRequest request) {
        if (provinceRepository.existsByCodeIgnoreCase(request.code())) {
            throw new DataConflictException("Province code already exists: " + request.code());
        }

        Province province = provinceMapper.toEntity(request);
        return provinceMapper.toResponse(provinceRepository.save(province));
    }

    @Transactional
    public ProvinceResponse update(Long id, ProvinceRequest request) {
        Province province = find(id);
        if (provinceRepository.existsByCodeIgnoreCaseAndIdNot(request.code(), id)) {
            throw new DataConflictException("Province code already exists: " + request.code());
        }

        provinceMapper.updateEntity(request, province);
        return provinceMapper.toResponse(provinceRepository.save(province));
    }

    @Transactional
    public void delete(Long id) {
        provinceRepository.delete(find(id));
    }

    private Province find(Long id) {
        return provinceRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Province not found: " + id));
    }
}
