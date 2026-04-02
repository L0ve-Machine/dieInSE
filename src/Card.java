public class Card {
    private String name;
    private int type;
    private int id;

    public Card(String name, int type, int id) {
        this.name = name;
        this.type = type;
        this.id = id;
    }

    public boolean equals(Card card) {
        return this.type == card.type && this.id == card.id;
    }

    public String getName() {
        return name;
    }

    public int getType() {
        return type;
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return name;
    }
}
