package com.example.hospital.medicalrecord;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.hospital.diagnosis.DiagnosisResponse;
import com.example.hospital.diagnosis.DiagnosisService;
import com.example.hospital.examresult.ExamResultResponse;
import com.example.hospital.examresult.ExamResultService;
import com.example.hospital.patient.Patient;
import com.example.hospital.patient.PatientService;
import com.example.hospital.prescription.PrescriptionResponse;
import com.example.hospital.prescription.PrescriptionService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.GraphQlTest;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** Test delle query GraphQL per le cartelle cliniche. */
@GraphQlTest(MedicalRecordGraphQlController.class)
class MedicalRecordGraphQlControllerTest {

  @Autowired private GraphQlTester graphQlTester;

  @MockitoBean private MedicalRecordService medicalRecordService;
  @MockitoBean private PatientService patientService;
  @MockitoBean private DiagnosisService diagnosisService;
  @MockitoBean private PrescriptionService prescriptionService;
  @MockitoBean private ExamResultService examResultService;

  @Test
  void shouldReturnOnlyRequestedPatientFields() {
    when(medicalRecordService.findById(1L)).thenReturn(new MedicalRecordResponse(1L, 10L));
    when(patientService.findById(10L))
        .thenReturn(new Patient("Mario", "Rossi", LocalDate.of(1985, 4, 12), "RSSMRA85D12H501X"));

    graphQlTester
        .document(
            """
            query {
              medicalRecord(id: "1") {
                patient {
                  firstName
                  lastName
                }
              }
            }
            """)
        .execute()
        .path("medicalRecord.patient.firstName")
        .entity(String.class)
        .isEqualTo("Mario");

    graphQlTester
        .document(
            """
            query {
              medicalRecord(id: "1") {
                patient { lastName }
              }
            }
            """)
        .execute()
        .path("medicalRecord.patient.lastName")
        .entity(String.class)
        .isEqualTo("Rossi");

    verify(diagnosisService, never()).findByMedicalRecordId(1L);
    verify(prescriptionService, never()).findByMedicalRecordId(1L);
    verify(examResultService, never()).findByMedicalRecordId(1L);
  }

  @Test
  void shouldReturnRequestedMedicalRecordRelations() {
    when(medicalRecordService.findById(1L)).thenReturn(new MedicalRecordResponse(1L, 10L));
    when(diagnosisService.findByMedicalRecordId(1L))
        .thenReturn(List.of(new DiagnosisResponse(20L, 1L, "Ipertensione lieve")));
    when(prescriptionService.findByMedicalRecordId(1L))
        .thenReturn(List.of(new PrescriptionResponse(30L, 1L, "Farmaco demo", "10 mg", "Una al giorno")));
    when(examResultService.findByMedicalRecordId(1L))
        .thenReturn(
            List.of(
                new ExamResultResponse(
                    40L, 1L, "Esame del sangue", "Valori nella norma", LocalDate.of(2026, 9, 25))));

    graphQlTester
        .document(
            """
            query {
              medicalRecord(id: "1") {
                diagnoses { description }
                prescriptions { medication dosage }
                examResults { examType performedAt }
              }
            }
            """)
        .execute()
        .path("medicalRecord.diagnoses[0].description")
        .entity(String.class)
        .isEqualTo("Ipertensione lieve");

    verify(diagnosisService).findByMedicalRecordId(1L);
    verify(prescriptionService).findByMedicalRecordId(1L);
    verify(examResultService).findByMedicalRecordId(1L);
  }
}
