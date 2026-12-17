package com.sufra.notify;

import com.sufra.order.Order;

/** Turns an order into the text of an SMS. */
public interface MessageTemplate {

    String render(Order order);

    /** The same message with more text at the end. */
    default MessageTemplate followedBy(String text) {
        return order -> render(order) + text;
    }

    /** The same message, cut to the given length. */
    default MessageTemplate atMost(int maxLength) {
        return order -> {
            String message = render(order);
            return message.length() <= maxLength ? message : message.substring(0, maxLength);
        };
    }
}
