package com.test.serverapp.repository;

import com.test.serverapp.dto.filter.BranchFilter;
import com.test.serverapp.model.Branch;
import com.test.serverapp.model.Province;
import com.test.serverapp.repository.specification.BranchSpecification;
import com.test.serverapp.support.TestEntities;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class BranchQueryRepositoryTest {

    @Autowired
    private BranchRepository branches;

    @Autowired
    private ProvinceRepository provinces;

    private Province firstProvince;
    private Branch firstBranch;

    @BeforeEach
    void seed() {
        firstProvince = provinces.save(TestEntities.province("P1", "Province One", true));
        Province secondProvince = provinces.save(TestEntities.province("P2", "Province Two", true));

        firstBranch = branches.save(TestEntities.branch("B1", "Branch One", firstProvince, true));
        branches.save(TestEntities.branch("B2", "Branch Two", secondProvince, true));
    }

    @Test
    void provinceFilterReturnsOnlyBranchesUnderThatProvince() {
        Page<Branch> result = branches.findAll(
                BranchSpecification.from(new BranchFilter(null, null, firstProvince.getId())),
                PageRequest.of(0, 10));

        assertThat(result.getContent())
                .extracting(Branch::getId)
                .containsExactly(firstBranch.getId());
    }
}