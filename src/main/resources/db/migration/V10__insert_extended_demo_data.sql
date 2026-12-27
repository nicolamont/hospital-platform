-- Dataset sintetico per prove manuali REST, GraphQL e frontend.
-- I codici fiscali sono identificativi fittizi, non codici validi di persone reali.

INSERT INTO patients (first_name, last_name, birth_date, tax_code)
SELECT
    first_names[((n * 7 - 1) % array_length(first_names, 1)) + 1],
    last_names[((n * 11 - 1) % array_length(last_names, 1)) + 1],
    DATE '1945-01-01' + ((n * 137) % 23000),
    'DEMO' || lpad(n::text, 12, '0')
FROM generate_series(1, 100) AS series(n)
CROSS JOIN (VALUES (
    ARRAY[
        'Alessandro', 'Andrea', 'Anna', 'Beatrice', 'Carlo',
        'Chiara', 'Davide', 'Elena', 'Federico', 'Francesca',
        'Giorgio', 'Giulia', 'Luca', 'Marco', 'Martina',
        'Matteo', 'Paola', 'Riccardo', 'Sara', 'Valentina'
    ],
    ARRAY[
        'Bianchi', 'Bruno', 'Colombo', 'Conti', 'Costa',
        'De Luca', 'Esposito', 'Ferrari', 'Fontana', 'Gallo',
        'Giordano', 'Greco', 'Leone', 'Mancini', 'Marino',
        'Moretti', 'Ricci', 'Rizzo', 'Romano', 'Russo'
    ]
)) AS names(first_names, last_names);

INSERT INTO doctors (name, specialization, department)
SELECT
    'Dott. ' || doctor_names[((n - 1) % array_length(doctor_names, 1)) + 1]
        || ' Demo ' || lpad(n::text, 2, '0'),
    specializations[((n - 1) % array_length(specializations, 1)) + 1],
    departments[((n - 1) % array_length(departments, 1)) + 1]
FROM generate_series(1, 10) AS series(n)
CROSS JOIN (VALUES (
    ARRAY[
        'Giovanni Neri', 'Laura Gatti', 'Paolo Ferri', 'Silvia Rinaldi',
        'Marta De Santis', 'Enrico Villa', 'Claudia Martini', 'Fabio Serra',
        'Irene Lombardi', 'Stefano Parisi'
    ],
    ARRAY[
        'Cardiologia', 'Medicina interna', 'Ortopedia', 'Pediatria',
        'Neurologia', 'Dermatologia', 'Oculistica', 'Radiologia',
        'Pneumologia', 'Endocrinologia'
    ],
    ARRAY[
        'Medicina', 'Ambulatorio', 'Chirurgia', 'Pediatria', 'Diagnostica'
    ]
)) AS data(doctor_names, specializations, departments);

INSERT INTO medical_records (patient_id)
SELECT p.id
FROM patients p
WHERE p.tax_code LIKE 'DEMO%';

INSERT INTO appointments (patient_id, doctor_id, appointment_date_time, status)
SELECT
    p.id,
    d.id,
    TIMESTAMP '2026-01-05 08:00:00' + (n * INTERVAL '3 hours'),
    (ARRAY['REQUESTED', 'CONFIRMED', 'COMPLETED', 'CANCELLED'])[((n - 1) % 4) + 1]
FROM generate_series(1, 200) AS series(n)
JOIN patients p
    ON p.tax_code = 'DEMO' || lpad((((n - 1) % 100) + 1)::text, 12, '0')
JOIN doctors d
    ON d.name = 'Dott. '
        || (ARRAY[
            'Giovanni Neri', 'Laura Gatti', 'Paolo Ferri', 'Silvia Rinaldi',
            'Marta De Santis', 'Enrico Villa', 'Claudia Martini', 'Fabio Serra',
            'Irene Lombardi', 'Stefano Parisi'
        ])[(((n - 1) % 10)) + 1]
        || ' Demo ' || lpad((((n - 1) % 10) + 1)::text, 2, '0');

INSERT INTO diagnoses (medical_record_id, description)
SELECT
    mr.id,
    (ARRAY[
        'Ipertensione arteriosa lieve', 'Diabete mellito di tipo 2',
        'Rinite allergica stagionale', 'Lombalgia aspecifica',
        'Dislipidemia', 'Gastrite non erosiva',
        'Emicrania senza aura', 'Asma bronchiale lieve',
        'Artrosi del ginocchio', 'Ipotiroidismo subclinico'
    ])[(((n - 1) % 10) + 1)]
FROM generate_series(1, 200) AS series(n)
JOIN medical_records mr
    ON mr.patient_id = (
        SELECT p.id
        FROM patients p
        WHERE p.tax_code = 'DEMO' || lpad((((n - 1) % 100) + 1)::text, 12, '0')
    );

INSERT INTO prescriptions (medical_record_id, medication, dosage, instructions)
SELECT
    mr.id,
    (ARRAY[
        'Paracetamolo', 'Ibuprofene', 'Amoxicillina', 'Loratadina',
        'Metformina', 'Omeprazolo', 'Atorvastatina', 'Vitamina D',
        'Salbutamolo', 'Levotiroxina'
    ])[(((n - 1) % 10) + 1)],
    (ARRAY['500 mg', '10 mg', '1 compressa', '20 mg', '1000 UI'])[((n - 1) % 5) + 1],
    (ARRAY[
        'Assumere al bisogno dopo i pasti',
        'Assumere una volta al giorno al mattino',
        'Assumere ogni 12 ore per 5 giorni',
        'Assumere una compressa dopo colazione',
        'Seguire le indicazioni del medico curante'
    ])[(((n - 1) % 5) + 1)]
FROM generate_series(1, 150) AS series(n)
JOIN medical_records mr
    ON mr.patient_id = (
        SELECT p.id
        FROM patients p
        WHERE p.tax_code = 'DEMO' || lpad((((n - 1) % 100) + 1)::text, 12, '0')
    );

INSERT INTO exam_results (medical_record_id, exam_type, result, performed_at)
SELECT
    mr.id,
    (ARRAY[
        'Emocromo completo', 'Glicemia', 'Profilo lipidico',
        'Elettrocardiogramma', 'Esame urine', 'Radiografia torace',
        'Ecografia addominale', 'TSH', 'Creatinina', 'PCR'
    ])[(((n - 1) % 10) + 1)],
    (ARRAY[
        'Valori nella norma', 'Valore lievemente superiore ai limiti',
        'Controllo consigliato tra tre mesi', 'Esame completato senza rilievi',
        'Risultato da valutare con il medico curante'
    ])[(((n - 1) % 5) + 1)],
    DATE '2025-01-01' + ((n * 13) % 730)
FROM generate_series(1, 150) AS series(n)
JOIN medical_records mr
    ON mr.patient_id = (
        SELECT p.id
        FROM patients p
        WHERE p.tax_code = 'DEMO' || lpad((((n - 1) % 100) + 1)::text, 12, '0')
    );
