package com.test.serverapp.service;

import com.test.serverapp.dto.request.BranchRequest;
import com.test.serverapp.error.DataLockException;
import com.test.serverapp.error.DataNotFoundException;
import com.test.serverapp.mapper.BranchMapperImpl;
import com.test.serverapp.model.AuditLog;
import com.test.serverapp.model.Branch;
import com.test.serverapp.model.Province;
import com.test.serverapp.model.User;
import com.test.serverapp.repository.AuditLogRepository;
import com.test.serverapp.repository.BranchRepository;
import com.test.serverapp.repository.ProvinceRepository;
import com.test.serverapp.repository.UserRepository;
import com.test.serverapp.security.UserPrincipal;
import com.test.serverapp.support.TestEntities;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import({BranchService.class, AuditService.class, BranchMapperImpl.class})
class BranchServiceAuditTest {

    @Autowired
    private BranchService branchService;

    @Autowired
    private BranchRepository branches;

    @Autowired
    private ProvinceRepository provinces;

    @Autowired
    private UserRepository users;

    @Autowired
    private AuditLogRepository auditLogs;

    @Autowired
    private EntityManager entityManager;

    private UserPrincipal actor;

    @BeforeEach
    void createActor() {
        User user = users.save(TestEntities.user("actor@example.com"));
        actor = new UserPrincipal(user.getId(), user.getEmail());
    }

    @Test
    void branchUpdatePersistsChangesAndAuditRecordWithActorAndTimestamp() {
        Branch branch = createBranch();
        BranchRequest request = new BranchRequest(
                branch.getCode(), "Renamed Branch", branch.getProvince().getId(), true, branch.getVersion());

        branchService.update(branch.getId(), request, actor);
        entityManager.flush();
        entityManager.clear();

        assertThat(branches.findById(branch.getId()).orElseThrow().getName()).isEqualTo("Renamed Branch");
        List<AuditLog> logs = auditLogs.findAll();
        assertThat(logs).singleElement().satisfies(log -> {
            assertThat(log.getAction()).isEqualTo(AuditService.UPDATE);
            assertThat(log.getEntityType()).isEqualTo(AuditService.BRANCH);
            assertThat(log.getEntityId()).isEqualTo(branch.getId());
            assertThat(log.getActorId()).isEqualTo(actor.id());
            assertThat(log.getActorEmail()).isEqualTo(actor.email());
            assertThat(log.getCreatedAt()).isNotNull();
            assertThat(log.getData()).contains("Renamed Branch");
        });
    }

    @Test
    void branchDeleteRemovesBranchButLeavesDeleteAuditRecord() {
        Branch branch = createBranch();
        Long branchId = branch.getId();

        branchService.delete(branchId, actor);
        entityManager.flush();
        entityManager.clear();

        assertThat(branches.findById(branchId)).isEmpty();
        List<AuditLog> logs = auditLogs.findAll();
        assertThat(logs).singleElement().satisfies(log -> {
            assertThat(log.getAction()).isEqualTo(AuditService.DELETE);
            assertThat(log.getEntityType()).isEqualTo(AuditService.BRANCH);
            assertThat(log.getEntityId()).isEqualTo(branchId);
            assertThat(log.getActorId()).isEqualTo(actor.id());
            assertThat(log.getActorEmail()).isEqualTo(actor.email());
            assertThat(log.getCreatedAt()).isNotNull();
        });
    }

    @Test
    void branchUpdateRejectsStaleVersion() {
        Branch branch = createBranch();
        BranchRequest request = new BranchRequest(
                branch.getCode(), "Renamed Branch", branch.getProvince().getId(), true, branch.getVersion() + 1);

        assertThatThrownBy(() -> branchService.update(branch.getId(), request, actor))
                .isInstanceOf(DataLockException.class);
        assertThat(branches.findById(branch.getId()).orElseThrow().getName()).isEqualTo("Branch One");
    }

    @Test
    void branchDeleteRejectsInactiveBranch() {
        Province province = provinces.save(TestEntities.province("P1", "Province One", true));
        Branch inactive = branches.saveAndFlush(TestEntities.branch("B2", "Inactive Branch", province, false));

        assertThatThrownBy(() -> branchService.delete(inactive.getId(), actor))
                .isInstanceOf(DataNotFoundException.class);
        assertThat(branches.findById(inactive.getId())).isPresent();
        assertThat(auditLogs.findAll()).isEmpty();
    }

    private Branch createBranch() {
        Province province = provinces.save(TestEntities.province("P1", "Province One", true));
        return branches.saveAndFlush(TestEntities.branch("B1", "Branch One", province, true));
    }

    @TestConfiguration
    static class AuditConfig {

        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper();
        }
    }
}