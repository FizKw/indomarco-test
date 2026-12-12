package com.test.serverapp.repository;

import com.test.serverapp.model.Branch;
import com.test.serverapp.model.Province;
import com.test.serverapp.repository.specification.BranchSpecification;
import com.test.serverapp.support.TestEntities;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class FetchStrategyTest {

    @Autowired
    private BranchRepository branches;

    @Autowired
    private ProvinceRepository provinces;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void seed() {
        List<Province> provincesToSave = new ArrayList<>();
        for (int index = 0; index < 5; index++) {
            provincesToSave.add(TestEntities.province("P" + index, "Province " + index, true));
        }
        List<Province> savedProvinces = provinces.saveAll(provincesToSave);

        List<Branch> branchesToSave = new ArrayList<>();
        for (int index = 0; index < 10; index++) {
            branchesToSave.add(TestEntities.branch(
                    "B" + index, "Branch " + index, savedProvinces.get(index % savedProvinces.size()), true));
        }
        branches.saveAll(branchesToSave);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void branchPageFetchesProvinceWithoutOneQueryPerRow() {
        Statistics statistics = statistics();

        Page<Branch> page = branches.findAll(
                BranchSpecification.from(null), PageRequest.of(0, 10));
        page.getContent().forEach(branch -> assertThat(branch.getProvince().getName()).isNotBlank());

        assertThat(page.getTotalElements()).isEqualTo(10);
        assertThat(statistics.getPrepareStatementCount()).isLessThanOrEqualTo(2);
    }

    private Statistics statistics() {
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
        return statistics;
    }
}