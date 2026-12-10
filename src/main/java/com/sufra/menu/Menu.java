package main.java.com.sufra.menu;

import com.sufra.menu.MenuItem;
import com.sufra.menu.Category;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The kitchen's menu. Dishes are kept in a map by code, in the order they were added.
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

    public MenuItem find(String code) {
        MenuItem item = items.get(code);
        if (item == null) {
            throw new com.sufra.menu.ItemNotFoundException(code);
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

    public List<MenuItem> itemsIn(Category category) {
        return items.values().stream()
                .filter(item -> item.getCategory() == category)
                .toList();
    }
}