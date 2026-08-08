package com.smartbank.service;

import com.smartbank.interfaces.InterestBearing;
import com.smartbank.model.Account;

import java.util.Collection;

/**
 * Service dedicated to calculating and projecting interest earnings.
 * Demonstrates Polymorphism by operating solely through the 'InterestBearing' interface.
 */
public class InterestCalculator {

    /**
     * Calculates projected interest for any InterestBearing account.
     */
    public static double computeProjectedInterest(InterestBearing account) {
        if (account == null) return 0.0;
        return account.calculateInterest();
    }

    /**
     * Accrues and applies interest across all eligible accounts in a collection.
     */
    public static double processBatchInterest(Collection<Account> accounts) {
        double totalCredited = 0.0;
        if (accounts == null) return totalCredited;

        for (Account account : accounts) {
            // Polymorphic type check & safe cast to interface
            if (account instanceof InterestBearing interestBearingAccount) {
                totalCredited += interestBearingAccount.applyInterest();
            }
        }
        return totalCredited;
    }
}
