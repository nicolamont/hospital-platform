# Hospital Platform API

Backend dimostrativo per la gestione di pazienti, medici, appuntamenti e cartelle cliniche. Il progetto confronta tre modalità di esposizione delle API: REST, SOAP e GraphQL.

## Stack

- Java 21
- Spring Boot 4.1.1 e Maven
- Spring Data JPA e PostgreSQL 18
- Flyway per versionare schema e dati demo
- Spring GraphQL e Spring Web Services
- JUnit, Mockito e JaCoCo

## Avvio locale

Avvia PostgreSQL dalla cartella del progetto:

```powershell
docker compose up -d
```

Il compose crea il database `hospitaldb` sulla porta `5433`, con utente `hospitaluser`. Le credenziali sono impostazioni locali di sviluppo nel file `docker-compose.yaml` e in `src/main/resources/application.properties`; non usarle in ambienti pubblici.

Avvia l’applicazione da IntelliJ oppure con Maven:

```powershell
mvn spring-boot:run
```

All’avvio Flyway applica le migration disponibili in `src/main/resources/db/migration`. La V10 aggiunge dati demo sintetici collegati: pazienti, medici, cartelle, appuntamenti, diagnosi, prescrizioni ed esami. Le migration già applicate non vanno modificate: per cambiamenti successivi aggiungere una nuova versione.

## REST

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

Le risorse REST sono esposte sotto `/api/v1`:

| Risorsa | Percorso |
| --- | --- |
| Pazienti | `/api/v1/patients` |
| Medici | `/api/v1/doctors` |
| Appuntamenti | `/api/v1/appointments` |
| Cartelle cliniche | `/api/v1/medical-records` |
| Diagnosi | `/api/v1/diagnoses` |
| Prescrizioni | `/api/v1/prescriptions` |
| Esiti degli esami | `/api/v1/exam-results` |

I controller documentano le operazioni disponibili. Diagnosi, prescrizioni ed esiti degli esami includono anche la ricerca per ID della cartella; gli appuntamenti supportano l’aggiornamento dello stato con `PATCH /api/v1/appointments/{id}/status`.

## GraphQL

Endpoint HTTP:

```text
POST http://localhost:8080/graphql
```

La query principale recupera una cartella clinica e permette al client di scegliere i campi e le relazioni da includere:

```graphql
query {
  medicalRecord(id: "1") {
    patient {
      firstName
      lastName
    }
    diagnoses {
      description
    }
    prescriptions {
      medication
      dosage
    }
    examResults {
      examType
      result
      performedAt
    }
  }
}
```

Usare l’ID di una cartella clinica esistente. Lo schema è in `src/main/resources/graphql/schema.graphqls`.

## SOAP

Il servizio SOAP restituisce il riepilogo di una cartella clinica:

- endpoint: `http://localhost:8080/ws`
- WSDL: `http://localhost:8080/ws/medical-records.wsdl`
- operazione: `getMedicalRecordSummary`
- namespace: `http://example.com/hospital/medical-records`

Esempio di richiesta XML (sostituire `1` con l’ID della cartella):

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:med="http://example.com/hospital/medical-records">
  <soapenv:Header/>
  <soapenv:Body>
    <med:getMedicalRecordSummaryRequest>
      <med:medicalRecordId>1</med:medicalRecordId>
    </med:getMedicalRecordSummaryRequest>
  </soapenv:Body>
</soapenv:Envelope>
```

## Test e coverage

Con PostgreSQL avviato, esegui l’intera suite e genera il report JaCoCo:

```powershell
mvn clean verify
```

Il report HTML viene generato in `target/site/jacoco/index.html`. Per eseguire una classe specifica:

```powershell
mvn "-Dtest=MedicalRecordGraphQlControllerTest" test
```

## Stato e sviluppi

Il backend include API REST, SOAP e GraphQL, migrazioni Flyway e test unitari/integrativi dei principali flussi. Il frontend è fuori da questo repository/fase e verrà affrontato successivamente. Autenticazione e ruoli non sono ancora implementati; si possono valutare come estensione dopo il frontend.
