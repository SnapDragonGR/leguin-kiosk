package org.example;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class Item {
    public int price, stock, count;
    public String ID, dietRestriction;
	private String name, description, swedishName, swedishDescription, tableName;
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
		String tableName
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
		this.tableName			= tableName;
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

	// checks whether item has picture
	public boolean hasPicture() {
		return getClass().getResource("/images/" + this.name + ".png") != null;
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

	public String getTableName() {return tableName;}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || this.getClass() != o.getClass())
			return false;
		return this.ID.equals(((Item)o).ID);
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