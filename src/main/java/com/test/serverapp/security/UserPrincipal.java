package com.test.serverapp.security;

/** What the JWT carries about the caller, used as the Authentication principal. */
public record UserPrincipal(Long id, String email) {
}
