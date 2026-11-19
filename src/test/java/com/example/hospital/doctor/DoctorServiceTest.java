package com.example.hospital.doctor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Test della logica applicativa relativa ai dottori. */
@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {

  @Mock private DoctorRepository doctorRepository;

  @InjectMocks private DoctorService doctorService;

  private Doctor createDoctor() {
    return new Doctor("Mario Giordano", "Chirurgia", "Chirurgia");
  }

  @Test
  void shouldFindAllDoctors() {

    Doctor doctor = createDoctor();
    when(doctorRepository.findAll()).thenReturn(List.of(doctor));
    List<Doctor> result = doctorService.findAll();

    assertThat(result).containsExactly(doctor);
  }

  @Test
  void shouldFindDoctorById() {

    Doctor doctor = createDoctor();
    when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
    Doctor result = doctorService.findById(1L);

    assertThat(result).isSameAs(doctor);
  }

  @Test
  void shouldThrowWhenDoctorDoesNotExist() {

    when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> doctorService.findById(99L))
        .isInstanceOf(DoctorNotFoundException.class);
  }

  @Test
  void shouldCreateDoctor() {

    Doctor doctor = createDoctor();
    when(doctorRepository.save(doctor)).thenReturn(doctor);

    Doctor response = doctorService.create(doctor);

    assertThat(response).isSameAs(doctor);
    verify(doctorRepository).save(doctor);
  }

  @Test
  void shouldUpdateDoctor() {

    Doctor doctor = createDoctor();
    Doctor updateDoctor = new Doctor("Flavio Grigi", "Cardiologia", "Cardiologia");
    when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
    when(doctorRepository.save(any(Doctor.class)))
        .thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

    Doctor resposne = doctorService.update(1L, updateDoctor);

    assertThat(resposne.getName()).isEqualTo("Flavio Grigi");
    assertThat(resposne.getDepartment()).isEqualTo("Cardiologia");
    assertThat(resposne.getSpecialization()).isEqualTo("Cardiologia");
  }

  @Test
  void shouldDeleteDoctor() {

    Doctor doctor = createDoctor();
    when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));

    doctorService.delete(1L);

    verify(doctorRepository).delete(doctor);
  }
}
