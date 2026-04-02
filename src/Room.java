import java.io.File;
import java.util.Scanner;

public class Room {
    private int[] positionsX;
    private int[] positionsY;
    private boolean[] occupied;
    private int warpTo;

    private int[] entrancesX;
    private int[] entrancesY;

    public Room(int id) {
        this.warpTo = -1;
        this.positionsX = new int[0];
        this.positionsY = new int[0];
        this.occupied = new boolean[0];
        this.entrancesX = new int[0];
        this.entrancesY = new int[0];
    }

    public Room(Scanner scanner) {
        this.warpTo = Integer.parseInt(scanner.nextLine().trim());

        int numEntrances = Integer.parseInt(scanner.nextLine().trim());
        this.entrancesX = new int[numEntrances];
        this.entrancesY = new int[numEntrances];
        for (int i = 0; i < numEntrances; i++) {
            this.entrancesX[i] = Integer.parseInt(scanner.nextLine().trim());
            this.entrancesY[i] = Integer.parseInt(scanner.nextLine().trim());
        }

        int numPositions = Integer.parseInt(scanner.nextLine().trim());
        this.positionsX = new int[numPositions];
        this.positionsY = new int[numPositions];
        this.occupied = new boolean[numPositions];
        for (int i = 0; i < numPositions; i++) {
            this.positionsX[i] = Integer.parseInt(scanner.nextLine().trim());
            this.positionsY[i] = Integer.parseInt(scanner.nextLine().trim());
            this.occupied[i] = false;
        }
    }

    public Room(String filePath, int id) {
        try {
            Scanner scanner = new Scanner(new File(filePath));
            scanner.nextLine(); // skip line 1
            int roomDataLine = Integer.parseInt(scanner.nextLine().trim());

            scanner.close();
            scanner = new Scanner(new File(filePath));
            for (int i = 1; i < roomDataLine; i++) {
                scanner.nextLine();
            }

            int numRooms = Integer.parseInt(scanner.nextLine().trim());

            // Read pointer for this room's id
            int[] roomPointers = new int[numRooms];
            for (int i = 0; i < numRooms; i++) {
                roomPointers[i] = Integer.parseInt(scanner.nextLine().trim());
            }

            scanner.close();
            scanner = new Scanner(new File(filePath));
            for (int i = 1; i < roomPointers[id]; i++) {
                scanner.nextLine();
            }

            // Now read room data
            this.warpTo = Integer.parseInt(scanner.nextLine().trim());

            int numEntrances = Integer.parseInt(scanner.nextLine().trim());
            this.entrancesX = new int[numEntrances];
            this.entrancesY = new int[numEntrances];
            for (int i = 0; i < numEntrances; i++) {
                this.entrancesX[i] = Integer.parseInt(scanner.nextLine().trim());
                this.entrancesY[i] = Integer.parseInt(scanner.nextLine().trim());
            }

            int numPositions = Integer.parseInt(scanner.nextLine().trim());
            this.positionsX = new int[numPositions];
            this.positionsY = new int[numPositions];
            this.occupied = new boolean[numPositions];
            for (int i = 0; i < numPositions; i++) {
                this.positionsX[i] = Integer.parseInt(scanner.nextLine().trim());
                this.positionsY[i] = Integer.parseInt(scanner.nextLine().trim());
                this.occupied[i] = false;
            }

            scanner.close();
        } catch (Exception e) {
            this.warpTo = -1;
            this.positionsX = new int[0];
            this.positionsY = new int[0];
            this.occupied = new boolean[0];
            this.entrancesX = new int[0];
            this.entrancesY = new int[0];
            e.printStackTrace();
        }
    }

    public int[] occupy() {
        for (int i = 0; i < occupied.length; i++) {
            if (!occupied[i]) {
                occupied[i] = true;
                return new int[]{positionsX[i], positionsY[i]};
            }
        }
        // Fallback: return first position
        return new int[]{positionsX[0], positionsY[0]};
    }

    public void clear(int posX, int posY) {
        for (int i = 0; i < positionsX.length; i++) {
            if (positionsX[i] == posX && positionsY[i] == posY) {
                occupied[i] = false;
                return;
            }
        }
    }

    public int getWarp() {
        return warpTo;
    }

    public int[] getPositionsX() {
        return positionsX;
    }

    public int[] getPositionsY() {
        return positionsY;
    }

    public int[] getEntrancesX() {
        return entrancesX;
    }

    public int[] getEntrancesY() {
        return entrancesY;
    }

    public boolean[] getOccupied() {
        return occupied;
    }

    public int getNumPositions() {
        return positionsX.length;
    }

    public int getNumEntrances() {
        return entrancesX.length;
    }
}
