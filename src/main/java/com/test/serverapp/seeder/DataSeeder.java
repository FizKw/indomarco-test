package com.test.serverapp.seeder;

import com.test.serverapp.model.Branch;
import com.test.serverapp.model.Province;
import com.test.serverapp.model.Store;
import com.test.serverapp.repository.BranchRepository;
import com.test.serverapp.repository.ProvinceRepository;
import com.test.serverapp.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Seeds just enough data to exercise the API. Runs only when the database is
 * still empty, so a restart does not duplicate anything.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private static final List<String[]> PROVINCES = List.of(
            new String[]{"JK", "DKI Jakarta"},
            new String[]{"JB", "Jawa Barat"},
            new String[]{"JT", "Jawa Tengah"},
            new String[]{"JI", "Jawa Timur"},
            new String[]{"BT", "Banten"});

    private static final List<String[]> BRANCHES = List.of(
            new String[]{"BR-JKT", "Cabang Jakarta", "JK"},
            new String[]{"BR-BDG", "Cabang Bandung", "JB"},
            new String[]{"BR-SBY", "Cabang Surabaya", "JI"});

    private static final int STORE_COUNT = 10;

    private final ProvinceRepository provinceRepository;
    private final BranchRepository branchRepository;
    private final StoreRepository storeRepository;

    @Value("${app.seed.enabled:true}")
    private boolean enabled;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled || provinceRepository.count() > 0) {
            return;
        }

        List<Province> provinces = new ArrayList<>();
        for (String[] row : PROVINCES) {
            Province province = new Province();
            province.setCode(row[0]);
            province.setName(row[1]);
            provinces.add(provinceRepository.save(province));
        }

        List<Branch> branches = new ArrayList<>();
        for (String[] row : BRANCHES) {
            Branch branch = new Branch();
            branch.setCode(row[0]);
            branch.setName(row[1]);
            branch.setProvince(findProvince(provinces, row[2]));
            branches.add(branchRepository.save(branch));
        }

        for (int i = 0; i < STORE_COUNT; i++) {
            Branch branch = branches.get(i % branches.size());
            Store store = new Store();
            store.setCode("ST" + String.format("%03d", i + 1));
            store.setName("Toko " + branch.getName() + " " + (i + 1));
            store.setBranch(branch);
            storeRepository.save(store);
        }
    }

    private Province findProvince(List<Province> provinces, String code) {
        return provinces.stream()
                .filter(province -> province.getCode().equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Seed province missing: " + code));
    }
}
