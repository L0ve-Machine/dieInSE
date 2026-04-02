import java.util.ArrayList;

public class Hand {
    private ArrayList<Card> contents;

    public Hand(Card[] cards) {
        contents = new ArrayList<>();
        for (Card card : cards) {
            contents.add(card);
        }
    }

    public Hand() {
        contents = new ArrayList<>();
    }

    public void addCard(Card card) {
        contents.add(card);
    }

    public Card[] hasCards(Card[] cards) {
        ArrayList<Card> matched = new ArrayList<>();
        for (Card target : cards) {
            for (Card held : contents) {
                if (held.equals(target)) {
                    matched.add(held);
                    break;
                }
            }
        }
        return matched.toArray(new Card[0]);
    }

    public boolean hasAllCards(Card[] cards) {
        for (Card target : cards) {
            boolean found = false;
            for (Card held : contents) {
                if (held.equals(target)) {
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return true;
    }

    public ArrayList<Card> getContents() {
        return contents;
    }

    public int size() {
        return contents.size();
    }
}
