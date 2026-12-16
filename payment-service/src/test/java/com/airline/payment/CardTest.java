package com.airline.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.airline.payment.domain.entities.Card;
import com.airline.payment.domain.entities.CardBrand;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CardTest {

    @ParameterizedTest
    @CsvSource({"4242424242424242,VISA", "5555555555554444,MASTERCARD", "378282246310005,AMEX",
            "6011111111111117,OTHER"})
    void detectsBrand(String number, CardBrand expected) {
        assertEquals(expected, Card.brand(number));
    }

    @Test
    void luhnLast4AndTestDecline() {
        assertEquals("4242", Card.last4("4242 4242-4242 4242"));
        assertTrue(Card.luhnValid("4000000000000002"));
        assertFalse(Card.luhnValid("4242424242424241"));
        assertTrue(Card.isTestDecline("4000000000000002"));
        assertFalse(Card.isTestDecline("4242424242424242"));
    }

    @Test
    void cardIsValidUntilTheEndOfItsMonth() {
        YearMonth now = YearMonth.of(2030, 6);
        assertTrue(Card.notExpired("6/2030", now));
        assertFalse(Card.notExpired("5/2030", now));
        assertFalse(Card.notExpired("13/2030", now));
        assertFalse(Card.notExpired("06/30", now));
    }
}
