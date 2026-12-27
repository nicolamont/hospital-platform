package com.example.hospital.diagnosis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.hospital.medicalrecord.MedicalRecord;
import com.example.hospital.medicalrecord.MedicalRecordNotFoundException;
import com.example.hospital.medicalrecord.MedicalRecordRepository;
import com.example.hospital.patient.Patient;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Test della logica applicativa relativa alle diagnosi. */
@ExtendWith(MockitoExtension.class)
class DiagnosisServiceTest {

  @Mock private DiagnosisRepository diagnosisRepository;
  @Mock private MedicalRecordRepository medicalRecordRepository;

  @InjectMocks private DiagnosisService diagnosisService;

  @Test
  void shouldFindAllDiagnoses() {
    Diagnosis diagnosis = createDiagnosis();
    when(diagnosisRepository.findAll()).thenReturn(List.of(diagnosis));

    List<DiagnosisResponse> result = diagnosisService.findAll();

    assertThat(result).hasSize(1);
    assertThat(result.getFirst().description()).isEqualTo("Ipertensione arteriosa lieve");
  }

  @Test
  void shouldFindDiagnosesByMedicalRecordId() {
    when(diagnosisRepository.findByMedicalRecordId(1L)).thenReturn(List.of(createDiagnosis()));

    List<DiagnosisResponse> result = diagnosisService.findByMedicalRecordId(1L);

    assertThat(result).hasSize(1);
    assertThat(result.getFirst().description()).isEqualTo("Ipertensione arteriosa lieve");
  }

  @Test
  void shouldFindDiagnosisById() {
    when(diagnosisRepository.findById(1L)).thenReturn(Optional.of(createDiagnosis()));

    DiagnosisResponse result = diagnosisService.findById(1L);

    assertThat(result.description()).isEqualTo("Ipertensione arteriosa lieve");
  }

  @Test
  void shouldThrowWhenDiagnosisDoesNotExist() {
    when(diagnosisRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> diagnosisService.findById(99L))
        .isInstanceOf(DiagnosisNotFoundException.class);
  }

  @Test
  void shouldCreateDiagnosis() {
    CreateDiagnosisRequest request = new CreateDiagnosisRequest(1L, "Nuova diagnosi");
    when(medicalRecordRepository.findById(1L)).thenReturn(Optional.of(createMedicalRecord()));
    when(diagnosisRepository.save(any(Diagnosis.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    DiagnosisResponse result = diagnosisService.create(request);

    assertThat(result.description()).isEqualTo("Nuova diagnosi");
    verify(diagnosisRepository).save(any(Diagnosis.class));
  }

  @Test
  void shouldThrowWhenMedicalRecordDoesNotExistDuringCreation() {
    when(medicalRecordRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(
            () -> diagnosisService.create(new CreateDiagnosisRequest(99L, "Diagnosi")))
        .isInstanceOf(MedicalRecordNotFoundException.class);
  }

  @Test
  void shouldUpdateDiagnosis() {
    Diagnosis diagnosis = createDiagnosis();
    when(diagnosisRepository.findById(1L)).thenReturn(Optional.of(diagnosis));
    when(medicalRecordRepository.findById(1L)).thenReturn(Optional.of(createMedicalRecord()));
    when(diagnosisRepository.save(any(Diagnosis.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    DiagnosisResponse result =
        diagnosisService.update(1L, new CreateDiagnosisRequest(1L, "Diagnosi aggiornata"));

    assertThat(result.description()).isEqualTo("Diagnosi aggiornata");
  }

  @Test
  void shouldDeleteDiagnosis() {
    Diagnosis diagnosis = createDiagnosis();
    when(diagnosisRepository.findById(1L)).thenReturn(Optional.of(diagnosis));

    diagnosisService.delete(1L);

    verify(diagnosisRepository).delete(diagnosis);
  }

  private Diagnosis createDiagnosis() {
    return new Diagnosis(createMedicalRecord(), "Ipertensione arteriosa lieve");
  }

  private MedicalRecord createMedicalRecord() {
    Patient patient =
        new Patient("Mario", "Rossi", LocalDate.of(1985, 4, 12), "RSSMRA85D12H501X");
    return new MedicalRecord(patient);
  }
}
