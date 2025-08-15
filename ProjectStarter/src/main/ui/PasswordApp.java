package ui;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

import exceptions.InGroupException;
import exceptions.NameLengthException;
import exceptions.NegativeNumberException;
import exceptions.NotInGroupException;
import model.Password;
import model.PasswordGroup;
import persistence.JsonReader;
import persistence.JsonWriter;

// Password manager application
public class PasswordApp {
    private Scanner inputNum;
    private Scanner inputStr;
    private ArrayList<PasswordGroup> passwordGroups;

    private JsonWriter jsonWriter;
    private JsonReader jsonReader;
    private static final String JSON_STORE = "./data/passwordGroups.json";

    //EFFECTS: runs the Password app
    public PasswordApp() {
        inputNum = new Scanner(System.in);
        inputStr = new Scanner(System.in);
        passwordGroups = new ArrayList<PasswordGroup>();
        jsonWriter = new JsonWriter(JSON_STORE);
        jsonReader = new JsonReader(JSON_STORE);
        runApp();
    }

    //MODIFIES: this
    //EFFECTS; process user interaction/input
    @SuppressWarnings("methodlength")
    private void runApp() {
        boolean keepRunning = true;
        while (keepRunning) {
            outerSelectionMenu();
            System.out.print("Select an option: ");
            
            int choice = inputNum.nextInt();
            switch (choice) {
                case 1:
                    createPasswordGroup();
                    break;
                case 2:
                    viewPasswordGroups();
                    break;
                case 3:
                    selectPasswordGroup();
                    break;
                case 4:
                    savePasswordGroups();
                    break;
                case 5:
                    loadPasswordGroups();
                    break;
                case 6:
                    keepRunning = false;
                    System.out.println("Exiting password manager.");
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    //EFFECTS: displays outer selection menu to the user
    private void outerSelectionMenu() {
        System.out.println("\nOptions:");
        System.out.println("1. Create a password group");
        System.out.println("2. View password groups");
        System.out.println("3. Select a password group");
        System.out.println("4. Save password groups to file");
        System.out.println("5. Load password groups from file");
        System.out.println("6. Exit");
    }

    //MODIFIES: this
    //EFFECTS: creates a password group
    private void createPasswordGroup() {
        System.out.print("Enter a name for your password group: ");
        String groupName = inputStr.nextLine();
        
        try {
            passwordGroups.add(new PasswordGroup(groupName));
            System.out.println("Password group created.");
        } catch (NameLengthException e) {
            System.out.println("Group name cannot be empty.");
        }
    }

    //EFFECTS: prints a list of the current password groups
    private void viewPasswordGroups() {
        if (passwordGroups.isEmpty()) {
            System.out.println("There are no password groups to view.");
            return;
        }

        System.out.println("Current active password groups:");
        for (int i = 0; i < passwordGroups.size(); i++) {
            System.out.println((i + 1) + ". " + passwordGroups.get(i).getGroupName());
        }
    }

    //EFFECTS: selects a password group
    private void selectPasswordGroup() {
        if (passwordGroups.isEmpty()) {
            System.out.println("There are no password groups to select.");
            return;
        }

        System.out.println("Available password groups:");
        for (int i = 0; i < passwordGroups.size(); i++) {
            System.out.println((i + 1) + ". " + passwordGroups.get(i).getGroupName());
        }
        
        System.out.print("Select a group (enter number): ");
        int choice = inputNum.nextInt() - 1;

        if (choice >= 0 && choice < passwordGroups.size()) {
            managePasswordGroup(passwordGroups.get(choice));
        } else {
            System.out.println("Invalid selection.");
        }
    }

    //MODIFIES: this, passwordGroup
    //EFFECTS: manages user input for decisions within the password group
    @SuppressWarnings("methodlength")
    private void managePasswordGroup(PasswordGroup passwordGroup) {
        boolean keepRunning = true;
        while (keepRunning) {
            System.out.println("\nManaging password group: " + passwordGroup.getGroupName());
            innerSelectionMenu();
            System.out.print("Select an option: ");
            int choice = inputNum.nextInt();
            switch (choice) {
                case 1:
                    addPassword(passwordGroup);
                    break;
                case 2:
                    viewWebsites(passwordGroup);
                    break;
                case 3:
                    searchForPassword(passwordGroup);
                    break;
                case 4:
                    removePassword(passwordGroup);
                    break;
                case 5:
                    try {
                        overridePassword(passwordGroup);
                    } catch (NotInGroupException e) {
                        System.out.println("Website not in group.");
                    }
                    break;
                case 6:
                    keepRunning = false;
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    //EFFECTS: displays inner selection menu to the user
    private void innerSelectionMenu() {
        System.out.println("1. Add a password");
        System.out.println("2. View websites added");
        System.out.println("3. Search for a password");
        System.out.println("4. Remove a password");
        System.out.println("5. Override Password");
        System.out.println("6. Back to main menu");
    }

    //MODIFIES: this, passwordGroup
    //EFFECTS: adds a password to a password group
    private void addPassword(PasswordGroup passwordGroup) {
        System.out.print("Enter website: ");
        String website = inputStr.nextLine();
        System.out.print("Enter username: ");
        String username = inputStr.nextLine();
        Password password = null;
        try {
            password = new Password(website, username);
        } catch (NameLengthException e) {
            System.out.println("Website / username cannot be empty");
        }
        handleAddPassword(password, passwordGroup);
    }

    //MODIFIES: this, passwordGroup
    //EFFECTS: adds the given password to the given password group
    private void handleAddPassword(Password password, PasswordGroup passwordGroup) {
        System.out.print("Enter password length (or 0 to enter manually): ");
        int length = inputNum.nextInt();
        
        if (length == 0) {
            System.out.print("Enter password: ");
            String manualPassword = inputStr.nextLine();
            try {
                password.overridePassword(manualPassword);
            } catch (NameLengthException e) {
                System.out.println("Password cannot be empty");
            }
        } else {
            try {
                password.generatePassword(length);
            } catch (NegativeNumberException e) {
                System.out.println("Password cannot be negative length");
            }
        }
        
        try {
            passwordGroup.addPasswordToGroup(password);
            System.out.println("Password added to group");
        } catch (InGroupException e) {
            System.out.println("Password already in group");
        }
    }

    //EFFECTS: prints a list of websites linked to a password
    private void viewWebsites(PasswordGroup passwordGroup) {
        System.out.println("Websites in group:");
        for (Password password : passwordGroup.viewPasswordGroup()) {
            int i = 1;
            System.out.println(i + ". " + password.getWebsite());
            i++;
        }
    }

    //MODIFIES: this, passwordGroup
    //EFFECTS: removes a password from a password group
    private void removePassword(PasswordGroup passwordGroup) {
        System.out.print("Enter website to remove: ");
        String website = inputStr.nextLine();
        try {
            passwordGroup.removePasswordFromGroup(website);
            System.out.println("Website removed.");
        } catch (NotInGroupException e) {
            System.out.println("Website not found in group.");
        }
    }

    //EFFECTS: searches for a password in a password group
    private void searchForPassword(PasswordGroup passwordGroup) {
        System.out.print("Enter website to search for: ");
        String website = inputStr.nextLine();
        try {
            String password = passwordGroup.search(website);
            System.out.println("Password for " + website + ": " + password);
        } catch (NotInGroupException e) {
            System.out.println("Website not found in group.");
        }
    }

    //MODIFIES: this, passwordGroup
    //EFFECTS: overrides a password connected to a website
    private void overridePassword(PasswordGroup passwordGroup) throws NotInGroupException {
        System.out.println("For which website do you want to override the password for: ");
        String website = inputStr.nextLine();
        Password change = null;
        boolean inGroup = false;
        for (Password password : passwordGroup.viewPasswordGroup()) {
            if (website.equals(password.getWebsite())) {
                change = password;
                inGroup = true;
            }
        }
        if (!inGroup) {
            throw new NotInGroupException();
        }
        overrideSelectionMenu();
        handleOverridePassword(change, website);
    }

    //EFFECTS: displays the override selection menu
    private void overrideSelectionMenu() {
        System.out.println("\nOptions:");
        System.out.println("1. Manually override");
        System.out.println("2. Override with new generated password");
        System.out.print("Select an option: ");
    }

    //MODIFIES: change
    //EFFECTS: overrides the given password connected to the given website
    private void handleOverridePassword(Password change, String website) {
        int choice = inputNum.nextInt();
        switch (choice) {
            case 1:
                System.out.print("Enter password: ");
                String manualPassword = inputStr.nextLine();
                try {
                    change.overridePassword(manualPassword);
                } catch (NameLengthException e) {
                    System.out.println("Password cannot be empty");
                }
                break;
            case 2:
                System.out.println("Enter password length: ");
                int length = inputNum.nextInt();
                try {
                    change.generatePassword(length);
                } catch (NegativeNumberException e) {
                    System.out.println("Password cannot be negative length");
                }
                break;
            default:
                System.out.println("Invalid option. Try again.");
        }
    }

    //EFFECTS: saves password groups to file
    private void savePasswordGroups() {
        try {
            jsonWriter.open();
            jsonWriter.write(passwordGroups);
            jsonWriter.close();
            System.out.println("Saved all password groups to " + JSON_STORE);
        } catch (FileNotFoundException e) {
            System.out.println("Unable to write to file: " + JSON_STORE);
        }
    }

    //MODIFIES: this
    //EFFECTS: loads password groups from file
    private void loadPasswordGroups() {
        try {
            passwordGroups = jsonReader.read();
            System.out.println("Loaded password groups from " + JSON_STORE);
        } catch (Exception e) {
            System.out.println("Unable to read from file: " + JSON_STORE);
        }
    }
}
