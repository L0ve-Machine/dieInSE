import java.io.File;
import java.util.Scanner;

public class Tile {
    public boolean isEnterable;
    public boolean isOccupied;
    public int doorTo;

    public Tile(int id) {
        this.isEnterable = false;
        this.isOccupied = false;
        this.doorTo = -1;
    }

    public Tile(Scanner scanner) {
        String enterableStr = scanner.nextLine().trim();
        this.isEnterable = enterableStr.equalsIgnoreCase("Y");
        this.doorTo = Integer.parseInt(scanner.nextLine().trim());
        this.isOccupied = false;
    }

    public Tile(String filePath, int id) {
        try {
            Scanner scanner = new Scanner(new File(filePath));
            // Line 3 has pointer to tile data
            scanner.nextLine(); // skip line 1
            scanner.nextLine(); // skip line 2
            int tileDataLine = Integer.parseInt(scanner.nextLine().trim());

            // Jump to tile data start
            scanner.close();
            scanner = new Scanner(new File(filePath));
            for (int i = 1; i < tileDataLine; i++) {
                scanner.nextLine();
            }

            // Skip width and height
            scanner.nextLine(); // width
            scanner.nextLine(); // height

            // Skip to the correct tile (2 lines per tile)
            for (int i = 0; i < id * 2; i++) {
                scanner.nextLine();
            }

            String enterableStr = scanner.nextLine().trim();
            this.isEnterable = enterableStr.equalsIgnoreCase("Y");
            this.doorTo = Integer.parseInt(scanner.nextLine().trim());
            this.isOccupied = false;

            scanner.close();
        } catch (Exception e) {
            this.isEnterable = false;
            this.doorTo = -1;
            this.isOccupied = false;
            e.printStackTrace();
        }
    }
}
