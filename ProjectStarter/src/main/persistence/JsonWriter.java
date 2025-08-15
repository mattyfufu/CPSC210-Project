package persistence;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;

import org.json.JSONArray;
import model.PasswordGroup;

// Code modelled after JsonSerializationDemo from https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo

// Represents a writer that writes a JSON representation of the password manager to file
public class JsonWriter {
    private static final int TAB = 4;
    private PrintWriter writer;
    private String destination;

    // EFFECTS: constructs a writer to write to given destination file
    public JsonWriter(String destination) {
        this.destination = destination;
    }

    // MODIFIES: this
    // EFFECTS: opens writer; throws FileNotFoundException if destination file cannot
    // be opened for writing
    public void open() throws FileNotFoundException {
        writer = new PrintWriter(new File(destination));
    }

    // MODIFIES: this
    // EFFECTS: writes JSON representation of all password groups to file
    public void write(ArrayList<PasswordGroup> passwordGroups) {
        JSONArray jsonArray = new JSONArray();
        for (PasswordGroup pg : passwordGroups) {
            jsonArray.put(pg.toJson());
        }
        saveToFile(jsonArray.toString(TAB));
    }

    // MODIFIES: this
    // EFFECTS: closes writer
    public void close() {
        writer.close();
    }

    // MODIFIES: this
    // EFFECTS: writes string to file
    private void saveToFile(String json) {
        writer.print(json);
    }
}
