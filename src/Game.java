import java.io.File;
import java.util.Random;
import java.util.Scanner;

public class Game {
    private Player[] players;
    private Weapon[] weapons;
    private Room[] rooms;
    private Tile[][] tiles;
    private Hand answer;
    private int turn;
    private int turnState;
    private Brain[] brains;
    private Deck[] decks;
    private int boardWidth;
    private int boardHeight;
    private Random rng;
    private boolean gameOver;
    private int winner;

    public Game() {
        this.rng = new Random();
        this.gameOver = false;
        this.winner = -1;
    }

    public void initialiseGame(String filePath, String[] playerNames) {
        try {
            loadFromFile(filePath);
            setupPlayers(playerNames);
            setupWeapons();
            dealCards();
            this.turn = 0; // Miss Scarlett goes first (player 0)
            this.turnState = 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadFromFile(String filePath) throws Exception {
        Scanner scanner = new Scanner(new File(filePath));

        int deckDataLine = Integer.parseInt(scanner.nextLine().trim());
        int roomDataLine = Integer.parseInt(scanner.nextLine().trim());
        int tileDataLine = Integer.parseInt(scanner.nextLine().trim());

        scanner.close();

        // Load decks
        loadDecks(filePath, deckDataLine);

        // Load rooms
        loadRooms(filePath, roomDataLine);

        // Load tiles
        loadTiles(filePath, tileDataLine);
    }

    private void loadDecks(String filePath, int deckDataLine) throws Exception {
        Scanner scanner = new Scanner(new File(filePath));
        for (int i = 1; i < deckDataLine; i++) {
            scanner.nextLine();
        }

        int numTypes = Integer.parseInt(scanner.nextLine().trim());
        int[] deckSizes = new int[numTypes];
        for (int i = 0; i < numTypes; i++) {
            deckSizes[i] = Integer.parseInt(scanner.nextLine().trim());
        }

        // Now scanner is at the start of card data
        this.decks = new Deck[numTypes];
        for (int i = 0; i < numTypes; i++) {
            this.decks[i] = new Deck(scanner, i, deckSizes[i]);
        }

        scanner.close();
    }

    private void loadRooms(String filePath, int roomDataLine) throws Exception {
        Scanner scanner = new Scanner(new File(filePath));
        for (int i = 1; i < roomDataLine; i++) {
            scanner.nextLine();
        }

        int numRooms = Integer.parseInt(scanner.nextLine().trim());
        int[] roomPointers = new int[numRooms];
        for (int i = 0; i < numRooms; i++) {
            roomPointers[i] = Integer.parseInt(scanner.nextLine().trim());
        }
        scanner.close();

        this.rooms = new Room[numRooms];
        for (int i = 0; i < numRooms; i++) {
            scanner = new Scanner(new File(filePath));
            for (int j = 1; j < roomPointers[i]; j++) {
                scanner.nextLine();
            }
            this.rooms[i] = new Room(scanner);
            scanner.close();
        }
    }

    private void loadTiles(String filePath, int tileDataLine) throws Exception {
        Scanner scanner = new Scanner(new File(filePath));
        for (int i = 1; i < tileDataLine; i++) {
            scanner.nextLine();
        }

        this.boardWidth = Integer.parseInt(scanner.nextLine().trim());
        this.boardHeight = Integer.parseInt(scanner.nextLine().trim());

        // Tiles stored: increasing X then increasing Y
        // So element order: (0,0), (0,1), (0,2), ..., (0,h-1), (1,0), (1,1), ...
        this.tiles = new Tile[boardWidth][boardHeight];
        for (int x = 0; x < boardWidth; x++) {
            for (int y = 0; y < boardHeight; y++) {
                this.tiles[x][y] = new Tile(scanner);
            }
        }

        scanner.close();
    }

    private void setupPlayers(String[] playerNames) {
        this.players = new Player[playerNames.length];
        this.brains = new Brain[playerNames.length];

        // Find enterable, unoccupied starting tiles for players
        int placed = 0;
        for (int x = 0; x < boardWidth && placed < playerNames.length; x++) {
            for (int y = 0; y < boardHeight && placed < playerNames.length; y++) {
                if (tiles[x][y].isEnterable && !tiles[x][y].isOccupied && tiles[x][y].doorTo == -1) {
                    this.players[placed] = new Player(x, y, playerNames[placed]);
                    tiles[x][y].isOccupied = true;
                    this.brains[placed] = new RandomBrain(decks, rooms);
                    placed++;
                }
            }
        }
    }

    private void setupWeapons() {
        // Place one weapon in each room (up to 6 weapons in 9 rooms)
        int numWeapons = decks[1].size();
        this.weapons = new Weapon[numWeapons];
        for (int i = 0; i < numWeapons; i++) {
            int roomIdx = i % rooms.length;
            int[] pos = rooms[roomIdx].occupy();
            this.weapons[i] = new Weapon(pos[0], pos[1]);
        }
    }

    private void dealCards() {
        // Select one card from each type for the murder envelope
        this.answer = new Hand();

        // Shuffle each deck and take the top card for the answer
        for (int t = 0; t < decks.length; t++) {
            decks[t].shuffle();
            Card answerCard = decks[t].drawCard();
            answer.addCard(answerCard);
        }

        // Collect remaining cards from all decks
        Hand remainingCards = new Hand();
        for (int t = 0; t < decks.length; t++) {
            while (decks[t].remainder() > 0) {
                remainingCards.addCard(decks[t].drawCard());
            }
        }

        // Shuffle remaining cards and deal to players
        java.util.ArrayList<Card> cardList = remainingCards.getContents();
        java.util.Collections.shuffle(cardList);

        for (int i = 0; i < cardList.size(); i++) {
            players[i % players.length].hand.addCard(cardList.get(i));
        }
    }

    // --- Movement ---

    public boolean movementLegal(int oldX, int oldY, int newX, int newY) {
        if (newX < 0 || newX >= boardWidth || newY < 0 || newY >= boardHeight) {
            return false;
        }
        if (!tiles[newX][newY].isEnterable) {
            return false;
        }
        if (tiles[newX][newY].isOccupied) {
            return false;
        }
        // Must move in straight lines (no diagonal)
        if (oldX != newX && oldY != newY) {
            return false;
        }
        return true;
    }

    // --- Suggestion ---

    public void handleSuggestion(int playerId, Card[] suggestion) {
        // Move suggested person and weapon to the room
        int roomId = players[playerId].inRoom;

        // Find the suggested person (by card) and move them to the room
        Card personCard = suggestion[0];
        for (int i = 0; i < players.length; i++) {
            if (personCard.getId() == i && personCard.getType() == 0) {
                if (players[i].inRoom != roomId) {
                    // Clear old position
                    if (players[i].inRoom >= 0) {
                        rooms[players[i].inRoom].clear(players[i].posX, players[i].posY);
                    } else {
                        tiles[players[i].posX][players[i].posY].isOccupied = false;
                    }
                    // Move to new room
                    int[] pos = rooms[roomId].occupy();
                    players[i].posX = pos[0];
                    players[i].posY = pos[1];
                    players[i].inRoom = roomId;

                    // Notify all brains
                    for (int b = 0; b < brains.length; b++) {
                        brains[b].playerMoveInRoom(players, flattenTiles(), b, i);
                    }
                }
                break;
            }
        }

        // Move suggested weapon to the room
        Card weaponCard = suggestion[1];
        if (weaponCard.getId() < weapons.length) {
            int[] pos = rooms[roomId].occupy();
            weapons[weaponCard.getId()].posX = pos[0];
            weapons[weaponCard.getId()].posY = pos[1];
        }

        // Check other players' hands starting from left of current player
        int shownBy = -1;
        Card shownCard = null;

        for (int i = 1; i < players.length; i++) {
            int checkPlayer = (playerId + i) % players.length;
            Card[] matched = players[checkPlayer].hand.hasCards(suggestion);

            if (matched.length > 0) {
                // This player has matching cards - let their brain choose which to show
                int choice = brains[checkPlayer].selectCard(players, flattenTiles(), checkPlayer, matched);
                shownCard = matched[choice];
                shownBy = checkPlayer;

                // Notify the showing brain
                brains[checkPlayer].playerShown(players, flattenTiles(), checkPlayer, playerId, shownCard);

                // Notify the suggesting player what card was shown
                brains[playerId].playerShows(players, flattenTiles(), playerId, checkPlayer, shownCard);

                break;
            }
        }

        // Notify all brains about the suggestion
        for (int b = 0; b < brains.length; b++) {
            brains[b].playerSuggestion(players, flattenTiles(), b, playerId, shownBy, suggestion);
        }
    }

    // --- Accusation ---

    public boolean handleAccusation(int playerId, Card[] accusation) {
        boolean correct = answer.hasAllCards(accusation);

        if (correct) {
            gameOver = true;
            winner = playerId;
            return true;
        } else {
            players[playerId].hasGuessed = true;

            // Check if only one player remains
            int remainingPlayers = 0;
            int lastPlayer = -1;
            for (int i = 0; i < players.length; i++) {
                if (!players[i].hasGuessed) {
                    remainingPlayers++;
                    lastPlayer = i;
                }
            }
            if (remainingPlayers == 1) {
                gameOver = true;
                winner = lastPlayer;
            }

            // Notify all brains
            for (int b = 0; b < brains.length; b++) {
                brains[b].playerAccusationFail(players, flattenTiles(), b, playerId, accusation);
            }

            return false;
        }
    }

    // --- Turn Execution ---

    public void executeTurn() {
        if (gameOver) return;

        // Skip players who have failed accusations
        while (players[turn].hasGuessed) {
            turn = (turn + 1) % players.length;
        }

        int currentPlayer = turn;
        Tile[][] flatTiles = flattenTiles();

        // Phase 1: Movement
        boolean movedToRoom = false;

        if (players[currentPlayer].inRoom >= 0) {
            int warpTarget = rooms[players[currentPlayer].inRoom].getWarp();
            if (warpTarget >= 0) {
                // Offer warp
                if (brains[currentPlayer].useWarp(players, flatTiles, currentPlayer)) {
                    // Use warp
                    rooms[players[currentPlayer].inRoom].clear(
                        players[currentPlayer].posX, players[currentPlayer].posY);

                    int[] pos = rooms[warpTarget].occupy();
                    players[currentPlayer].prevPosX = players[currentPlayer].posX;
                    players[currentPlayer].prevPosY = players[currentPlayer].posY;
                    players[currentPlayer].prevInRoom = players[currentPlayer].inRoom;
                    players[currentPlayer].posX = pos[0];
                    players[currentPlayer].posY = pos[1];
                    players[currentPlayer].inRoom = warpTarget;

                    for (int b = 0; b < brains.length; b++) {
                        brains[b].playerMoveInRoom(players, flatTiles, b, currentPlayer);
                    }
                    movedToRoom = true;
                }
            }
        }

        if (!movedToRoom) {
            // Roll dice
            int roll = rng.nextInt(6) + 1;

            int[] destination = brains[currentPlayer].moveTo(players, flatTiles, currentPlayer, roll);

            if (destination[0] == -1) {
                // Moving to a room
                int targetRoom = destination[1];

                // Clear old position
                if (players[currentPlayer].inRoom >= 0) {
                    rooms[players[currentPlayer].inRoom].clear(
                        players[currentPlayer].posX, players[currentPlayer].posY);
                    for (int b = 0; b < brains.length; b++) {
                        brains[b].playerMoveOutRoom(players, flatTiles, b, currentPlayer);
                    }
                } else {
                    tiles[players[currentPlayer].posX][players[currentPlayer].posY].isOccupied = false;
                }

                int[] pos = rooms[targetRoom].occupy();
                players[currentPlayer].prevPosX = players[currentPlayer].posX;
                players[currentPlayer].prevPosY = players[currentPlayer].posY;
                players[currentPlayer].prevInRoom = players[currentPlayer].inRoom;
                players[currentPlayer].posX = pos[0];
                players[currentPlayer].posY = pos[1];
                players[currentPlayer].inRoom = targetRoom;

                for (int b = 0; b < brains.length; b++) {
                    brains[b].playerMoveInRoom(players, flatTiles, b, currentPlayer);
                }
                movedToRoom = true;
            } else {
                // Moving on corridor
                if (players[currentPlayer].inRoom >= 0) {
                    rooms[players[currentPlayer].inRoom].clear(
                        players[currentPlayer].posX, players[currentPlayer].posY);
                    for (int b = 0; b < brains.length; b++) {
                        brains[b].playerMoveOutRoom(players, flatTiles, b, currentPlayer);
                    }
                } else {
                    tiles[players[currentPlayer].posX][players[currentPlayer].posY].isOccupied = false;
                }

                players[currentPlayer].prevPosX = players[currentPlayer].posX;
                players[currentPlayer].prevPosY = players[currentPlayer].posY;
                players[currentPlayer].prevInRoom = players[currentPlayer].inRoom;
                players[currentPlayer].posX = destination[0];
                players[currentPlayer].posY = destination[1];
                players[currentPlayer].inRoom = -1;
                tiles[destination[0]][destination[1]].isOccupied = true;

                for (int b = 0; b < brains.length; b++) {
                    brains[b].playerMove(players, flatTiles, b, currentPlayer);
                }
            }
        }

        flatTiles = flattenTiles();

        // Phase 2: Suggestion
        boolean uncontested = false;
        if (players[currentPlayer].inRoom >= 0) {
            if (brains[currentPlayer].makeSuggestion(players, flatTiles, currentPlayer)) {
                Card[] suggestion = brains[currentPlayer].cardsSuggestion(players, flatTiles, currentPlayer);

                // Check if suggestion is uncontested
                boolean contested = false;
                for (int i = 1; i < players.length; i++) {
                    int checkPlayer = (currentPlayer + i) % players.length;
                    Card[] matched = players[checkPlayer].hand.hasCards(suggestion);
                    if (matched.length > 0) {
                        contested = true;
                        break;
                    }
                }

                handleSuggestion(currentPlayer, suggestion);
                uncontested = !contested;
            }
        }

        if (gameOver) return;

        // Phase 3: Accusation (only after uncontested suggestion)
        if (uncontested && players[currentPlayer].inRoom >= 0 && !players[currentPlayer].hasGuessed) {
            flatTiles = flattenTiles();
            if (brains[currentPlayer].makeAccusation(players, flatTiles, currentPlayer)) {
                Card[] accusation = brains[currentPlayer].cardsAccusation(players, flatTiles, currentPlayer);
                handleAccusation(currentPlayer, accusation);
            }
        }

        // Advance turn
        turn = (turn + 1) % players.length;
    }

    private Tile[][] flattenTiles() {
        return tiles;
    }

    // --- Getters ---

    public Player[] getPlayers() {
        return players;
    }

    public Weapon[] getWeapons() {
        return weapons;
    }

    public Room[] getRooms() {
        return rooms;
    }

    public Tile[][] getTiles() {
        return tiles;
    }

    public Hand getAnswer() {
        return answer;
    }

    public int getTurn() {
        return turn;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public int getWinner() {
        return winner;
    }

    public int getBoardWidth() {
        return boardWidth;
    }

    public int getBoardHeight() {
        return boardHeight;
    }

    public Deck[] getDecks() {
        return decks;
    }

    public Brain[] getBrains() {
        return brains;
    }

    public void setBrain(int playerId, Brain brain) {
        this.brains[playerId] = brain;
    }
}
