package org.example.category;

public class MealComponent {
    private String type;
    private int id;
    private String name;
    private int count;

    public MealComponent(String type, int id, String name, int count) {
        this.type = type;
        this.id = id;
        this.name = name;
        this.count = count;
    }

    // Getters and setters
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }

    @Override
    public String toString() {
        return type + ": " + name + " (x" + count + ")";
    }
}
