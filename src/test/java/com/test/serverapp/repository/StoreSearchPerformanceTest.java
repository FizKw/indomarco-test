package com.test.serverapp.repository;

import com.test.serverapp.dto.filter.StoreFilter;
import com.test.serverapp.model.Store;
import com.test.serverapp.repository.specification.StoreSpecification;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeout;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Sql(scripts = "/sql/seed-20000-stores.sql")
class StoreSearchPerformanceTest {

    private static final long ACCEPTABLE_SEARCH_TIME_MILLIS = 5_000;

    @Autowired
    private StoreRepository stores;

    @Test
    void searchAcrossTwentyThousandStoresCompletesWithinAcceptableTime() {
        Page<Store> result = assertTimeout(Duration.ofMillis(ACCEPTABLE_SEARCH_TIME_MILLIS), () ->
                stores.findAll(
                        StoreSpecification.from(new StoreFilter(null, "Province One", null, null), 1L),
                        PageRequest.of(0, 10)));

        assertThat(result.getTotalElements()).isEqualTo(10_000);
    }
}
