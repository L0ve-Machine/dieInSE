public class Notepad {
    private String generalNotes;
    private String[][] columnNotes;

    public Notepad() {
        this.generalNotes = "";
        this.columnNotes = new String[0][0];
    }

    public Notepad(int numTypes, int[] typeSizes) {
        this.generalNotes = "";
        this.columnNotes = new String[numTypes][];
        for (int i = 0; i < numTypes; i++) {
            this.columnNotes[i] = new String[typeSizes[i]];
            for (int j = 0; j < typeSizes[i]; j++) {
                this.columnNotes[i][j] = "";
            }
        }
    }

    public String getGeneralNotes() {
        return generalNotes;
    }

    public String getColumnNotes(int type, int id) {
        if (type >= 0 && type < columnNotes.length && id >= 0 && id < columnNotes[type].length) {
            return columnNotes[type][id];
        }
        return "";
    }

    public void setGeneralNotes(String str) {
        this.generalNotes = str;
    }

    public void setColumnNotes(int type, int id, String str) {
        if (type >= 0 && type < columnNotes.length && id >= 0 && id < columnNotes[type].length) {
            this.columnNotes[type][id] = str;
        }
    }
}
