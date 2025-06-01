package org.example;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Item {
	public int price, stock, count;
	public String ID, dietRestriction;
	private String name, description, swedishName, swedishDescription, category;
	private static final Modify modifySystem = Modify.getInstance();
	
	public Item(
		String ID,
		String name,
		String swedishName,
		String description,
		String swedishDescription,
		int price,
		String dietRestriction,
		int stock,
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
	// same as the one above I just dont know all the places where its used so i wont touch it
	 public static List<Item> loadModifyOptions(List<String> options) {
        List<Item> allModifyItems = new ArrayList<>();
        DatabaseManager db = new DatabaseManager();

        for (String table : options) {
            List<Item> tableItems = db.loadObjects(table);
            allModifyItems.addAll(tableItems);
        }

        return allModifyItems;
    }

	public boolean hasPicture() {
		String imagePath = "/images/" + this.name.toLowerCase().replace(" ", "-") + ".png";
		return getClass().getResource(imagePath) != null;
	}

	public static int compare(Item x, Item y) {
		return Collator
			.getInstance(Babel.locale())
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
	public String getEnglishDescription() {
		return this.description;
	}
	public String getSwedishDescription() {
		return this.swedishDescription;
	}

	public String getCategory() {return this.category;}
	 
    
    // gets the ingredients assosciated with meal or burger
    public List<Item> getComponents() {
        Map<Item, Integer> burgerComponents = modifySystem.getBurgerStructures().get(this);
        if (burgerComponents != null) {
            return new ArrayList<>(burgerComponents.keySet());
        }
        
        Map<Item, Integer> modifiedComponents = modifySystem.getModifiedItems().get(this);
        if (modifiedComponents != null) {
            return new ArrayList<>(modifiedComponents.keySet());
        }
        
        return Collections.emptyList();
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