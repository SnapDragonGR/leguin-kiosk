package org.example;

import java.util.*;

public class Cart {
	final public Map<Item, Integer> items = new HashMap<>();
	private static Cart me = null;

	private Cart() {}

	public static Cart getInstance() {
		if (Cart.me == null)
			Cart.me = new Cart();
		return Cart.me;
	}

	public void add(Item x) {
		items.put(x, items.containsKey(x) ? items.get(x) + 1 : 1);
	}

	public void remove(Item x) {
		int n = items.get(x) - 1;
		items.put(x, n < 0 ? 0 : n);
	}

	public int count(Item x) {
		if (items.containsKey(x))
			return items.get(x);
		return 0;
	}

	public boolean emptyp() {
		int n = items.entrySet()
			.stream()
			.mapToInt(Map.Entry::getValue)
			.sum();
		return n == 0;
	}

	public int total() {
		return items.entrySet()
			.stream()
			.mapToInt(x -> x.getKey().price * x.getValue())
			.sum();
	}

	public int total(Item x) {
		if (!items.containsKey(x))
			return 0;
		return x.price * items.get(x);
	}
}