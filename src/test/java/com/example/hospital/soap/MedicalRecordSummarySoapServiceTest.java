package com.example.hospital.soap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.example.hospital.diagnosis.Diagnosis;
import com.example.hospital.diagnosis.DiagnosisRepository;
import com.example.hospital.examresult.ExamResult;
import com.example.hospital.examresult.ExamResultRepository;
import com.example.hospital.medicalrecord.MedicalRecord;
import com.example.hospital.medicalrecord.MedicalRecordRepository;
import com.example.hospital.patient.Patient;
import com.example.hospital.prescription.Prescription;
import com.example.hospital.prescription.PrescriptionRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Test del servizio che compone il riepilogo SOAP. */
@ExtendWith(MockitoExtension.class)
class MedicalRecordSummarySoapServiceTest {

  @Mock private MedicalRecordRepository medicalRecordRepository;
  @Mock private DiagnosisRepository diagnosisRepository;
  @Mock private PrescriptionRepository prescriptionRepository;
  @Mock private ExamResultRepository examResultRepository;

  @InjectMocks private MedicalRecordSummarySoapService service;

  @Test
  void shouldBuildMedicalRecordSummary() {
    Patient patient =
        new Patient("Mario", "Rossi", LocalDate.of(1985, 4, 12), "RSSMRA85D12H501X");
    MedicalRecord medicalRecord = new MedicalRecord(patient);
    Diagnosis diagnosis = new Diagnosis(medicalRecord, "Ipertensione arteriosa lieve");
    Prescription prescription =
        new Prescription(
            medicalRecord,
            "Farmaco demo",
            "10 mg",
            "Assumere una compressa al giorno dopo colazione");
    ExamResult examResult =
        new ExamResult(
            medicalRecord,
            "Esame del sangue",
            "Valori nella norma",
            LocalDate.of(2026, 9, 25));

    when(medicalRecordRepository.findById(1L)).thenReturn(Optional.of(medicalRecord));
    when(diagnosisRepository.findByMedicalRecordId(1L)).thenReturn(List.of(diagnosis));
    when(prescriptionRepository.findByMedicalRecordId(1L)).thenReturn(List.of(prescription));
    when(examResultRepository.findByMedicalRecordId(1L)).thenReturn(List.of(examResult));

    GetMedicalRecordSummaryResponse response = service.findSummary(1L);

    assertThat(response.getMedicalRecordId()).isEqualTo(medicalRecord.getId());
    assertThat(response.getPatient().getFirstName()).isEqualTo("Mario");
    assertThat(response.getPatient().getLastName()).isEqualTo("Rossi");
    assertThat(response.getPatient().getBirthDate()).isEqualTo("1985-04-12");
    assertThat(response.getPatient().getTaxCode()).isEqualTo("RSSMRA85D12H501X");
    assertThat(response.getDiagnoses()).hasSize(1);
    assertThat(response.getDiagnoses().getFirst().getDescription())
        .isEqualTo("Ipertensione arteriosa lieve");
    assertThat(response.getPrescriptions()).hasSize(1);
    assertThat(response.getPrescriptions().getFirst().getMedication()).isEqualTo("Farmaco demo");
    assertThat(response.getPrescriptions().getFirst().getDosage()).isEqualTo("10 mg");
    assertThat(response.getPrescriptions().getFirst().getInstructions())
        .isEqualTo("Assumere una compressa al giorno dopo colazione");
    assertThat(response.getExamResults()).hasSize(1);
    assertThat(response.getExamResults().getFirst().getExamType()).isEqualTo("Esame del sangue");
    assertThat(response.getExamResults().getFirst().getResult()).isEqualTo("Valori nella norma");
    assertThat(response.getExamResults().getFirst().getPerformedAt()).isEqualTo("2026-09-25");
  }

  @Test
  void shouldThrowSoapFaultExceptionWhenMedicalRecordDoesNotExist() {
    when(medicalRecordRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.findSummary(99L))
        .isInstanceOf(MedicalRecordSoapFaultException.class)
        .hasMessage("Medical record with id 99 not found");
  }
}
