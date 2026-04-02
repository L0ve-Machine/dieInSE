import java.io.File;
import java.util.Random;
import java.util.Scanner;

public class Deck {
    private Card[] contents;
    private int index;

    /**
     * Construct a deck by reading a specific type from the data file.
     * Follows the lookup process:
     * 1. Read line 1 and jump to deck data start.
     * 2. Read number of deck types and card counts for each type.
     * 3. Skip to correct position and read card names.
     */
    public Deck(int type, String filePath) {
        try {
            Scanner scanner = new Scanner(new File(filePath));
            int deckDataLine = Integer.parseInt(scanner.nextLine().trim());

            scanner.close();
            scanner = new Scanner(new File(filePath));
            for (int i = 1; i < deckDataLine; i++) {
                scanner.nextLine();
            }

            int numTypes = Integer.parseInt(scanner.nextLine().trim());
            int[] deckSizes = new int[numTypes];
            for (int i = 0; i < numTypes; i++) {
                deckSizes[i] = Integer.parseInt(scanner.nextLine().trim());
            }

            // Skip cards of previous deck types
            int skipCards = 0;
            for (int i = 0; i < type; i++) {
                skipCards += deckSizes[i];
            }
            for (int i = 0; i < skipCards; i++) {
                scanner.nextLine();
            }

            // Read cards for this deck type
            this.contents = new Card[deckSizes[type]];
            for (int i = 0; i < deckSizes[type]; i++) {
                String name = scanner.nextLine().trim();
                this.contents[i] = new Card(name, type, i);
            }

            this.index = 0;
            scanner.close();
        } catch (Exception e) {
            this.contents = new Card[0];
            this.index = 0;
            e.printStackTrace();
        }
    }

    /**
     * Construct a deck from a Scanner already positioned at the start of card names.
     * @param scanner Scanner positioned at first card name
     * @param type    The deck type id
     * @param numCards Number of cards to read
     */
    public Deck(Scanner scanner, int type, int numCards) {
        this.contents = new Card[numCards];
        for (int i = 0; i < numCards; i++) {
            String name = scanner.nextLine().trim();
            this.contents[i] = new Card(name, type, i);
        }
        this.index = 0;
    }

    /**
     * Combine multiple decks into one.
     */
    public Deck(Deck[] decks) {
        int totalSize = 0;
        for (Deck deck : decks) {
            totalSize += deck.contents.length;
        }
        this.contents = new Card[totalSize];
        int idx = 0;
        for (Deck deck : decks) {
            for (Card card : deck.contents) {
                this.contents[idx++] = card;
            }
        }
        this.index = 0;
    }

    public void shuffle() {
        Random rng = new Random();
        for (int i = contents.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            Card temp = contents[i];
            contents[i] = contents[j];
            contents[j] = temp;
        }
        this.index = 0;
    }

    public Card drawCard() {
        if (index < contents.length) {
            return contents[index++];
        }
        return null;
    }

    public int remainder() {
        return contents.length - index;
    }

    public Card[] getContents() {
        return contents;
    }

    public int size() {
        return contents.length;
    }
}
