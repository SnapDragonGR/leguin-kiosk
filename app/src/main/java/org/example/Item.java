package org.example;

import java.util.*;

import org.example.Babel;

public class Item {
    public int price, stock, count;
    public String ID, dietRestriction;
	private String name, description, swedishName, swedishDescription, category;
	private final Babel b = Babel.getInstance();

    public Item(
		String ID,
		String name,
		String swedishName,
		String description,
        String swedishDescription,
		int price,
		String dietRestriction,
        int stock,
		int count,
		String category
	) {
        this.ID                 = ID;
        this.name               = name;
        this.swedishName        = swedishName;
        this.description        = description;
        this.swedishDescription = swedishDescription;
        this.price              = price;
        this.dietRestriction    = dietRestriction;
        this.stock              = stock;
        this.count              = count;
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

    // #regionregion set-get

    public String getName() {
		return b.getLanguage() == Babel.Language.EN
			? this.name : this.swedishName;
    }

	public String getEnglishName() {
		return this.name;
	}

    public String getDescription() {
		return b.getLanguage() == Babel.Language.EN
			? this.description : this.swedishDescription;
    }

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || this.getClass() != o.getClass())
			return false;
		Item that = (Item)o;
		return this.ID.equals(that.ID) && this.category.equals(that.category);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.ID, this.name);
	}

	@Override
	public String toString() {
		return this.name;
	}
}