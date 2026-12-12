package com.hostverification.internal.web.Controller;

import com.common.GlobalExceptionHandler;
import com.hostverification.internal.application.HostVerificationService;
import com.hostverification.internal.domain.FaceMatchResult;
import com.hostverification.internal.web.dto.*;
import com.identity.api.CurrentUserFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class HostVerificationControllerTest {

    @Mock private HostVerificationService service;
    @Mock private CurrentUserFacade currentUser;

    @InjectMocks
    private HostVerificationController controller;

    private MockMvc mockMvc;
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /host-verifications returns 201")
    void submit() throws Exception {
        MockMultipartFile idFront = new MockMultipartFile("id_front", "f.jpg", "image/jpeg", new byte[]{1});
        MockMultipartFile idBack = new MockMultipartFile("id_back", "b.jpg", "image/jpeg", new byte[]{1});
        MockMultipartFile selfie = new MockMultipartFile("selfie_photo", "s.jpg", "image/jpeg", new byte[]{1});

        when(currentUser.getCurrentUserId()).thenReturn(userId);
        when(service.submit(eq(userId), any(HostVerificationRequest.class)))
                .thenReturn(mock(HostVerificationResponse.class));

        mockMvc.perform(multipart("/host-verifications")
                        .file(idFront)
                        .file(idBack)
                        .file(selfie)
                        .param("full_name", "Ali Mohamed")
                        .param("phone_number", "+201001234567"))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("GET /host-verifications/me/status returns 200")
    void getStatus() throws Exception {
        when(currentUser.getCurrentUserId()).thenReturn(userId);
        when(service.getStatus(userId)).thenReturn(
                new HostStatusResponse("NOT_SUBMITTED", false, true, false, null, null)
        );

        mockMvc.perform(get("/host-verifications/me/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verificationStatus").value("NOT_SUBMITTED"))
                .andExpect(jsonPath("$.canSubmitVerification").value(true));
    }

    @Test
    @DisplayName("GET /host-verifications/me returns 200")
    void getMine() throws Exception {
        when(currentUser.getCurrentUserId()).thenReturn(userId);
        when(service.getByUser(userId)).thenReturn(mock(HostVerificationResponse.class));

        mockMvc.perform(get("/host-verifications/me"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /host-verifications/{id}/face-match returns 200")
    void faceMatch() throws Exception {
        UUID verificationId = UUID.randomUUID();
        MockMultipartFile idFront = new MockMultipartFile("id_front", "f.jpg", "image/jpeg", new byte[]{1});
        MockMultipartFile selfie = new MockMultipartFile("selfie_photo", "s.jpg", "image/jpeg", new byte[]{1});

        when(currentUser.getCurrentUserId()).thenReturn(userId);
        when(currentUser.isAdmin()).thenReturn(false);
        when(service.runFaceMatch(eq(userId), eq(false), eq(verificationId), any(FaceMatchRequest.class)))
                .thenReturn(new FaceMatchResponse(0.92, 92.0, 0.80, FaceMatchResult.MATCH, 0.5));

        mockMvc.perform(multipart("/host-verifications/" + verificationId + "/face-match")
                        .file(idFront)
                        .file(selfie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("MATCH"))
                .andExpect(jsonPath("$.similarity").value(0.92));
    }
}
