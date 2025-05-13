package org.example;

import java.util.ArrayList;
import java.util.List;

public class cart {
    final private List<Item> cart_items = new ArrayList<>();
    
      public void addItem(Item item) {
        // Check if item already exists in cart
        for (Item cartItem : cart_items) {
            if (cartItem.getID().equals(item.getID())) {
                cartItem.setCount(cartItem.getCount() + 1);
                return;
            }
        }
        // If not found, add new item with count=1
        item.setCount(1);
        cart_items.add(item);
    }
     public List<Item> getItems() {
        return new ArrayList<>(cart_items); 
    }
}
