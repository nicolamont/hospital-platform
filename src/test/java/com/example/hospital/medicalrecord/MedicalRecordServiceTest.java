package com.example.hospital.medicalrecord;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.hospital.patient.Patient;
import com.example.hospital.patient.PatientNotFoundException;
import com.example.hospital.patient.PatientRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Test della logica applicativa relativa alle cartelle cliniche. */
@ExtendWith(MockitoExtension.class)
class MedicalRecordServiceTest {

  @Mock private MedicalRecordRepository medicalRecordRepository;
  @Mock private PatientRepository patientRepository;

  @InjectMocks private MedicalRecordService medicalRecordService;

  @Test
  void shouldFindMedicalRecordById() {
    when(medicalRecordRepository.findById(1L)).thenReturn(Optional.of(createMedicalRecord()));

    MedicalRecordResponse result = medicalRecordService.findById(1L);

    assertThat(result.patientId()).isNull();
  }

  @Test
  void shouldThrowWhenMedicalRecordDoesNotExist() {
    when(medicalRecordRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> medicalRecordService.findById(99L))
        .isInstanceOf(MedicalRecordNotFoundException.class);
  }

  @Test
  void shouldFindMedicalRecordByPatientId() {
    when(medicalRecordRepository.findByPatientId(1L))
        .thenReturn(Optional.of(createMedicalRecord()));

    MedicalRecordResponse result = medicalRecordService.findByPatientId(1L);

    assertThat(result.patientId()).isNull();
  }

  @Test
  void shouldThrowWhenMedicalRecordDoesNotExistForPatient() {
    when(medicalRecordRepository.findByPatientId(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> medicalRecordService.findByPatientId(99L))
        .isInstanceOf(MedicalRecordNotFoundException.class);
  }

  @Test
  void shouldCreateMedicalRecord() {
    when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));
    when(medicalRecordRepository.existsByPatientId(1L)).thenReturn(false);
    when(medicalRecordRepository.save(any(MedicalRecord.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    MedicalRecordResponse result = medicalRecordService.create(1L);

    assertThat(result.patientId()).isNull();
    verify(medicalRecordRepository).save(any(MedicalRecord.class));
  }

  @Test
  void shouldThrowWhenPatientDoesNotExistDuringCreation() {
    when(patientRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> medicalRecordService.create(99L))
        .isInstanceOf(PatientNotFoundException.class);
  }

  @Test
  void shouldThrowWhenPatientAlreadyHasMedicalRecord() {
    when(patientRepository.findById(1L)).thenReturn(Optional.of(createPatient()));
    when(medicalRecordRepository.existsByPatientId(1L)).thenReturn(true);

    assertThatThrownBy(() -> medicalRecordService.create(1L))
        .isInstanceOf(MedicalRecordAlreadyExistsException.class);
  }

  private Patient createPatient() {
    return new Patient("Mario", "Rossi", LocalDate.of(1985, 4, 12), "RSSMRA85D12H501X");
  }

  private MedicalRecord createMedicalRecord() {
    return new MedicalRecord(createPatient());
  }
}
