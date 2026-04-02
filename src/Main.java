public class Main {
    public static void main(String[] args) {
        Game game = new Game();

        String[] playerNames = {
            "Miss Scarlett",
            "Col Mustard",
            "Mrs White",
            "Rev Green",
            "Mrs Peacock",
            "Prof Plum"
        };

        String filePath = "board.txt";
        if (args.length > 0) {
            filePath = args[0];
        }

        game.initialiseGame(filePath, playerNames);

        System.out.println("=== Clue! Game Started ===");
        System.out.println("Players: " + playerNames.length);
        System.out.println("Board: " + game.getBoardWidth() + "x" + game.getBoardHeight());
        System.out.println("Rooms: " + game.getRooms().length);
        System.out.println();

        // Print each player's hand
        for (int i = 0; i < game.getPlayers().length; i++) {
            Player p = game.getPlayers()[i];
            System.out.print(p.getName() + "'s hand: ");
            for (Card c : p.hand.getContents()) {
                System.out.print(c.getName() + ", ");
            }
            System.out.println();
        }
        System.out.println();

        // Print answer (for debugging)
        System.out.print("Murder envelope: ");
        for (Card c : game.getAnswer().getContents()) {
            System.out.print(c.getName() + ", ");
        }
        System.out.println();
        System.out.println();

        // Run simulation
        int maxTurns = 500;
        int turnCount = 0;
        while (!game.isGameOver() && turnCount < maxTurns) {
            game.executeTurn();
            turnCount++;
        }

        if (game.isGameOver()) {
            System.out.println("Game over after " + turnCount + " turns!");
            System.out.println("Winner: " + game.getPlayers()[game.getWinner()].getName());
        } else {
            System.out.println("Game did not finish after " + maxTurns + " turns.");
        }
    }
}
