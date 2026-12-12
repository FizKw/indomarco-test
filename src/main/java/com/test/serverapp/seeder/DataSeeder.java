package com.test.serverapp.seeder;

import com.test.serverapp.model.Branch;
import com.test.serverapp.model.Province;
import com.test.serverapp.model.Store;
import com.test.serverapp.repository.BranchRepository;
import com.test.serverapp.repository.ProvinceRepository;
import com.test.serverapp.repository.StoreRepository;
import com.test.serverapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Seeds varied master data for manual testing: every province, inactive and
 * soft-deleted rows, and a few whitelisted stores for the admin account.
 * Runs only when the database is still empty, so a restart does not duplicate
 * anything.
 */
@Component
@Order(2)
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private static final List<String[]> PROVINCES = List.of(
            new String[]{"AC", "Aceh"},
            new String[]{"SU", "Sumatera Utara"},
            new String[]{"SB", "Sumatera Barat"},
            new String[]{"RI", "Riau"},
            new String[]{"KR", "Kepulauan Riau"},
            new String[]{"JA", "Jambi"},
            new String[]{"SS", "Sumatera Selatan"},
            new String[]{"BB", "Bangka Belitung"},
            new String[]{"BE", "Bengkulu"},
            new String[]{"LA", "Lampung"},
            new String[]{"JK", "DKI Jakarta"},
            new String[]{"JB", "Jawa Barat"},
            new String[]{"JT", "Jawa Tengah"},
            new String[]{"YO", "DI Yogyakarta"},
            new String[]{"JI", "Jawa Timur"},
            new String[]{"BT", "Banten"},
            new String[]{"BA", "Bali"},
            new String[]{"NB", "Nusa Tenggara Barat"},
            new String[]{"NT", "Nusa Tenggara Timur"},
            new String[]{"KB", "Kalimantan Barat"},
            new String[]{"KT", "Kalimantan Tengah"},
            new String[]{"KS", "Kalimantan Selatan"},
            new String[]{"KU", "Kalimantan Timur"},
            new String[]{"KA", "Kalimantan Utara"},
            new String[]{"SW", "Sulawesi Utara"},
            new String[]{"SA", "Sulawesi Tengah"},
            new String[]{"SN", "Sulawesi Selatan"},
            new String[]{"SG", "Sulawesi Tenggara"},
            new String[]{"SR", "Sulawesi Barat"},
            new String[]{"GO", "Gorontalo"},
            new String[]{"MA", "Maluku"},
            new String[]{"MU", "Maluku Utara"},
            new String[]{"PB", "Papua Barat"},
            new String[]{"PBD", "Papua Barat Daya"},
            new String[]{"PA", "Papua"},
            new String[]{"PS", "Papua Selatan"},
            new String[]{"PT", "Papua Tengah"},
            new String[]{"PP", "Papua Pegunungan"});

    private static final String INACTIVE_PROVINCE = "SR";
    private static final int BRANCHES_PER_PROVINCE = 2;
    private static final String[] STORE_TYPES = {"Toko", "Minimarket", "Grosir", "Supermarket", "Apotek"};
    private static final int WHITELIST_COUNT = 3;

    private final ProvinceRepository provinceRepository;
    private final BranchRepository branchRepository;
    private final StoreRepository storeRepository;
    private final UserRepository userRepository;

    @Value("${app.seed.enabled:true}")
    private boolean enabled;

    @Value("${app.seed.store-count:20}")
    private int storeCount;

    @Value("${app.admin.email:admin@mail.com}")
    private String adminEmail;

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
            province.setActive(!INACTIVE_PROVINCE.equals(row[0]));
            provinces.add(provinceRepository.save(province));
        }

        List<Branch> branches = new ArrayList<>();
        Map<Province, String> provinceNames = new LinkedHashMap<>();
        int branchSequence = 0;
        for (Province province : provinces) {
            provinceNames.put(province, province.getName());
            for (int n = 1; n <= BRANCHES_PER_PROVINCE; n++) {
                Branch branch = new Branch();
                branch.setCode("BR-" + province.getCode() + "-" + n);
                branch.setName("Cabang " + province.getName() + " " + n);
                branch.setProvince(province);
                branch.setActive(branchSequence % 10 != 0);
                branches.add(branchRepository.save(branch));
                branchSequence++;
            }
        }

        Map<String, Store> whitelistCandidates = new LinkedHashMap<>();
        for (int i = 0; i < storeCount; i++) {
            Branch branch = branches.get(i % branches.size());
            Province province = branch.getProvince();
            boolean deleted = i % 9 == 0;
            boolean active = !deleted && i % 5 != 2;

            Store store = new Store();
            store.setCode("ST" + province.getCode() + "-" + String.format("%05d", i + 1));
            store.setName(STORE_TYPES[i % STORE_TYPES.length] + " "
                    + provinceNames.get(province) + " " + (i + 1));
            store.setBranch(branch);
            store.setActive(active);
            storeRepository.save(store);

            if (deleted) {
                storeRepository.delete(store);
            } else if (active && whitelistCandidates.size() < WHITELIST_COUNT
                    && !whitelistCandidates.containsKey(province.getCode())) {
                whitelistCandidates.put(province.getCode(), store);
            }
        }

        userRepository.findByEmailEager(adminEmail).ifPresent(user -> {
            Set<Store> whitelist = new HashSet<>(user.getWhitelistedStores());
            whitelist.addAll(whitelistCandidates.values());
            user.setWhitelistedStores(whitelist);
        });
    }
}