package com.test.serverapp.service;

import com.test.serverapp.error.DataNotFoundException;
import com.test.serverapp.mapper.StoreMapper;
import com.test.serverapp.model.Branch;
import com.test.serverapp.model.Province;
import com.test.serverapp.model.Store;
import com.test.serverapp.model.User;
import com.test.serverapp.repository.BranchRepository;
import com.test.serverapp.repository.StoreRepository;
import com.test.serverapp.repository.UserRepository;
import com.test.serverapp.security.UserPrincipal;
import com.test.serverapp.support.TestEntities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StoreWhitelistServiceTest {

    private static final UserPrincipal ACTOR = new UserPrincipal(10L, "actor@example.com");

    @Mock
    private StoreRepository storeRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StoreMapper storeMapper;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private StoreService storeService;

    @Test
    void whitelistUpdateAddsSelectedStoresToEmptySelection() {
        User user = userWithWhitelist();
        Store store = store(1L, "Store One");
        givenUser(user);
        when(storeRepository.findAllByIdInAndActiveTrue(anyCollection())).thenReturn(List.of(store));

        storeService.updateWhitelist(ACTOR, List.of(store.getId()));

        assertThat(user.getWhitelistedStores()).containsExactly(store);
    }

    @Test
    void whitelistUpdateReplacesPreviousSelection() {
        User user = userWithWhitelist(store(99L, "Old Store"));
        Store replacement = store(1L, "Replacement Store");
        givenUser(user);
        when(storeRepository.findAllByIdInAndActiveTrue(anyCollection())).thenReturn(List.of(replacement));

        storeService.updateWhitelist(ACTOR, List.of(replacement.getId()));

        assertThat(user.getWhitelistedStores()).containsExactly(replacement);
    }

    @Test
    void whitelistUpdateWithNoStoresRemovesCurrentSelection() {
        User user = userWithWhitelist(store(99L, "Old Store"));
        givenUser(user);
        when(storeRepository.findAllByIdInAndActiveTrue(anyCollection())).thenReturn(List.of());

        storeService.updateWhitelist(ACTOR, List.of());

        assertThat(user.getWhitelistedStores()).isEmpty();
    }

    @Test
    void whitelistUpdateRejectsUnknownStoreAndKeepsCurrentSelection() {
        Store existing = store(99L, "Existing Store");
        User user = userWithWhitelist(existing);
        Store requested = store(1L, "Requested Store");
        when(storeRepository.findAllByIdInAndActiveTrue(anyCollection())).thenReturn(List.of(requested));

        assertThatThrownBy(() -> storeService.updateWhitelist(ACTOR, List.of(requested.getId(), 404L)))
                .isInstanceOf(DataNotFoundException.class);
        assertThat(user.getWhitelistedStores()).containsExactly(existing);
    }

    private void givenUser(User user) {
        when(userRepository.findById(ACTOR.id())).thenReturn(Optional.of(user));
    }

    private User userWithWhitelist(Store... stores) {
        User user = TestEntities.user(ACTOR.email());
        user.getWhitelistedStores().addAll(Set.of(stores));
        return user;
    }

    private Store store(Long id, String name) {
        Province province = TestEntities.province("P1", "Province", true);
        Branch branch = TestEntities.branch("B1", "Branch", province, true);
        Store store = TestEntities.store("S" + id, name, branch, true);
        store.setId(id);
        return store;
    }
}
