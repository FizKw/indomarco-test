package com.test.serverapp.controller;

import com.test.serverapp.config.JwtProperties;
import com.test.serverapp.config.SecurityConfig;
import com.test.serverapp.dto.PageMeta;
import com.test.serverapp.dto.PageResponse;
import com.test.serverapp.error.RestAccessDeniedHandler;
import com.test.serverapp.error.RestAuthenticationEntryPoint;
import com.test.serverapp.model.Privilege;
import com.test.serverapp.model.Role;
import com.test.serverapp.model.User;
import com.test.serverapp.security.AppUserDetail;
import com.test.serverapp.security.JwtFilter;
import com.test.serverapp.service.AppDetailService;
import com.test.serverapp.service.JwtService;
import com.test.serverapp.service.ProvinceService;
import com.test.serverapp.support.TestEntities;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProvinceController.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@EnableConfigurationProperties(JwtProperties.class)
@Import({SecurityConfig.class, JwtFilter.class, JwtService.class,
        RestAuthenticationEntryPoint.class, RestAccessDeniedHandler.class})
class ProvinceControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private ProvinceService provinceService;

    @MockitoBean
    private AppDetailService appDetailService;

    @MockitoBean(name = "jpaMappingContext")
    private JpaMetamodelMappingContext jpaMappingContext;

    @TestConfiguration
    static class FilterRegistrationConfig {

        @Bean
        FilterRegistrationBean<JwtFilter> jwtFilterRegistration(JwtFilter jwtFilter) {
            FilterRegistrationBean<JwtFilter> registration = new FilterRegistrationBean<>(jwtFilter);
            registration.setEnabled(false);
            return registration;
        }
    }

    @Test
    void unauthenticatedRequestIsRejectedWithUnauthorized() throws Exception {
        mockMvc.perform(get("/api/province"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedRequestReachesController() throws Exception {
        when(provinceService.getAll(any(), any()))
                .thenReturn(new PageResponse<>(List.of(), new PageMeta(0, 10, 0, 0)));
        String token = accessTokenFor("GET:PROVINCES");

        assertThat(jwtService.isTokenValid(token)).isTrue();
        mockMvc.perform(get("/api/province")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void authenticatedUserWithoutRequiredAuthorityIsForbidden() throws Exception {
        String token = accessTokenFor("GET:STORE");

        mockMvc.perform(get("/api/province")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    private String accessTokenFor(String authority) {
        Privilege privilege = new Privilege();
        privilege.setName(authority);
        Role role = new Role();
        role.setName("EMPLOYEE");
        role.setPrivileges(Set.of(privilege));
        User user = TestEntities.user("reader@example.com");
        user.setId(1L);
        user.setRoles(Set.of(role));

        return jwtService.generateAccessToken(new AppUserDetail(user));
    }
}