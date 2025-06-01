package org.example;

import java.text.Collator;
import java.util.*;

public class Item {
	public int price, stock;
	public String id, dietRestriction, category;
	private String name, description, swedishName, swedishDescription;

	public Item(
		String id,
		String name,
		String swedishName,
		String description,
		String swedishDescription,
		int price,
		String dietRestriction,
		int stock,
		String category
	) {
		this.id                 = id;
		this.name               = name;
		this.swedishName        = swedishName;
		this.description        = description;
		this.swedishDescription = swedishDescription;
		this.price              = price;
		this.dietRestriction    = dietRestriction;
		this.stock              = stock;
		this.category           = category;
	}

	public static List<Item> loadItems() {
		List<String> tables = new ArrayList<>(Arrays.asList(
			"burger", "drink", "fries", "meal", "nugget", "sauce"));
		List<Item> allItems = new ArrayList<>();
		DatabaseManager db = new DatabaseManager();

		for (String table : tables) {
			List<Item> tableItems = db.loadObjects(table);
			allItems.addAll(tableItems);
		}

		return allItems;
	}

	public boolean hasPicture() {
		String imagePath = "/images/" + this.name.toLowerCase().replace(" ", "-") + ".png";
		return getClass().getResource(imagePath) != null;
	}

	public static int compare(Item x, Item y) {
		return Collator
			.getInstance(Babel.language().locale())
			.compare(x.getName(), y.getName());
	}

	// #regionregion set-get

	public String getName() {
		return Babel.language() == Babel.Language.EN
			? this.name : this.swedishName;
	}

	public String getEnglishName() {
		return this.name;
	}

	public String getSwedishName() {
		return this.swedishName;
	}

	public String getDescription() {
		return Babel.language() == Babel.Language.EN
			? this.description : this.swedishDescription;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || this.getClass() != o.getClass())
			return false;
		Item that = (Item)o;
		return this.id.equals(that.id) && this.category.equals(that.category);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.id, this.name);
	}

	@Override
	public String toString() {
		return this.name;
	}
}