package com.example.hospital.examresult;

/** Dati dell'esito di un esame esposti tramite GraphQL. */
public record ExamResultGraphQlResponse(
    Long id, String examType, String result, String performedAt) {}
