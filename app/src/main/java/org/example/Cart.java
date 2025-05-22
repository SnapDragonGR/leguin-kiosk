package org.example;

import java.util.*;

public class Cart {
	final private List<Item> items = new ArrayList<>();
	private static Cart me = null;

	public void addItem(Item x) {
		for (Item y : this.items) {
			if (y.equals(x)) {
				y.count++;
				return;
			}
		}
		x.count++;
		this.items.add(x);
	}

	private Cart() {}

	public static Cart getInstance() {
		if (Cart.me == null)
			Cart.me = new Cart();
		return Cart.me;
	}

	public List<Item> getItems() {
		return this.items;
	}

	public int getTotal() {
		return items.stream().mapToInt(x -> x.price * x.count).sum();
	}

	public void clear() {
		this.items.clear();
	}
}