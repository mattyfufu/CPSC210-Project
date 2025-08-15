package persistence;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.stream.Stream;

import org.json.JSONArray;
import org.json.JSONObject;

import exceptions.InGroupException;
import exceptions.NameLengthException;
import model.Password;
import model.PasswordGroup;

// Code modelled after JsonSerializationDemo from https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo

// Represents a reader that reads password group from JSON data stored in file
public class JsonReader {
    private String source;

    // EFFECTS: constructs reader to read from source file
    public JsonReader(String source) {
        this.source = source;
    }

    // EFFECTS: reads password group from file and returns it;
    //          throws IOException if an error occurs reading data from file,
    //          or passes down exceptions from parsePasswordGroup();
    public ArrayList<PasswordGroup> read() throws IOException, NameLengthException, InGroupException {
        String jsonData = readFile(source);
        JSONArray jsonArray = new JSONArray(jsonData);
        return parsePasswordGroups(jsonArray);
    }

    // EFFECTS: reads source file as string and returns it
    private String readFile(String source) throws IOException {
        StringBuilder contentBuilder = new StringBuilder();

        try (Stream<String> stream = Files.lines(Paths.get(source), StandardCharsets.UTF_8)) {
            stream.forEach(s -> contentBuilder.append(s));
        }

        return contentBuilder.toString();
    }

    // EFFECTS: parses password groups from JSON array and returns them as a list
    private ArrayList<PasswordGroup> parsePasswordGroups(JSONArray jsonArray) 
            throws NameLengthException, InGroupException {
        ArrayList<PasswordGroup> passwordGroups = new ArrayList<>();

        for (Object obj : jsonArray) {
            JSONObject jsonObject = (JSONObject) obj;
            passwordGroups.add(parsePasswordGroup(jsonObject));
        }

        return passwordGroups;
    }

    // EFFECTS: parses password group from JSON object and returns it
    //          throws NameLengthException if groupName.length() == 0,
    //          passes down exceptions from addPasswords();
    private PasswordGroup parsePasswordGroup(JSONObject jsonObject) throws NameLengthException, InGroupException {
        String groupName = jsonObject.getString("groupName");
        PasswordGroup passwordGroup = new PasswordGroup(groupName);
        addPasswords(passwordGroup, jsonObject);
        return passwordGroup;
    }

    // MODIFIES: passwordGroup
    // EFFECTS: parses passwords from JSON object and adds them to workroom,
    //          passes down exceptions from addPassword();
    private void addPasswords(PasswordGroup passwordGroup, JSONObject jsonObject) 
            throws NameLengthException, InGroupException {
        JSONArray jsonArray = jsonObject.getJSONArray("passwords");
        for (Object json : jsonArray) {
            JSONObject nextPassword = (JSONObject) json;
            addPassword(passwordGroup, nextPassword);
        }
    }

    // MODIFIES: passwordGroup
    // EFFECTS: parses password from JSON object and adds it to workroom
    private void addPassword(PasswordGroup passwordGroup, JSONObject jsonObject) 
            throws NameLengthException, InGroupException {
        String password = jsonObject.getString("password");
        String website = jsonObject.getString("website");
        String username = jsonObject.getString("username");

      
        Password pass = new Password(website, username);
        pass.overridePassword(password);
        passwordGroup.addPasswordToGroup(pass);
    }
}
