package com.example.hospital.soap;

import static org.mockito.Mockito.when;
import static org.springframework.ws.test.server.ResponseMatchers.clientOrSenderFault;
import static org.springframework.ws.test.server.ResponseMatchers.xpath;
import static org.springframework.ws.test.server.RequestCreators.withPayload;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.test.server.MockWebServiceClient;
import org.springframework.xml.transform.StringSource;

/** Test dell'endpoint SOAP tramite messaggi XML. */
class MedicalRecordEndpointTest {

  private static final String NAMESPACE_URI = "http://example.com/hospital/medical-records";

  private AnnotationConfigApplicationContext applicationContext;
  private MockWebServiceClient client;
  private MedicalRecordSummarySoapService soapService;

  @BeforeEach
  void setUp() {
    applicationContext = new AnnotationConfigApplicationContext(TestConfiguration.class);
    client = MockWebServiceClient.createClient(applicationContext);
    soapService = applicationContext.getBean(MedicalRecordSummarySoapService.class);
  }

  @Test
  void shouldReturnMedicalRecordSummaryForSoapRequest() {
    GetMedicalRecordSummaryResponse response = new GetMedicalRecordSummaryResponse();
    response.setMedicalRecordId(1L);
    when(soapService.findSummary(1L)).thenReturn(response);

    String request =
        """
        <getMedicalRecordSummaryRequest xmlns="http://example.com/hospital/medical-records">
          <medicalRecordId>1</medicalRecordId>
        </getMedicalRecordSummaryRequest>
        """;

    client
        .sendRequest(withPayload(new StringSource(request)))
        .andExpect(
            xpath(
                    "/h:getMedicalRecordSummaryResponse/h:medicalRecordId", Map.of("h", NAMESPACE_URI))
                .evaluatesTo("1"));
  }

  @Test
  void shouldReturnClientFaultWhenMedicalRecordDoesNotExist() {
    when(soapService.findSummary(99L)).thenThrow(new MedicalRecordSoapFaultException(99L));

    String request =
        """
        <getMedicalRecordSummaryRequest xmlns="http://example.com/hospital/medical-records">
          <medicalRecordId>99</medicalRecordId>
        </getMedicalRecordSummaryRequest>
        """;

    client
        .sendRequest(withPayload(new StringSource(request)))
        .andExpect(clientOrSenderFault("The requested medical record does not exist"));
  }

  @Configuration
  @EnableWs
  static class TestConfiguration {

    @Bean
    MedicalRecordSummarySoapService medicalRecordSummarySoapService() {
      return org.mockito.Mockito.mock(MedicalRecordSummarySoapService.class);
    }

    @Bean
    MedicalRecordEndpoint medicalRecordEndpoint(MedicalRecordSummarySoapService soapService) {
      return new MedicalRecordEndpoint(soapService);
    }
  }
}
