package com.example.hospital.medicalrecord;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

/** Test HTTP del controller REST delle cartelle cliniche. */
@ExtendWith(MockitoExtension.class)
class MedicalRecordControllerTest {

  @Mock private MedicalRecordService medicalRecordService;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
    validator.afterPropertiesSet();
    mockMvc =
        MockMvcBuilders.standaloneSetup(new MedicalRecordController(medicalRecordService))
            .setValidator(validator)
            .build();
  }

  @Test
  void shouldCreateMedicalRecordWithHttpCreated() throws Exception {
    when(medicalRecordService.create(1L)).thenReturn(new MedicalRecordResponse(1L, 1L));

    mockMvc
        .perform(
            post("/api/v1/medical-records")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":1}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.patientId").value(1));
  }

  @Test
  void shouldRejectInvalidMedicalRecordRequest() throws Exception {
    mockMvc
        .perform(
            post("/api/v1/medical-records")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"patientId\":null}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldReturnMedicalRecordById() throws Exception {
    when(medicalRecordService.findById(1L)).thenReturn(new MedicalRecordResponse(1L, 1L));

    mockMvc
        .perform(get("/api/v1/medical-records/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.patientId").value(1));
  }

  @Test
  void shouldReturnMedicalRecordByPatientId() throws Exception {
    when(medicalRecordService.findByPatientId(1L)).thenReturn(new MedicalRecordResponse(1L, 1L));

    mockMvc
        .perform(get("/api/v1/medical-records/patient/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(1));
  }
}
