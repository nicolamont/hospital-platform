package com.example.hospital.diagnosis;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

/** Test HTTP del controller REST delle diagnosi. */
@ExtendWith(MockitoExtension.class)
class DiagnosisControllerTest {

  @Mock private DiagnosisService diagnosisService;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
    validator.afterPropertiesSet();
    mockMvc =
        MockMvcBuilders.standaloneSetup(new DiagnosisController(diagnosisService))
            .setValidator(validator)
            .build();
  }

  @Test
  void shouldReturnAllDiagnoses() throws Exception {
    when(diagnosisService.findAll()).thenReturn(List.of(createResponse()));

    mockMvc
        .perform(get("/api/v1/diagnoses"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].description").value("Ipertensione arteriosa lieve"));
  }

  @Test
  void shouldReturnDiagnosesByMedicalRecordId() throws Exception {
    when(diagnosisService.findByMedicalRecordId(1L)).thenReturn(List.of(createResponse()));

    mockMvc
        .perform(get("/api/v1/diagnoses/medical-record/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].medicalRecordId").value(1));
  }

  @Test
  void shouldReturnDiagnosisById() throws Exception {
    when(diagnosisService.findById(1L)).thenReturn(createResponse());

    mockMvc
        .perform(get("/api/v1/diagnoses/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.description").value("Ipertensione arteriosa lieve"));
  }

  @Test
  void shouldCreateDiagnosisWithHttpCreated() throws Exception {
    when(diagnosisService.create(any(CreateDiagnosisRequest.class))).thenReturn(createResponse());

    mockMvc
        .perform(
            post("/api/v1/diagnoses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"medicalRecordId\":1,\"description\":\"Diagnosi\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1));
  }

  @Test
  void shouldRejectInvalidDiagnosisRequest() throws Exception {
    mockMvc
        .perform(
            post("/api/v1/diagnoses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"medicalRecordId\":null,\"description\":\"\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldUpdateDiagnosis() throws Exception {
    when(diagnosisService.update(any(Long.class), any(CreateDiagnosisRequest.class)))
        .thenReturn(createResponse());

    mockMvc
        .perform(
            put("/api/v1/diagnoses/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"medicalRecordId\":1,\"description\":\"Diagnosi aggiornata\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.description").value("Ipertensione arteriosa lieve"));
  }

  @Test
  void shouldDeleteDiagnosis() throws Exception {
    doNothing().when(diagnosisService).delete(1L);

    mockMvc.perform(delete("/api/v1/diagnoses/1")).andExpect(status().isNoContent());

    verify(diagnosisService).delete(1L);
  }

  private DiagnosisResponse createResponse() {
    return new DiagnosisResponse(1L, 1L, "Ipertensione arteriosa lieve");
  }
}
