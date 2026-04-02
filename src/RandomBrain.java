import java.util.Random;

/**
 * A random AI implementation of the Brain interface.
 * Makes all decisions randomly - serves as the baseline autonomous player agent.
 */
public class RandomBrain implements Brain {
    private Random rng;
    private Deck[] decks;
    private Room[] rooms;

    public RandomBrain(Deck[] decks, Room[] rooms) {
        this.rng = new Random();
        this.decks = decks;
        this.rooms = rooms;
    }

    @Override
    public void playerMove(Player[] players, Tile[][] tiles, int playerId, int playerIdMoved) {
        // Random AI does nothing with this information
    }

    @Override
    public void playerMoveInRoom(Player[] players, Tile[][] tiles, int playerId, int playerIdMoved) {
        // Random AI does nothing with this information
    }

    @Override
    public void playerMoveOutRoom(Player[] players, Tile[][] tiles, int playerId, int playerIdMoved) {
        // Random AI does nothing with this information
    }

    @Override
    public void playerSuggestion(Player[] players, Tile[][] tiles, int playerId,
                                  int playerIdSuggested, int playerIdShown, Card[] suggestion) {
        // Random AI does nothing with this information
    }

    @Override
    public void playerShows(Player[] players, Tile[][] tiles, int playerId,
                            int playerIdShown, Card card) {
        // Random AI does nothing with this information
    }

    @Override
    public void playerShown(Player[] players, Tile[][] tiles, int playerId,
                            int playerIdShows, Card card) {
        // Random AI does nothing with this information
    }

    @Override
    public void playerAccusationFail(Player[] players, Tile[][] tiles, int playerId,
                                      int playerIdAccused, Card[] accusation) {
        // Random AI does nothing with this information
    }

    @Override
    public boolean makeSuggestion(Player[] players, Tile[][] tiles, int playerId) {
        return true; // Always make a suggestion when possible
    }

    @Override
    public boolean makeAccusation(Player[] players, Tile[][] tiles, int playerId) {
        // Randomly decide to accuse with moderate probability
        return rng.nextInt(6) == 0;
    }

    @Override
    public Card[] cardsSuggestion(Player[] players, Tile[][] tiles, int playerId) {
        // Suggestion must include the room the player is in
        // Pick random person, weapon, and current room
        Card[] suggestion = new Card[3];

        // Person card (type 0)
        Card[] personCards = decks[0].getContents();
        suggestion[0] = personCards[rng.nextInt(personCards.length)];

        // Weapon card (type 1)
        Card[] weaponCards = decks[1].getContents();
        suggestion[1] = weaponCards[rng.nextInt(weaponCards.length)];

        // Room card (type 2) - must be current room
        int currentRoom = players[playerId].inRoom;
        Card[] roomCards = decks[2].getContents();
        suggestion[2] = roomCards[currentRoom];

        return suggestion;
    }

    @Override
    public Card[] cardsAccusation(Player[] players, Tile[][] tiles, int playerId) {
        // Random accusation
        Card[] accusation = new Card[3];

        Card[] personCards = decks[0].getContents();
        accusation[0] = personCards[rng.nextInt(personCards.length)];

        Card[] weaponCards = decks[1].getContents();
        accusation[1] = weaponCards[rng.nextInt(weaponCards.length)];

        Card[] roomCards = decks[2].getContents();
        accusation[2] = roomCards[rng.nextInt(roomCards.length)];

        return accusation;
    }

    @Override
    public int[] moveTo(Player[] players, Tile[][] tiles, int playerId, int roll) {
        // Try to move to a random room, or move randomly on the board
        Player player = players[playerId];
        int boardWidth = tiles.length;
        int boardHeight = tiles[0].length;

        // Try random directions
        int[][] directions = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
        int startX = player.posX;
        int startY = player.posY;

        // Simple: try to find any reachable tile within roll distance
        // For now, just try random movement
        for (int attempt = 0; attempt < 100; attempt++) {
            int dx = rng.nextInt(roll * 2 + 1) - roll;
            int dy = roll - Math.abs(dx);
            if (rng.nextBoolean()) dy = -dy;

            int newX = startX + dx;
            int newY = startY + dy;

            if (newX >= 0 && newX < boardWidth && newY >= 0 && newY < boardHeight) {
                if (tiles[newX][newY].isEnterable && !tiles[newX][newY].isOccupied) {
                    if (tiles[newX][newY].doorTo >= 0) {
                        return new int[]{-1, tiles[newX][newY].doorTo};
                    }
                    return new int[]{newX, newY};
                }
            }
        }

        // Fallback: stay in place
        return new int[]{startX, startY};
    }

    @Override
    public boolean useWarp(Player[] players, Tile[][] tiles, int playerId) {
        // Randomly decide to use warp
        return rng.nextBoolean();
    }

    @Override
    public int selectCard(Player[] players, Tile[][] tiles, int playerId, Card[] cards) {
        // Randomly select which card to show
        return rng.nextInt(cards.length);
    }
}
