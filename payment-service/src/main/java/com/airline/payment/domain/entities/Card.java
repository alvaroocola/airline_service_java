package com.airline.payment.domain.entities;

import com.airline.payment.domain.constants.PaymentConstants;
import java.time.YearMonth;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reglas de la tarjeta. Métodos estáticos puros: fáciles de probar. */
public final class Card {

    private static final Pattern EXPIRY = Pattern.compile("^(\\d{1,2})/(\\d{4})$");

    private Card() {
    }

    public static String normalize(String number) {
        return number == null ? "" : number.replaceAll("[\\s-]", "");
    }

    public static String last4(String number) {
        String pan = normalize(number);
        return pan.length() <= 4 ? pan : pan.substring(pan.length() - 4);
    }

    public static CardBrand brand(String number) {
        String pan = normalize(number);
        if (pan.startsWith("4")) {
            return CardBrand.VISA;
        }
        if (pan.matches("^(5[1-5]|2[2-7]).*")) {
            return CardBrand.MASTERCARD;
        }
        return pan.matches("^3[47].*") ? CardBrand.AMEX : CardBrand.OTHER;
    }

    /** Algoritmo de Luhn: detecta números mal escritos. */
    public static boolean luhnValid(String number) {
        String pan = normalize(number);
        if (!pan.matches("\\d{12,19}")) {
            return false;
        }
        int sum = 0;
        boolean doubleIt = false;
        for (int i = pan.length() - 1; i >= 0; i--) {
            int digit = pan.charAt(i) - '0';
            if (doubleIt) {
                digit = digit * 2 > 9 ? digit * 2 - 9 : digit * 2;
            }
            sum += digit;
            doubleIt = !doubleIt;
        }
        return sum % 10 == 0;
    }

    /** `M/YYYY`: válida hasta el último día del mes indicado. */
    public static boolean notExpired(String expiry, YearMonth now) {
        Matcher match = EXPIRY.matcher(expiry == null ? "" : expiry);
        if (!match.matches()) {
            return false;
        }
        int month = Integer.parseInt(match.group(1));
        if (month < 1 || month > 12) {
            return false;
        }
        return !YearMonth.of(Integer.parseInt(match.group(2)), month).isBefore(now);
    }

    public static boolean isTestDecline(String number) {
        String pan = normalize(number);
        return !pan.matches("\\d{12,19}") || pan.endsWith(PaymentConstants.DECLINED_TEST_CARD_SUFFIX);
    }
}
