package com.test.serverapp.controller;

import com.test.serverapp.dto.PageMeta;
import com.test.serverapp.dto.PageResponse;
import com.test.serverapp.dto.filter.BranchFilter;
import com.test.serverapp.service.BranchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class BranchFilterBindingTest {

    @Mock
    private BranchService branchService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(new BranchController(branchService))
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void provinceIdQueryParameterBindsToFilter() throws Exception {
        when(branchService.getAll(any(BranchFilter.class), any(Pageable.class)))
                .thenReturn(new PageResponse<>(List.of(), new PageMeta(0, 10, 0, 0)));

        mockMvc.perform(get("/api/branch").param("provinceId", "7"))
                .andExpect(status().isOk());

        ArgumentCaptor<BranchFilter> filter = ArgumentCaptor.forClass(BranchFilter.class);
        verify(branchService).getAll(filter.capture(), any(Pageable.class));
        assertThat(filter.getValue().provinceId()).isEqualTo(7L);
    }
}