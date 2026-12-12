package com.test.serverapp.service;

import com.test.serverapp.dto.PageResponse;
import com.test.serverapp.dto.filter.ProvinceFilter;
import com.test.serverapp.dto.request.ProvinceRequest;
import com.test.serverapp.dto.response.ProvinceResponse;
import com.test.serverapp.error.DataConflictException;
import com.test.serverapp.error.DataLockException;
import com.test.serverapp.error.DataNotFoundException;
import com.test.serverapp.mapper.ProvinceMapper;
import com.test.serverapp.model.Province;
import com.test.serverapp.repository.ProvinceRepository;
import com.test.serverapp.repository.UserRepository;
import com.test.serverapp.repository.specification.ProvinceSpecification;
import com.test.serverapp.security.UserPrincipal;
import jakarta.persistence.PessimisticLockException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProvinceService {

    private final ProvinceRepository provinceRepository;
    private final UserRepository userRepository;
    private final ProvinceMapper provinceMapper;
    private final AuditService auditService;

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
    public ProvinceResponse create(ProvinceRequest request, UserPrincipal principal) {
        if (provinceRepository.existsByCodeIgnoreCase(request.code())) {
            throw new DataConflictException("Province code already exists: " + request.code());
        }

        Province province = provinceMapper.toEntity(request);
        province.setActive(request.active() == null || request.active());
        province.setCreatedAt(LocalDateTime.now());
        province.setCreatedBy(userRepository.getReferenceById(principal.id()));

        ProvinceResponse response = provinceMapper.toResponse(provinceRepository.save(province));
        auditService.record(AuditService.PROVINCE, response.id(), AuditService.CREATE, response, principal);
        return response;
    }

    @Transactional
    public ProvinceResponse update(Long id, ProvinceRequest request, UserPrincipal principal) {
        Province province = find(id);
        if (provinceRepository.existsByCodeIgnoreCaseAndIdNot(request.code(), id)) {
            throw new DataConflictException("Province code already exists: " + request.code());
        }

        if (!province.getVersion().equals(request.version())) {
            throw new DataLockException("Province version mismatch: " + request.version());
        }


        provinceMapper.updateEntity(request, province);
        if (request.active() != null) {
            province.setActive(request.active());
        }
        province.setUpdatedAt(LocalDateTime.now());
        province.setUpdatedBy(userRepository.getReferenceById(principal.id()));

        ProvinceResponse response = provinceMapper.toResponse(provinceRepository.saveAndFlush(province));
        auditService.record(AuditService.PROVINCE, response.id(), AuditService.UPDATE, response, principal);
        return response;
    }

    @Transactional
    public void delete(Long id, UserPrincipal principal) {
        try{
            Province province = provinceRepository.findLockingPessimisticById(id)
                    .filter(Province::isActive)
                    .orElseThrow(
                () -> new DataNotFoundException("Province not found: " + id)
            );

            ProvinceResponse snapshot = provinceMapper.toResponse(province);
            province.setUpdatedAt(LocalDateTime.now());
            province.setUpdatedBy(userRepository.getReferenceById(principal.id()));
            provinceRepository.saveAndFlush(province);
            provinceRepository.delete(province);
            auditService.record(AuditService.PROVINCE, id, AuditService.DELETE, snapshot, principal);
        } catch (PessimisticLockException e) {
            throw new DataLockException ("Data is currently being processed by another request, please try again");
        }
    }

    private Province find(Long id) {
        return provinceRepository.findById(id)
                .filter(Province::isActive)
                .orElseThrow(() -> new DataNotFoundException("Province not found: " + id));
    }
}
