package com.smartbank.interfaces;

/**
 * Interface implemented by accounts capable of earning interest.
 * Demonstrates Interface Segregation & Polymorphic behavior.
 */
public interface InterestBearing {
    double getAnnualInterestRate();
    void setAnnualInterestRate(double rate);
    double calculateInterest();
    double applyInterest();
}
