package org.example;

import java.util.ArrayList;
import java.util.List;

public class cart {
    final private List<Item> cart_items = new ArrayList<>();
    //adds item to a list to later be used in cart
      public void addItem(Item item) {
        // Check if item already exists in cart
        for (Item cartItem : cart_items) {
            if (cartItem.equals(item)) {
                cartItem.setCount(cartItem.getCount() + 1);
                return;
            }
        }
        // If not found, add new item with count=1
        item.setCount(1);
        cart_items.add(item);
    }
     public List<Item> getItems() {
        return cart_items; 
    }
}
