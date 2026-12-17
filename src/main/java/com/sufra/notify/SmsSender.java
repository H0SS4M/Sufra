package com.sufra.notify;

import com.sufra.common.Phone;

/** Sends one SMS. The real provider comes later; tests pass a lambda. */
@FunctionalInterface
public interface SmsSender {
    void send(Phone to, String text);
}
