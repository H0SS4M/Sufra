package com.sufra.menu;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    public MenuItem find(String code) {
        MenuItem item = items.get(code);
        if (item == null) {
            throw new ItemNotFoundException(code);
        }
        return item;
    }

    public boolean contains(String code) {
        return items.containsKey(code);
    }

    public int size() {
        return items.size();
    }

    public List<MenuItem> allItems() {
        return List.copyOf(items.values());
    }

//    public List<MenuItem> itemsIn(Category category) {
//        return items.values().stream()
//                .filter(item -> item.getCategory() == category)
//                .collect(Collectors.toUnmodifiableList());
//    }

    public List<MenuItem> itemsIn(Category category) {
        List<MenuItem> result = new ArrayList<>();
        for (MenuItem item : items.values()) {
            if (item.getCategory() == category) {
                result.add(item);
            }
        }
//        return List.copyOf(result);
        return result;
    }

}
