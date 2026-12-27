package com.example.hospital.appointment;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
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

/** Test HTTP del controller REST degli appuntamenti. */
@ExtendWith(MockitoExtension.class)
class AppointmentControllerTest {

  @Mock private AppointmentService appointmentService;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
    validator.afterPropertiesSet();
    mockMvc =
        MockMvcBuilders.standaloneSetup(new AppointmentController(appointmentService))
            .setValidator(validator)
            .build();
  }

  @Test
  void shouldReturnAllAppointments() throws Exception {
    when(appointmentService.findAll()).thenReturn(List.of(createResponse()));

    mockMvc
        .perform(get("/api/v1/appointments"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].status").value("REQUESTED"));
  }

  @Test
  void shouldReturnAppointmentById() throws Exception {
    when(appointmentService.findById(1L)).thenReturn(createResponse());

    mockMvc
        .perform(get("/api/v1/appointments/1"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.patientId").value(1))
        .andExpect(jsonPath("$.doctorId").value(2));
  }

  @Test
  void shouldCreateAppointmentWithHttpCreated() throws Exception {
    when(appointmentService.create(any(CreateAppointmentRequest.class))).thenReturn(createResponse());

    mockMvc
        .perform(
            post("/api/v1/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validAppointmentJson()))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.status").value("REQUESTED"));
  }

  @Test
  void shouldRejectInvalidAppointmentRequest() throws Exception {
    mockMvc
        .perform(
            post("/api/v1/appointments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "patientId": null,
                      "doctorId": null,
                      "appointmentDateTime": null,
                      "status": null
                    }
                    """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldUpdateAppointment() throws Exception {
    when(appointmentService.update(any(Long.class), any(CreateAppointmentRequest.class)))
        .thenReturn(createResponse());

    mockMvc
        .perform(
            put("/api/v1/appointments/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validAppointmentJson()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("REQUESTED"));
  }

  @Test
  void shouldUpdateAppointmentStatus() throws Exception {
    AppointmentResponse response =
        new AppointmentResponse(1L, 1L, 2L, appointmentDate(), AppointmentStatus.CONFIRMED);
    when(appointmentService.updateStatus(any(Long.class), any(UpdateAppointmentStatusRequest.class)))
        .thenReturn(response);

    mockMvc
        .perform(
            patch("/api/v1/appointments/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"status":"CONFIRMED"}"""))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("CONFIRMED"));
  }

  @Test
  void shouldRejectInvalidStatusRequest() throws Exception {
    mockMvc
        .perform(
            patch("/api/v1/appointments/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"status":null}"""))
        .andExpect(status().isBadRequest());
  }

  @Test
  void shouldDeleteAppointment() throws Exception {
    doNothing().when(appointmentService).delete(1L);

    mockMvc.perform(delete("/api/v1/appointments/1")).andExpect(status().isNoContent());

    verify(appointmentService).delete(1L);
  }

  private AppointmentResponse createResponse() {
    return new AppointmentResponse(1L, 1L, 2L, appointmentDate(), AppointmentStatus.REQUESTED);
  }

  private LocalDateTime appointmentDate() {
    return LocalDateTime.of(2026, 12, 15, 10, 30);
  }

  private String validAppointmentJson() {
    return """
        {
          "patientId": 1,
          "doctorId": 2,
          "appointmentDateTime": "2026-12-15T10:30:00",
          "status": "REQUESTED"
        }
        """;
  }
}
