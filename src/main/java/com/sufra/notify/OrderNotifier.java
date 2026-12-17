package com.sufra.notify;

import com.sufra.common.Phone;
import com.sufra.order.Order;
import com.sufra.order.OrderStatus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Tells customers about their order by SMS:
 * - when it is out for delivery, and when it is delivered (with a thank-you code for the next order)
 * - only customers who agreed to receive messages
 * - one SMS is at most 160 characters, and always ends with how to opt out
 */
public class OrderNotifier {
    public static final int MAX_LENGTH = 160;
    public static final String OPT_OUT = " Reply STOP to opt out.";

    private final SmsSender sms;
    private final Consumer<String> log;
    private final Supplier<String> newCode;
    private final Predicate<Order> shouldNotify;
    private final Map<String, String> codeByOrder = new HashMap<>();

    public OrderNotifier(SmsSender sms, Consumer<String> log, Supplier<String> newCode, Predicate<Order> agreed) {
        this.sms = sms;
        this.log = log;
        this.newCode = newCode;

        Predicate<Order> onTheWay = order -> order.getStatus() == OrderStatus.OUT_FOR_DELIVERY;
        Predicate<Order> delivered = order -> order.getStatus() == OrderStatus.DELIVERED;
        this.shouldNotify = agreed.and(onTheWay).or(delivered);
    }

    public void statusChanged(Order order) {
        if (!shouldNotify.test(order)) {
            return;
        }
        MessageTemplate message = o -> "Sufra: order " + o.getId() + " is " + o.getStatus() + ".";
        if (order.getStatus() == OrderStatus.DELIVERED) {
            message = message.followedBy(" Your code: " + newCode.get() + ".");
            codeByOrder.put(order.getId(), newCode.get());
        }
        message = message.followedBy(" Dishes: " + dishesIn(order) + ".");
        sms.send(order.getCustomer(), message.followedBy(OPT_OUT).atMost(MAX_LENGTH).render(order));

        Function<Phone, String> customerLabel = Phone::value;
        log.accept("SMS sent to " + customerLabel.apply(order.getCustomer()));
    }

    private static String dishesIn(Order order) {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < order.getLineCount(); i++) {
            names.add(order.getLine(i).getItem().getName());
        }
        return String.join(", ", names);
    }

    /** The thank-you code we gave with this order, or null. Checkout will accept it next time. */
    public String codeFor(String orderId) {
        return codeByOrder.get(orderId);
    }
}
