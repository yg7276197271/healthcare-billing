package com.healthcare.billing.domain.validation;

/**
 * An NPI is 10 digits and the last one is a check digit (Luhn algorithm).
 * For NPIs the Luhn check is run with the prefix 80840 in front of the number.
 */
public final class NpiValidator {

    private static final String PREFIX = "80840";

    private NpiValidator() {
    }

    public static boolean isValid(String npi) {
        if (npi == null || !npi.matches("\\d{10}")) {
            return false;
        }
        return passesLuhn(PREFIX + npi);
    }

    private static boolean passesLuhn(String digits) {
        int sum = 0;
        boolean doubleIt = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int digit = digits.charAt(i) - '0';
            if (doubleIt) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            doubleIt = !doubleIt;
        }
        return sum % 10 == 0;
    }
}
