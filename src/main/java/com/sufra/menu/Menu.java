package com.sufra.menu;

import com.sufra.common.Egp;

import java.util.*;

/**
 * The kitchen's menu. For now it is a fixed-size array searched with a loop.
 * (We will revisit this design when we reach collections.)
 */
public class Menu {
    public static final int CAPACITY = 50;

    private final Map<String, MenuItem> items = new LinkedHashMap<>();

    public void add(MenuItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item is required");
        }
        if (items.size() == CAPACITY) {
            throw new IllegalStateException("Menu is full: " + CAPACITY + " items");
        }
        if (contains(item.getCode())) {
            throw new IllegalArgumentException("Duplicate item code: " + item.getCode());
        }
        items.put(item.getCode(), item);
    }

    public Optional<MenuItem> lookup(String code) {
        return Optional.ofNullable(items.get(code));
    }

    public MenuItem find(String code) {
        return lookup(code).orElseThrow(() -> new ItemNotFoundException(code));
    }

    public String priceOf(String code) {
        return lookup(code)
                .map(item -> item.getName() + ": " + Egp.format(item.getPricePiastres()))
                .orElse(code + " is not on the menu");
    }

    public boolean contains(String code) {
        return items.containsKey(code);
    }

    public int size() {
        return items.size();
    }

    public List<MenuItem> allItems() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }

    public List<MenuItem> itemsIn(Category category) {
        List<MenuItem> result = new ArrayList<>();
        for (MenuItem item : items.values()) {
            if (item.getCategory() == category) {
                result.add(item);
            }
        }
        return Collections.unmodifiableList(result);
    }
}
