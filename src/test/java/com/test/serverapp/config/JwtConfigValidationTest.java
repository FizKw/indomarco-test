package com.test.serverapp.config;

import com.test.serverapp.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class JwtConfigValidationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withBean(JwtService.class);

    @Test
    void contextFailsWhenJwtSecretIsTooShort() {
        runner.withBean(JwtProperties.class,
                        () -> new JwtProperties("too-short", "Bearer", 3_600_000, 604_800_000))
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasStackTraceContaining("jwt.secret must be at least 32 characters long");
                });
    }

    @Test
    void contextFailsWhenAccessTokenExpirationIsNotPositive() {
        runner.withBean(JwtProperties.class,
                        () -> new JwtProperties(
                                "test-secret-at-least-32-characters-long", "Bearer", 0, 604_800_000))
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .hasStackTraceContaining("jwt.access-token-expiration must be positive");
                });
    }
}
