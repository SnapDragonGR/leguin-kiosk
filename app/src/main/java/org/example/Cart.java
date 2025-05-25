package org.example;

import java.util.*;

public class Cart {
	final public List<Item> items = new ArrayList<>();
	private static Cart me = null;

	private Cart() {}

	public static Cart getInstance() {
		if (Cart.me == null)
			Cart.me = new Cart();
		return Cart.me;
	}

	public void add(Item x) {
		for (Item y : this.items) {
			if (y.equals(x)) {
				y.count++;
				return;
			}
		}
		x.count++;
		this.items.add(x);
	}

	public void remove(Item x) {
		for (Item y : this.items) {
			if (y.equals(x)) {
				if (y.count == 1)
					this.items.remove(y);
				else
					y.count--;
				return;
			}
		}
	}

	public int total() {
		return items.stream().mapToInt(x -> x.price * x.count).sum();
	}
}