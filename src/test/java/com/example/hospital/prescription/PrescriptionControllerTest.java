package com.example.hospital.prescription;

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

/** Test HTTP del controller REST delle prescrizioni. */
@ExtendWith(MockitoExtension.class)
class PrescriptionControllerTest {

  @Mock private PrescriptionService prescriptionService;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
    validator.afterPropertiesSet();
    mockMvc =
        MockMvcBuilders.standaloneSetup(new PrescriptionController(prescriptionService))
            .setValidator(validator)
            .build();
  }

  @Test
  void shouldReturnAllPrescriptions() throws Exception {
    when(prescriptionService.findAll()).thenReturn(List.of(createResponse()));

    mockMvc
        .perform(get("/api/v1/prescriptions"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].medication").value("Farmaco demo"));
  }

  @Test
  void shouldReturnPrescriptionsByMedicalRecordId() throws Exception {
    when(prescriptionService.findByMedicalRecordId(1L)).thenReturn(List.of(createResponse()));

    mockMvc
        .perform(get("/api/v1/prescriptions/medical-record/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].medicalRecordId").value(1));
  }

  @Test
  void shouldReturnPrescriptionById() throws Exception {
    when(prescriptionService.findById(1L)).thenReturn(createResponse());

    mockMvc
        .perform(get("/api/v1/prescriptions/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dosage").value("10 mg"));
  }

  @Test
  void shouldCreatePrescriptionWithHttpCreated() throws Exception {
    when(prescriptionService.create(any(CreatePrescriptionRequest.class))).thenReturn(createResponse());

    mockMvc
        .perform(
            post("/api/v1/prescriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validPrescriptionJson()))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.medication").value("Farmaco demo"));
  }

  @Test
  void shouldRejectInvalidPrescriptionRequest() throws Exception {
    mockMvc
        .perform(
            post("/api/v1/prescriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "medicalRecordId": null,
                      "medication": "",
                      "dosage": "",
                      "instructions": ""
                    }
                    """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldUpdatePrescription() throws Exception {
    when(prescriptionService.update(any(Long.class), any(CreatePrescriptionRequest.class)))
        .thenReturn(createResponse());

    mockMvc
        .perform(
            put("/api/v1/prescriptions/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validPrescriptionJson()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.instructions").value("Assumere una compressa al giorno"));
  }

  @Test
  void shouldDeletePrescription() throws Exception {
    doNothing().when(prescriptionService).delete(1L);

    mockMvc.perform(delete("/api/v1/prescriptions/1")).andExpect(status().isNoContent());

    verify(prescriptionService).delete(1L);
  }

  private PrescriptionResponse createResponse() {
    return new PrescriptionResponse(
        1L, 1L, "Farmaco demo", "10 mg", "Assumere una compressa al giorno");
  }

  private String validPrescriptionJson() {
    return """
        {
          "medicalRecordId": 1,
          "medication": "Farmaco demo",
          "dosage": "10 mg",
          "instructions": "Assumere una compressa al giorno"
        }
        """;
  }
}
