package model;

import java.util.ArrayList;

import org.json.JSONArray;
import org.json.JSONObject;

import exceptions.InGroupException;
import exceptions.NameLengthException;
import exceptions.NotInGroupException;
import persistence.Writable;

// Represents a list of passwords added to a group
public class PasswordGroup implements Writable {
    private ArrayList<Password> passwordGroup;
    private String groupName;

    //EFFECTS: creates a a password group with an empty list of Passwords 
    //         and sets the name to the given name.
    //         Throws NameLengthException if name length is 0.
    public PasswordGroup(String name) throws NameLengthException {
        if (name.length() == 0) {
            throw new NameLengthException();
        } else {
            passwordGroup = new ArrayList<Password>();
            groupName = name;
            EventLog.getInstance().logEvent(new Event("Password group: \'" + groupName + "\' has been created."));
        }
    }

    //MODIFIES: this
    //EFFECTS: adds a password to the password group if it not already in it.
    //         Throws InGroupException if password is already in group.
    public void addPasswordToGroup(Password password) throws InGroupException {
        if (passwordGroup.contains(password)) {
            throw new InGroupException();
        } else {
            passwordGroup.add(password);
            EventLog.getInstance().logEvent(new Event("Password for website: \'" + password.getWebsite() 
                    + "\' has been added to the group: \'" + groupName + "\'."));
        }
    }

    //MODIFIES: this
    //EFFECTS: if password is in the group, removes the password from the password group.
    //         Throws NotInGroupException if password is not in group.
    public void removePasswordFromGroup(String website) throws NotInGroupException {
        for (Password password : passwordGroup) {
            if (password.getWebsite().equals(website)) {
                passwordGroup.remove(password);
                EventLog.getInstance().logEvent(new Event("Password for website: \'" + website 
                        + "\' in group: \'" + groupName + "\' has been deleted."));
                return;
            }
        }
        throw new NotInGroupException();
    }

    //EFFECTS: returns a list of the passwords in the group
    public ArrayList<Password> viewPasswordGroup() {
        return passwordGroup;
    }

    //REQUIRES: password with name website must be in password group
    //EFFECTS: if password connected to website is in group,
    //         returns the password for a website, given the website.
    //         Throws NotInGroupException if website is not in group.
    public String search(String website) throws NotInGroupException {
        for (Password password : passwordGroup) {
            if (password.getWebsite().equals(website)) {
                return password.getPassword();
            }
        }
        throw new NotInGroupException();
    }

    public String getGroupName() {
        return groupName;
    }

    //EFFECTS: returns password as a JSON object
    @Override
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("groupName", groupName);
        json.put("passwords", passwordsToJson());
        return json;
    }

     // EFFECTS: returns passwords in this password group as a JSON array
    private JSONArray passwordsToJson() {
        JSONArray jsonArray = new JSONArray();

        for (Password password : passwordGroup) {
            jsonArray.put(password.toJson());
        }

        return jsonArray;
    }
    // toJson() and passwordsToJson()
    // modelled after JsonSerializationDemo from https://github.students.cs.ubc.ca/CPSC210/JsonSerializationDemo
}
