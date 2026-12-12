package com.test.serverapp.repository;

import com.test.serverapp.dto.filter.StoreFilter;
import com.test.serverapp.model.Branch;
import com.test.serverapp.model.Province;
import com.test.serverapp.model.Store;
import com.test.serverapp.model.User;
import com.test.serverapp.repository.specification.StoreSpecification;
import com.test.serverapp.support.TestEntities;
import jakarta.persistence.EntityManager;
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
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class StoreQueryRepositoryTest {

    @Autowired
    private StoreRepository stores;

    @Autowired
    private BranchRepository branches;

    @Autowired
    private ProvinceRepository provinces;

    @Autowired
    private UserRepository users;

    @Autowired
    private EntityManager entityManager;

    private Province firstProvince;
    private Province secondProvince;
    private Branch firstBranch;
    private Branch secondBranch;
    private Store activeInFirst;
    private Store activeInSecond;
    private Store inactiveInFirst;
    private Store deletedInSecond;
    private User user;

    @BeforeEach
    void seed() {
        firstProvince = provinces.save(TestEntities.province("P1", "Province One", true));
        secondProvince = provinces.save(TestEntities.province("P2", "Province Two", true));

        firstBranch = branches.save(TestEntities.branch("B1", "Branch One", firstProvince, true));
        secondBranch = branches.save(TestEntities.branch("B2", "Branch Two", secondProvince, true));

        activeInFirst = stores.save(TestEntities.store("S1", "Store One", firstBranch, true));
        activeInSecond = stores.save(TestEntities.store("S2", "Store Two", secondBranch, true));
        inactiveInFirst = stores.save(TestEntities.store("S3", "Store Three", firstBranch, false));
        deletedInSecond = stores.save(TestEntities.store("S4", "Store Four", secondBranch, true));
        Store whitelistedSentinel = stores.save(TestEntities.store("S5", "Whitelist Sentinel", secondBranch, true));
        user = TestEntities.user("reader@example.com");
        user.getWhitelistedStores().add(whitelistedSentinel);
        user = users.save(user);

        stores.delete(deletedInSecond);
        stores.flush();
        entityManager.clear();
    }

    @Test
    void searchByProvinceReturnsOnlyStoresUnderThatProvince() {
        Page<Store> result = search("Province One");

        assertThat(result.getContent())
                .extracting(Store::getId)
                .containsExactly(activeInFirst.getId());
    }

    @Test
    void searchByProvinceIsCaseInsensitive() {
        Page<Store> result = search("pRoViNcE oNe");

        assertThat(result.getContent())
                .extracting(Store::getId)
                .containsExactly(activeInFirst.getId());
    }

    @Test
    void inactiveStoreIsExcludedFromSearch() {
        Page<Store> result = search("Province One");

        assertThat(result.getContent())
                .extracting(Store::getId)
                .doesNotContain(inactiveInFirst.getId());
    }

    @Test
    void branchFilterReturnsOnlyStoresUnderThatBranch() {
        Page<Store> result = stores.findAll(
                StoreSpecification.from(
                        new StoreFilter(null, null, null, firstBranch.getId()), user.getId()),
                PageRequest.of(0, 10));

        assertThat(result.getContent())
                .extracting(Store::getId)
                .containsExactly(activeInFirst.getId());
    }

    @Test
    void softDeletedStoreIsExcludedFromSearchAndDirectLookup() {
        Page<Store> result = search("Province Two");

        assertThat(result.getContent())
                .extracting(Store::getId)
                .contains(activeInSecond.getId())
                .doesNotContain(deletedInSecond.getId());
        assertThat(stores.findById(deletedInSecond.getId())).isEmpty();
    }

    @Test
    void whitelistIgnoresProvinceFilterAndAlwaysReturnsWhitelistedStore() {
        User managedUser = users.findById(user.getId()).orElseThrow();
        Store managedStore = stores.findById(activeInSecond.getId()).orElseThrow();
        managedUser.getWhitelistedStores().clear();
        managedUser.getWhitelistedStores().add(managedStore);
        users.saveAndFlush(managedUser);
        entityManager.clear();

        Page<Store> result = stores.findAll(
                StoreSpecification.whitelist(new StoreFilter(null, "Province One", null, null), user.getId()),
                PageRequest.of(0, 10));

        assertThat(result.getContent())
                .extracting(Store::getId)
                .containsExactly(activeInSecond.getId());
    }

    @Test
    void whitelistAppliesBranchFilter() {
        User managedUser = users.findById(user.getId()).orElseThrow();
        managedUser.getWhitelistedStores().add(stores.findById(activeInFirst.getId()).orElseThrow());
        users.saveAndFlush(managedUser);
        entityManager.clear();

        Page<Store> result = stores.findAll(
                StoreSpecification.whitelist(
                        new StoreFilter(null, null, null, firstBranch.getId()), user.getId()),
                PageRequest.of(0, 10));

        assertThat(result.getContent())
                .extracting(Store::getId)
                .containsExactly(activeInFirst.getId());
    }

    @Test
    void secondPageDoesNotRepeatOrContainAllRows() {
        Branch managedBranch = branches.findById(firstBranch.getId()).orElseThrow();
        List<Store> extraStores = new ArrayList<>();
        for (int index = 0; index < 25; index++) {
            extraStores.add(TestEntities.store("EXTRA-" + index, "Extra Store " + index, managedBranch, true));
        }
        stores.saveAll(extraStores);

        Page<Store> firstPage = stores.findAll(
                StoreSpecification.from(new StoreFilter(null, "Province One", null, null), user.getId()),
                PageRequest.of(0, 10));
        Page<Store> secondPage = stores.findAll(
                StoreSpecification.from(new StoreFilter(null, "Province One", null, null), user.getId()),
                PageRequest.of(1, 10));

        Set<Long> firstIds = firstPage.getContent().stream().map(Store::getId).collect(Collectors.toSet());
        Set<Long> secondIds = secondPage.getContent().stream().map(Store::getId).collect(Collectors.toSet());

        assertThat(firstPage.getContent()).hasSize(10);
        assertThat(secondPage.getContent()).hasSize(10);
        assertThat(firstPage.getTotalElements()).isEqualTo(26);
        assertThat(secondIds).doesNotContainAnyElementsOf(firstIds);
    }

    private Page<Store> search(String province) {
        return stores.findAll(
                StoreSpecification.from(new StoreFilter(null, province, null, null), user.getId()),
                PageRequest.of(0, 10));
    }
}
