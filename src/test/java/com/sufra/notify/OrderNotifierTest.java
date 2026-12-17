package com.sufra.notify;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.menu.MenuItem;
import com.sufra.order.Order;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderNotifierTest {

    private final List<String> messages = new ArrayList<>();
    private final List<String> log = new ArrayList<>();
    private final OrderNotifier notifier =
            new OrderNotifier((to, text) -> messages.add(text), log::add, () -> "THX-1", order -> true);

    @Test
    void tellsTheCustomerTheOrderIsOnTheWay() {
        notifier.statusChanged(onTheWay());

        assertEquals(List.of("Sufra: order SF-1 is OUT_FOR_DELIVERY. Dishes: Koshary. Reply STOP to opt out."),
                messages);
    }

    @Test
    void aDeliveredOrderGetsACodeForNextTime() {
        Order order = onTheWay();
        order.deliver();
        notifier.statusChanged(order);

        assertTrue(messages.get(0).contains("THX-1"));
        assertEquals("THX-1", notifier.codeFor("SF-1"));
    }

    @Test
    void aPlacedOrderSendsNothing() {
        notifier.statusChanged(new Order("SF-2", new Phone("01012345678")));

        assertTrue(messages.isEmpty());
    }

    @Test
    void customersWhoDidNotAgreeGetNothing() {
        OrderNotifier quiet = new OrderNotifier((to, text) -> messages.add(text), log::add, () -> "THX-1", order -> false);
        quiet.statusChanged(onTheWay());

        assertTrue(messages.isEmpty());
    }

    @Test
    void aMessageIsNeverLongerThanOneSms() {
        Order order = onTheWay();
        order.deliver();
        notifier.statusChanged(order);

        assertTrue(messages.get(0).length() <= OrderNotifier.MAX_LENGTH);
    }

    @Test
    void everyMessageIsLogged() {
        notifier.statusChanged(onTheWay());

        assertEquals(1, log.size());
        assertTrue(log.get(0).startsWith("SMS sent to 010"));
    }

    private static Order onTheWay() {
        Order order = new Order("SF-1", new Phone("01012345678"));
        order.addLine(new MenuItem("KSH-L", "Koshary", 8_500, Category.MAIN), 1);
        order.startPreparing();
        order.dispatch();
        return order;
    }
}
