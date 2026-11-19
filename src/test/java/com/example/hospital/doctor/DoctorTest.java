package com.example.hospital.doctor;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/** Test unitari dell'entità Doctor e della richiesta di creazione */
class DoctorTest {

  private static Validator validator;
  private static AutoCloseable validatorFactory;

  @BeforeAll
  static void setUpValidator() {
    var factory = Validation.buildDefaultValidatorFactory();
    validator = factory.getValidator();
    validatorFactory = factory;
  }

  @AfterAll
  static void closeValidatorfactory() throws Exception {
    validatorFactory.close();
  }

  @Test
  void shouldUpdateDoctorThroughSetters() {

    Doctor doctor = new Doctor("Filippo Giordano", "Cardiologia", "Cardiologia");

    assertThat(doctor.getId()).isNull();
    assertThat(doctor.getName()).isEqualTo("Filippo Giordano");
    assertThat(doctor.getDepartment()).isEqualTo("Cardiologia");
    assertThat(doctor.getSpecialization()).isEqualTo("Cardiologia");
  }

  @Test
  void shouldCreateDoctorAndExposeValuesThroughSetters() {

    Doctor doctor = new Doctor("Filippo Giordano", "Cardiologia", "Cardiologia");

    doctor.setName("Mario Belli");
    doctor.setDepartment("Chirurgia");
    doctor.setSpecialization("Chirurgia");

    assertThat(doctor.getName()).isEqualTo("Mario Belli");
    assertThat(doctor.getDepartment()).isEqualTo("Chirurgia");
    assertThat(doctor.getSpecialization()).isEqualTo("Chirurgia");
  }

  @Test
  void shouldAcceptValidCreateDoctorRequest() {
    CreateDoctorRequest request = new CreateDoctorRequest("Mario Belli", "Chirurgia", "Chirurgia");

    Set<?> violations = validator.validate(request);

    assertThat(violations).isEmpty();
  }

  @Test
  void shouldRejectCreateDoctorRequestWithInvalidData() {

    CreateDoctorRequest request = new CreateDoctorRequest("", "Chirurgia", "");

    Set<?> violations = validator.validate(request);

    assertThat(violations).hasSize(2);
  }
}
