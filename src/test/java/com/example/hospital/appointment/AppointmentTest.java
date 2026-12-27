package com.example.hospital.appointment;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.hospital.doctor.Doctor;
import com.example.hospital.patient.Patient;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** Test unitari dell'entità Appointment. */
class AppointmentTest {

  @Test
  void shouldCreateAppointmentAndExposeValuesThroughGetters() {
    Patient patient = createPatient();
    Doctor doctor = createDoctor();
    LocalDateTime appointmentDate = LocalDateTime.of(2026, 12, 15, 10, 30);

    Appointment appointment =
        new Appointment(patient, doctor, appointmentDate, AppointmentStatus.REQUESTED);

    assertThat(appointment.getId()).isNull();
    assertThat(appointment.getPatient()).isSameAs(patient);
    assertThat(appointment.getDoctor()).isSameAs(doctor);
    assertThat(appointment.getAppointmentDateTime()).isEqualTo(appointmentDate);
    assertThat(appointment.getStatus()).isEqualTo(AppointmentStatus.REQUESTED);
  }

  @Test
  void shouldUpdateAppointmentThroughSetters() {
    Appointment appointment =
        new Appointment(
            createPatient(),
            createDoctor(),
            LocalDateTime.of(2026, 12, 15, 10, 30),
            AppointmentStatus.REQUESTED);
    Patient newPatient =
        new Patient("Luigi", "Bianchi", LocalDate.of(1990, 6, 20), "BNCLGU90H20H501Z");
    Doctor newDoctor = new Doctor("Anna Verdi", "Neurologia", "Neurologia");
    LocalDateTime newDate = LocalDateTime.of(2026, 12, 20, 14, 0);

    appointment.setPatient(newPatient);
    appointment.setDoctor(newDoctor);
    appointment.setAppointmentDateTime(newDate);
    appointment.setStatus(AppointmentStatus.CONFIRMED);

    assertThat(appointment.getPatient()).isSameAs(newPatient);
    assertThat(appointment.getDoctor()).isSameAs(newDoctor);
    assertThat(appointment.getAppointmentDateTime()).isEqualTo(newDate);
    assertThat(appointment.getStatus()).isEqualTo(AppointmentStatus.CONFIRMED);
  }

  private Patient createPatient() {
    return new Patient("Mario", "Rossi", LocalDate.of(1985, 4, 12), "RSSMRA85D12H501X");
  }

  private Doctor createDoctor() {
    return new Doctor("Mario Bianchi", "Cardiologia", "Cardiologia");
  }
}
