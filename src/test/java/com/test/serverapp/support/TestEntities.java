package com.test.serverapp.support;

import com.test.serverapp.model.Branch;
import com.test.serverapp.model.Province;
import com.test.serverapp.model.Store;
import com.test.serverapp.model.User;

import java.util.HashSet;

/** Small entity builders so each test reads as data, not as setup boilerplate. */
public final class TestEntities {

    private TestEntities() {
    }

    public static Province province(String code, String name, boolean active) {
        Province province = new Province();
        province.setCode(code);
        province.setName(name);
        province.setActive(active);
        return province;
    }

    public static Branch branch(String code, String name, Province province, boolean active) {
        Branch branch = new Branch();
        branch.setCode(code);
        branch.setName(name);
        branch.setProvince(province);
        branch.setActive(active);
        return branch;
    }

    public static Store store(String code, String name, Branch branch, boolean active) {
        Store store = new Store();
        store.setCode(code);
        store.setName(name);
        store.setBranch(branch);
        store.setActive(active);
        return store;
    }

    public static User user(String email) {
        User user = new User();
        user.setName("Test User");
        user.setEmail(email);
        user.setPassword("irrelevant-hash");
        user.setRoles(new HashSet<>());
        user.setWhitelistedStores(new HashSet<>());
        return user;
    }
}
