public interface Brain {

    // Information methods - called to notify brain of game events

    /** When a player moves inside a corridor. */
    void playerMove(Player[] players, Tile[][] tiles, int playerId, int playerIdMoved);

    /** When a player moves to a room, either from a corridor or warp. */
    void playerMoveInRoom(Player[] players, Tile[][] tiles, int playerId, int playerIdMoved);

    /** When a player moves out of a room to a corridor. */
    void playerMoveOutRoom(Player[] players, Tile[][] tiles, int playerId, int playerIdMoved);

    /** When a player makes a suggestion. playerIdShown is -1 when uncontested. */
    void playerSuggestion(Player[] players, Tile[][] tiles, int playerId,
                          int playerIdSuggested, int playerIdShown, Card[] suggestion);

    /** When our suggestion is contested by another player, showing us a card. */
    void playerShows(Player[] players, Tile[][] tiles, int playerId,
                     int playerIdShown, Card card);

    /** When we have to show a card to contest a suggestion. */
    void playerShown(Player[] players, Tile[][] tiles, int playerId,
                     int playerIdShows, Card card);

    /** When a player's accusation fails. */
    void playerAccusationFail(Player[] players, Tile[][] tiles, int playerId,
                              int playerIdAccused, Card[] accusation);

    // Decision methods - called to get brain's decision

    /** If we want to make a suggestion whenever it is legal. */
    boolean makeSuggestion(Player[] players, Tile[][] tiles, int playerId);

    /** If we want to make an accusation whenever it is legal. */
    boolean makeAccusation(Player[] players, Tile[][] tiles, int playerId);

    /** The cards included in our suggestion. */
    Card[] cardsSuggestion(Player[] players, Tile[][] tiles, int playerId);

    /** The cards included in our accusation. */
    Card[] cardsAccusation(Player[] players, Tile[][] tiles, int playerId);

    /** Where we want to move. Returns [posX, posY]. For room, return [-1, roomId]. */
    int[] moveTo(Player[] players, Tile[][] tiles, int playerId, int roll);

    /** If, instead of rolling, we wish to use a warp in the room we are in. */
    boolean useWarp(Player[] players, Tile[][] tiles, int playerId);

    /** When we have matching cards to contest a suggestion, select which card index to show. */
    int selectCard(Player[] players, Tile[][] tiles, int playerId, Card[] cards);
}
