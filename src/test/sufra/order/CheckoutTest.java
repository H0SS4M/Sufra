package test.sufra.order;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.menu.Menu;
import com.sufra.menu.MenuItem;
import com.sufra.order.Order;
import com.sufra.order.Checkout;
import com.sufra.pricing.DeliveryFeeCalculator;
import com.sufra.pricing.PromoEngine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CheckoutTest {

    @Test
    void totalIs30_000AndDeliveryIs0_whenOrderSf1003SubtotalIsExactly300EgpAt9Km() {
        Menu menu = monaMenu();
        Order mona = new Order("SF-1003", new Phone("01234567890"));
        mona.addLine(menu.find("MLK-R"), 1);
        mona.addLine(menu.find("HAW-1"), 1);
        mona.addLine(menu.find("OMA-1"), 1);
        mona.addLine(menu.find("SLD-T"), 1);

     com.sufra.order.Receipt receipt = new Checkout(new DeliveryFeeCalculator(), new PromoEngine())
                .price(mona, 9, "");

        assertEquals(30_000L, receipt.getSubtotal());
        assertEquals(0L, receipt.getDiscount());
        assertEquals(0L, receipt.getDeliveryFee());
        assertEquals(30_000L, receipt.getTotal());
    }

    @Test
    void throwsIllegalStateExceptionWithMessage_whenOrderIsEmpty() {
        Order empty = new Order("SF-1004", new Phone("01012345678"));
        com.sufra.order.Checkout checkout = new com.sufra.order.Checkout(new DeliveryFeeCalculator(), new PromoEngine());

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> checkout.price(empty, 6, null));

        assertEquals("Cannot check out an empty order", thrown.getMessage());
    }

    private static Menu monaMenu() {
        Menu menu = new Menu();
        menu.add(new MenuItem("MLK-R", "Molokhia with rice", 12_000, Category.MAIN));
        menu.add(new MenuItem("HAW-1", "Hawawshi", 9_000, Category.MAIN));
        menu.add(new MenuItem("OMA-1", "Om Ali", 6_500, Category.DESSERT));
        menu.add(new MenuItem("SLD-T", "Tahini salad", 2_500, Category.SIDE));
        return menu;
    }
}
