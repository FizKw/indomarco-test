package com.test.serverapp.config;

import com.test.serverapp.repository.ProvinceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "app.seed.enabled=true",
        "app.seed.store-count=5"
})
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class SeederStoreCountConfigTest {

    @Autowired
    private ProvinceRepository provinces;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void configuredStoreCountControlsSeededData() {
        assertThat(provinces.count()).isPositive();
        assertThat(jdbcTemplate.queryForObject("select count(*) from mt_store", Long.class))
                .isEqualTo(5L);
    }
}
