package com.sufra.payment;

import com.sufra.common.Phone;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentExtraTest {

    @Test
    void walletRejectsNullPhone() {
        assertThrows(IllegalArgumentException.class, () -> new Wallet(null));
    }

    @Test
    void walletFeeIsExactlyTwoHundredPiastres() {
        Payment wallet = new Wallet(new Phone("01012345678"));

        assertEquals(200, PaymentDesk.feeFor(wallet, 17_500));
    }

    @Test
    void cardRecordStoresAndComparesItsLastFourDigits() {
        Card first = new Card("4242");
        Card second = new Card("4242");

        assertEquals("4242", first.last4());
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}