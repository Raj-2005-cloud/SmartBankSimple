package com.smartbank.interfaces;

/**
 * Interface contract for generating structured textual bank reports.
 */
public interface Reportable {
    String generateAccountSummary();
    String generateStatement();
}
