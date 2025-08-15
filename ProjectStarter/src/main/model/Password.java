package model;

import java.util.Random;

import org.json.JSONObject;

import exceptions.NameLengthException;
import exceptions.NegativeNumberException;
import persistence.Writable;

// Represents a singular password
public class Password implements Writable {
    private String password;
    private String website;
    private String username;

    private final String lowercase = "abcdefghijklmnopqrstuvwxyz";
    private final String uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private final String numbers = "1234567890";
    private final String special = "!@#$%^&*";
    private final String pickFrom = lowercase + uppercase + numbers + special;

    //EFFECTS: Generates a password object and sets the website field to the given website.
    //         Throws NameLengthException if website has length of 0.
    public Password(String website, String username) throws NameLengthException {
        if (website.length() == 0 || username.length() == 0) {
            throw new NameLengthException();
        } else {
            this.website = website;
            this.username = username;
            EventLog.getInstance().logEvent(new Event("Password for website: \'" + website 
                    + "\' with username: \'" + username + "\' has been created."));
        }
    }

    //MODIFIES: this
    //EFFECTS: randomly generates password of given length.
    //         Throws NegativeNumberException if length < 0.
    public String generatePassword(int length) throws NegativeNumberException {
        if (length < 0) {
            throw new NegativeNumberException();
        } else {
            Random randomNumGen = new Random();
            password = "";
            for (int i = 0; i < length; i++) {
                int x = randomNumGen.nextInt(pickFrom.length());
                String character = Character.toString(pickFrom.charAt(x));
                password += character;
            }
            EventLog.getInstance().logEvent(new Event("Password for website: \'" + website + "\' has been generated."));
            return password;
        }
    }

    //MODIFIES: this
    //EFFECTS: overrides the current password with the given new password.
    //         Throws NameLengthException if newPassword has length of 0.
    public void overridePassword(String newPassword) throws NameLengthException {
        if (newPassword.length() == 0) {
            throw new NameLengthException();
        } else {
            setPassword(newPassword);
            EventLog.getInstance().logEvent(new Event("Password for website: \'" + website 
                    + "\' has been manually overridden."));
        }
    }


    //MODIFIES: this
    //EFFECTS: overrides the current password with a new generated password with given length.
    //         Throws NegativeNumberException if length < 0.
    public void overridePasword(int length) throws NegativeNumberException {
        setPassword(generatePassword(length));
        EventLog.getInstance().logEvent(new Event("Password for website: \'" + website + "\' has been overridden."));
    }

    //MODIFIES: this
    //EFFECTS: overrides the current username with the given new username.
    //         Throws NameLengthException if newUsername has length of 0.
    public void overrideUsername(String newUsername) throws NameLengthException {
        if (newUsername.length() == 0) {
            throw new NameLengthException();
        } else {
            setUsername(newUsername);
            EventLog.getInstance().logEvent(new Event("Username for website: \'" 
                    + website + "\' has been overridden."));
        }
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getWebsite() {
        return website;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    //EFFECTS: returns password as a JSON object
    @Override
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("password", password);
        json.put("website", website);
        json.put("username", username);
        return json;
    }
    // toJson() modelled after JsonSerializationDemo from https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo

}
