package com.test.serverapp.config;

import com.test.serverapp.repository.ProvinceRepository;
import com.test.serverapp.repository.StoreRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "app.seed.enabled=false")
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class SeederDisabledConfigTest {

    @Autowired
    private StoreRepository stores;

    @Autowired
    private ProvinceRepository provinces;

    @Test
    void disablingSeederLeavesMasterDataEmpty() {
        assertThat(provinces.count()).isZero();
        assertThat(stores.count()).isZero();
    }
}
