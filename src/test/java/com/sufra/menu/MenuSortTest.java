package com.sufra.menu;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MenuSortTest {

    @Test
    void cheapestDishComesFirst() {
        Menu menu = new Menu();
        MenuItem molokhia = new MenuItem("MLK-R", "Molokhia with rice", 12_000, Category.MAIN);
        MenuItem sobia = new MenuItem("SOB-1", "Sobia", 3_000, Category.DRINK);
        MenuItem koshary = new MenuItem("KSH-L", "Koshary, large", 8_500, Category.MAIN);
        menu.add(molokhia);
        menu.add(sobia);
        menu.add(koshary);

        assertEquals(List.of(sobia, koshary, molokhia), menu.sortedByPrice());
    }
}
