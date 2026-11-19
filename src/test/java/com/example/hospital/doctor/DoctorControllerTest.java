package com.example.hospital.doctor;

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

/** Test HTTP del controller REST dei dottori. */
@ExtendWith(MockitoExtension.class)
class DoctorControllerTest {

  @Mock private DoctorService doctorService;

  private MockMvc mockMvc;

  private Doctor createDoctor() {
    return new Doctor("Franco Baresi", "Chirurgia", "Chirurgia");
  }

  private String validDoctorJson() {
    return """
        {
        "name": "Franco Baresi",
        "specialization": "Chirurgia",
        "department": "Chirurgia"
        }
        """;
  }

  @BeforeEach
  void setUp() {
    LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
    validator.afterPropertiesSet();
    mockMvc =
        MockMvcBuilders.standaloneSetup(new DoctorController(doctorService))
            .setValidator(validator)
            .build();
  }

  @Test
  void shouldReturnAllDoctors() throws Exception {

    when(doctorService.findAll()).thenReturn(List.of(createDoctor()));

    mockMvc
        .perform(get("/api/v1/doctors"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].name").value("Franco Baresi"))
        .andExpect(jsonPath("$[0].specialization").value("Chirurgia"));
  }

  @Test
  void shouldReturnDoctorById() throws Exception {

    when(doctorService.findById(1L)).thenReturn(createDoctor());

    mockMvc
        .perform(get("/api/v1/doctors/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Franco Baresi"))
        .andExpect(jsonPath("$.specialization").value("Chirurgia"));
  }

  @Test
  void shouldReturnNotFoundWhenDoctorDoesNotExist() throws Exception {

    when(doctorService.findById(99L)).thenThrow(new DoctorNotFoundException(99L));

    mockMvc.perform(get("/api/v1/doctors/99")).andExpect(status().isNotFound());
  }

  @Test
  void shouldCreateDoctorWithHttpCreated() throws Exception {

    when(doctorService.create(any(Doctor.class))).thenReturn(createDoctor());

    mockMvc
        .perform(
            post("/api/v1/doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validDoctorJson()))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.name").value("Franco Baresi"));
  }

  @Test
  void shouldRejectInvalidDoctorRequest() throws Exception {

    mockMvc
        .perform(
            post("/api/v1/doctors")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                        {
                          "name": "",
                          "specialization": "Chirurgia",
                          "department": ""
                        }
                        """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldUpdateDoctor() throws Exception {

    when(doctorService.update(any(Long.class), any(Doctor.class))).thenReturn(createDoctor());

    mockMvc
        .perform(
            put("/api/v1/doctors/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validDoctorJson()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Franco Baresi"));
  }

  @Test
  void shouldDeleteDoctor() throws Exception {

    doNothing().when(doctorService).delete(1L);

    mockMvc.perform(delete("/api/v1/doctors/1")).andExpect(status().isNoContent());

    verify(doctorService).delete(1L);
  }
}
