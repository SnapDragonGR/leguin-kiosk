package org.example;

import java.util.ArrayList;
import java.util.List;

public class cart {
    private final List<Item> cart_items = new ArrayList<>();

    // Add an item to the cart
    public void addItem(Item item) {
        for (Item cartItem : cart_items) {
            if (cartItem.equals(item)) {
                cartItem.setCount(cartItem.getCount() + 1);
                return;
            }
        }
        item.setCount(1);
        cart_items.add(item);
    }

    // Remove an item from the cart
    public void removeItem(Item item) {
        cart_items.remove(item);
    }

    // Get all items in the cart
    public List<Item> getItems() {
        return cart_items;
    }

    // Clear the cart
    public void clear() {
        cart_items.clear();
    }

    // Calculate total price of items
    public int getTotal() {
        int total = 0;
        for (Item item : cart_items) {
            total += item.getPrice() * item.getCount();
        }
        return total;
    }
}