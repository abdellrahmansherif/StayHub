package com.hostverification.internal.web.Controller;

import com.common.GlobalExceptionHandler;
import com.hostverification.internal.application.AdminHostVerificationService;
import com.hostverification.internal.web.dto.*;
import com.identity.api.CurrentUserFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AdminHostVerificationControllerTest {

    @Mock private AdminHostVerificationService service;
    @Mock private CurrentUserFacade currentUser;

    @InjectMocks
    private AdminHostVerificationController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /admin/host-verifications forwards query params and returns 200")
    void list() throws Exception {
        when(service.list("PENDING", 0, 10, "submittedAt,desc"))
                .thenReturn(mock(AdminVerificationPageResponse.class));

        mockMvc.perform(get("/admin/host-verifications")
                        .param("status", "PENDING")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "submittedAt,desc"))
                .andExpect(status().isOk());

        verify(service).list("PENDING", 0, 10, "submittedAt,desc");
    }

    @Test
    @DisplayName("GET /admin/host-verifications/{id} returns 200")
    void getOne() throws Exception {
        UUID id = UUID.randomUUID();
        when(service.get(id)).thenReturn(mock(AdminVerificationDetailResponse.class));

        mockMvc.perform(get("/admin/host-verifications/" + id))
                .andExpect(status().isOk());

        verify(service).get(id);
    }

    @Test
    @DisplayName("PATCH /admin/host-verifications/{id}/decision returns 200")
    void decide() throws Exception {
        UUID adminId = UUID.randomUUID();
        UUID id = UUID.randomUUID();

        when(currentUser.getCurrentUserId()).thenReturn(adminId);
        when(service.decide(eq(adminId), eq(id), any(AdminDecisionRequest.class)))
                .thenReturn(mock(AdminDecisionResponse.class));

        mockMvc.perform(patch("/admin/host-verifications/" + id + "/decision")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"APPROVE\"}"))
                .andExpect(status().isOk());

        verify(service).decide(eq(adminId), eq(id), any(AdminDecisionRequest.class));
    }
}
