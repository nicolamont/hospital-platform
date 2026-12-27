package com.example.hospital.medicalrecord;

import com.example.hospital.diagnosis.DiagnosisResponse;
import com.example.hospital.diagnosis.DiagnosisService;
import com.example.hospital.examresult.ExamResultGraphQlResponse;
import com.example.hospital.examresult.ExamResultService;
import com.example.hospital.patient.Patient;
import com.example.hospital.patient.PatientService;
import com.example.hospital.prescription.PrescriptionResponse;
import com.example.hospital.prescription.PrescriptionService;
import java.util.List;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

/** Risolve le query GraphQL per una cartella clinica e i suoi dati collegati. */
@Controller
public class MedicalRecordGraphQlController {

  private final MedicalRecordService medicalRecordService;
  private final PatientService patientService;
  private final DiagnosisService diagnosisService;
  private final PrescriptionService prescriptionService;
  private final ExamResultService examResultService;

  public MedicalRecordGraphQlController(
      MedicalRecordService medicalRecordService,
      PatientService patientService,
      DiagnosisService diagnosisService,
      PrescriptionService prescriptionService,
      ExamResultService examResultService) {
    this.medicalRecordService = medicalRecordService;
    this.patientService = patientService;
    this.diagnosisService = diagnosisService;
    this.prescriptionService = prescriptionService;
    this.examResultService = examResultService;
  }

  /** Cerca la cartella clinica tramite identificativo. */
  @QueryMapping
  public MedicalRecordResponse medicalRecord(@Argument String id) {
    return medicalRecordService.findById(Long.valueOf(id));
  }

  /** Risolve il paziente collegato alla cartella richiesta. */
  @SchemaMapping(typeName = "MedicalRecord", field = "patient")
  public Patient patient(MedicalRecordResponse medicalRecord) {
    return patientService.findById(medicalRecord.patientId());
  }

  /** Risolve le diagnosi collegate alla cartella richiesta. */
  @SchemaMapping(typeName = "MedicalRecord", field = "diagnoses")
  public List<DiagnosisResponse> diagnoses(MedicalRecordResponse medicalRecord) {
    return diagnosisService.findByMedicalRecordId(medicalRecord.id());
  }

  /** Risolve le prescrizioni collegate alla cartella richiesta. */
  @SchemaMapping(typeName = "MedicalRecord", field = "prescriptions")
  public List<PrescriptionResponse> prescriptions(MedicalRecordResponse medicalRecord) {
    return prescriptionService.findByMedicalRecordId(medicalRecord.id());
  }

  /** Risolve gli esiti degli esami collegati alla cartella richiesta. */
  @SchemaMapping(typeName = "MedicalRecord", field = "examResults")
  public List<ExamResultGraphQlResponse> examResults(MedicalRecordResponse medicalRecord) {
    return examResultService.findByMedicalRecordId(medicalRecord.id()).stream()
        .map(
            examResult ->
                new ExamResultGraphQlResponse(
                    examResult.id(),
                    examResult.examType(),
                    examResult.result(),
                    examResult.performedAt().toString()))
        .toList();
  }
}
