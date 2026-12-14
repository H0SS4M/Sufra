package com.sufra.menu;

import java.util.*;

/**
 * The kitchen's menu. For now it is a fixed-size array searched with a loop.
 * (We will revisit this design when we reach collections.)
 */
public class Menu {
    public static final int CAPACITY = 50;

    //private final MenuItem[] items = new MenuItem[CAPACITY];
    private final Map<String, MenuItem> items= new LinkedHashMap<String, MenuItem>() {};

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
        MenuItem item =items.get(code);
        if(item==null){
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

    public List<MenuItem> allItems(){
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }

    public List<MenuItem> itemsIn(Category category){
        List<MenuItem> result=new ArrayList<>();
        for (MenuItem item : items.values()) {
            if (item.getCategory() == category) {
                result.add(item);
            }
        }
        return Collections.unmodifiableList(result);
    }

    /** The menu from the cheapest dish to the most expensive one. */
    public List<MenuItem> sortedByPrice() {
        Set<MenuItem> sorted = new TreeSet<>(Comparator.comparingLong(MenuItem::getPricePiastres));
        sorted.addAll(items.values());
        return List.copyOf(sorted);
    }
}
