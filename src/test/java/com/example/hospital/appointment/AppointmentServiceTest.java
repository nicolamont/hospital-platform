package com.example.hospital.appointment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.hospital.doctor.Doctor;
import com.example.hospital.doctor.DoctorNotFoundException;
import com.example.hospital.doctor.DoctorRepository;
import com.example.hospital.patient.Patient;
import com.example.hospital.patient.PatientNotFoundException;
import com.example.hospital.patient.PatientRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Test della logica applicativa relativa agli appuntamenti. */
@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

  private static final LocalDateTime APPOINTMENT_DATE = LocalDateTime.of(2026, 12, 15, 10, 30);

  @Mock private AppointmentRepository appointmentRepository;
  @Mock private DoctorRepository doctorRepository;
  @Mock private PatientRepository patientRepository;

  @InjectMocks private AppointmentService appointmentService;

  @Test
  void shouldFindAllAppointments() {
    Appointment appointment = createAppointment(AppointmentStatus.REQUESTED);
    when(appointmentRepository.findAll()).thenReturn(List.of(appointment));

    List<AppointmentResponse> result = appointmentService.findAll();

    assertThat(result).hasSize(1);
    assertThat(result.getFirst().status()).isEqualTo(AppointmentStatus.REQUESTED);
  }

  @Test
  void shouldFindAppointmentById() {
    Appointment appointment = createAppointment(AppointmentStatus.CONFIRMED);
    when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

    AppointmentResponse result = appointmentService.findById(1L);

    assertThat(result.status()).isEqualTo(AppointmentStatus.CONFIRMED);
    assertThat(result.appointmentDateTime()).isEqualTo(APPOINTMENT_DATE);
  }

  @Test
  void shouldThrowWhenAppointmentDoesNotExist() {
    when(appointmentRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> appointmentService.findById(99L))
        .isInstanceOf(AppointmentNotFoundException.class);
  }

  @Test
  void shouldCreateAppointment() {
    Patient patient = createPatient();
    Doctor doctor = createDoctor();
    CreateAppointmentRequest request =
        new CreateAppointmentRequest(1L, 2L, APPOINTMENT_DATE, AppointmentStatus.REQUESTED);
    when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
    when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));
    when(appointmentRepository.save(any(Appointment.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    AppointmentResponse result = appointmentService.create(request);

    assertThat(result.status()).isEqualTo(AppointmentStatus.REQUESTED);
    assertThat(result.appointmentDateTime()).isEqualTo(APPOINTMENT_DATE);
    verify(appointmentRepository).save(any(Appointment.class));
  }

  @Test
  void shouldThrowWhenPatientDoesNotExistDuringCreation() {
    CreateAppointmentRequest request =
        new CreateAppointmentRequest(99L, 2L, APPOINTMENT_DATE, AppointmentStatus.REQUESTED);
    when(patientRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> appointmentService.create(request))
        .isInstanceOf(PatientNotFoundException.class);
  }

  @Test
  void shouldThrowWhenDoctorDoesNotExistDuringCreation() {
    CreateAppointmentRequest request =
        new CreateAppointmentRequest(1L, 99L, APPOINTMENT_DATE, AppointmentStatus.REQUESTED);
    when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));
    when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> appointmentService.create(request))
        .isInstanceOf(DoctorNotFoundException.class);
  }

  @Test
  void shouldUpdateAppointmentWithValidStatusTransition() {
    Appointment appointment = createAppointment(AppointmentStatus.REQUESTED);
    CreateAppointmentRequest request =
        new CreateAppointmentRequest(
            1L, 2L, APPOINTMENT_DATE.plusDays(1), AppointmentStatus.CONFIRMED);
    when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));
    when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));
    when(doctorRepository.findById(2L)).thenReturn(Optional.of(createDoctor()));
    when(appointmentRepository.save(any(Appointment.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    AppointmentResponse result = appointmentService.update(1L, request);

    assertThat(result.status()).isEqualTo(AppointmentStatus.CONFIRMED);
    assertThat(result.appointmentDateTime()).isEqualTo(APPOINTMENT_DATE.plusDays(1));
  }

  @Test
  void shouldRejectInvalidStatusTransitionDuringUpdate() {
    Appointment appointment = createAppointment(AppointmentStatus.REQUESTED);
    CreateAppointmentRequest request =
        new CreateAppointmentRequest(1L, 2L, APPOINTMENT_DATE, AppointmentStatus.COMPLETED);
    when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));
    when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));
    when(doctorRepository.findById(2L)).thenReturn(Optional.of(createDoctor()));

    assertThatThrownBy(() -> appointmentService.update(1L, request))
        .isInstanceOf(InvalidAppointmentStatusTransitionException.class);
  }

  @Test
  void shouldUpdateAppointmentStatusWithValidTransition() {
    Appointment appointment = createAppointment(AppointmentStatus.CONFIRMED);
    when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));
    when(appointmentRepository.save(any(Appointment.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    AppointmentResponse result =
        appointmentService.updateStatus(
            1L, new UpdateAppointmentStatusRequest(AppointmentStatus.COMPLETED));

    assertThat(result.status()).isEqualTo(AppointmentStatus.COMPLETED);
    verify(appointmentRepository).save(appointment);
  }

  @Test
  void shouldRejectInvalidStatusUpdate() {
    Appointment appointment = createAppointment(AppointmentStatus.COMPLETED);
    when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

    assertThatThrownBy(
            () ->
                appointmentService.updateStatus(
                    1L, new UpdateAppointmentStatusRequest(AppointmentStatus.CANCELLED)))
        .isInstanceOf(InvalidAppointmentStatusTransitionException.class);
  }

  @Test
  void shouldDeleteAppointment() {
    Appointment appointment = createAppointment(AppointmentStatus.REQUESTED);
    when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appointment));

    appointmentService.delete(1L);

    verify(appointmentRepository).delete(appointment);
  }

  private Appointment createAppointment(AppointmentStatus status) {
    return new Appointment(createPatient(), createDoctor(), APPOINTMENT_DATE, status);
  }

  private Patient createPatient() {
    return new Patient("Mario", "Rossi", LocalDate.of(1985, 4, 12), "RSSMRA85D12H501X");
  }

  private Doctor createDoctor() {
    return new Doctor("Mario Bianchi", "Cardiologia", "Cardiologia");
  }
}
