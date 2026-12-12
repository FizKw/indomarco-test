package com.test.serverapp.security;

import com.test.serverapp.model.User;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Locale;
import java.util.stream.Stream;

@Getter
@RequiredArgsConstructor
public class AppUserDetail implements UserDetails {

    private final User user;

    /** A role contributes ROLE_<NAME> plus each of its privileges, e.g. GET:STORES. */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return user.getRoles().stream()
                .flatMap(role -> Stream.concat(
                        role.getPrivileges().stream()
                                .map(privilege -> new SimpleGrantedAuthority(
                                        privilege.getName().toUpperCase(Locale.ROOT))),
                        Stream.of(new SimpleGrantedAuthority(
                                "ROLE_" + role.getName().toUpperCase(Locale.ROOT)))))
                .toList();
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }
}
