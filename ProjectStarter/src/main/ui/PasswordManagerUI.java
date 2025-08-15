package ui;

import javax.swing.*;
import java.awt.*;
import java.io.FileNotFoundException;
import java.util.ArrayList;

import exceptions.InGroupException;
import exceptions.NameLengthException;
import exceptions.NegativeNumberException;
import exceptions.NotInGroupException;
import model.EventLog;
import model.Password;
import model.PasswordGroup;
import persistence.JsonReader;
import persistence.JsonWriter;

public class PasswordManagerUI {
    private JFrame frame;
    private int width = 1000;
    private int height = 700;
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private static final String JSON_STORE = "./data/passwordGroups.json";

    private JsonWriter jsonWriter;
    private JsonReader jsonReader;
    private ArrayList<PasswordGroup> passwordGroups;

    //EFFECTS: creates an instance of the Password Manager UI
    public static void main(String[] args) {
        new PasswordManagerUI();
    }

    //EFFECTS: Runs the Password Manager UI
    public PasswordManagerUI() {
        passwordGroups = new ArrayList<>();
        frame = new JFrame("Password Manager");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(width, height);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainScreen();

        frame.add(mainPanel);
        frame.setVisible(true);

        jsonWriter = new JsonWriter(JSON_STORE);
        jsonReader = new JsonReader(JSON_STORE);

        // Add window listener for closing event
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                for (model.Event event : EventLog.getInstance()) {
                    System.out.println(event.toString() + "\n");
                }
            }
        });
    }

    //MODIFIES: this
    //EFFECTS: creates the main password groups screen
    private void mainScreen() {
        JPanel outerPanel = new JPanel(new BorderLayout());

        // Side Menu
        JPanel menuPanel = new JPanel(new GridLayout(3, 1));
        JButton newGroupButton = new JButton("New Group");
        JButton saveButton = new JButton("Save");
        JButton loadButton = new JButton("Load");

        newGroupButton.addActionListener(e -> addNewPasswordGroup());
        saveButton.addActionListener(e -> saveState());
        loadButton.addActionListener(e -> loadState());

        menuPanel.add(newGroupButton);
        menuPanel.add(saveButton);
        menuPanel.add(loadButton);

        //Top Panel
        JPanel topPanel = createTopPanel("Password Groups");

        // Grid for Password Groups
        JPanel gridPanel = new JPanel(new GridLayout(0, 3, 5, 5));

        outerPanel.add(menuPanel, BorderLayout.WEST);
        outerPanel.add(topPanel, BorderLayout.NORTH);
        outerPanel.add(gridPanel, BorderLayout.CENTER);
        
        mainPanel.add(outerPanel, "Password Groups");
        cardLayout.show(mainPanel, "Password Groups");
    }

    //EFFECTS: creates the top panel of the GUI
    private JPanel createTopPanel(String description) {
        JPanel topPanel = new JPanel();
        topPanel.setPreferredSize(new Dimension(100, 50));
        topPanel.setBackground(Color.white);
        topPanel.setLayout(new BorderLayout());
        JLabel title = new JLabel();
        title.setText(description);
        title.setHorizontalAlignment(JLabel.CENTER);
        JLabel logo = new JLabel();
        ImageIcon icon = new ImageIcon("./src/main/ui/logo.png");
        Image scaled = icon.getImage().getScaledInstance(40,40, java.awt.Image.SCALE_SMOOTH);
        icon = new ImageIcon(scaled);
        logo.setIcon(icon);
        topPanel.add(title, BorderLayout.CENTER);
        topPanel.add(logo, BorderLayout.EAST);
        return topPanel;
    }

    //MODIFIES: this
    //EFFECTS: creates a new password group and adds it to the grid of password groups
    private void addNewPasswordGroup() {
        String groupName = JOptionPane.showInputDialog("Enter Password Group Name:");
        try {
            PasswordGroup group = new PasswordGroup(groupName);
            passwordGroups.add(group);
            JButton groupButton = new JButton(groupName);
            passwordGroupScreen(groupName, group);
            groupButton.addActionListener(e -> cardLayout.show(mainPanel, groupName + "group"));
            JPanel firstPanel = (JPanel) mainPanel.getComponent(0);
            BorderLayout layout = (BorderLayout) firstPanel.getLayout();
            JPanel centerPanel = (JPanel) layout.getLayoutComponent(BorderLayout.CENTER);
            centerPanel.add(groupButton);
            mainPanel.revalidate();
            mainPanel.repaint();
        } catch (NameLengthException e) {
            JOptionPane.showMessageDialog(frame, "Group name cannot be empty.");
        }
    }

    //MODIFIES: this
    //EFFECTS: creates the screens for each individual password group
    private void passwordGroupScreen(String groupName, PasswordGroup group) {
        JPanel passwordGroupPanel = new JPanel(new BorderLayout());
        JPanel gridPanel = new JPanel(new GridLayout(0, 3, 5, 5));

        // Side Menu
        JPanel menuPanel = new JPanel(new GridLayout(2, 1));
        JButton addPasswordButton = new JButton("Add Password");
        JButton backButton = new JButton("Back");

        //Top Panel
        JPanel topPanel = createTopPanel("Group: " + groupName);

        addPasswordButton.addActionListener(e -> addNewPassword(groupName, group, gridPanel));
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "Password Groups"));

        menuPanel.add(addPasswordButton);
        menuPanel.add(backButton);

        
        passwordGroupPanel.add(menuPanel, BorderLayout.WEST);
        passwordGroupPanel.add(topPanel, BorderLayout.NORTH);
        passwordGroupPanel.add(gridPanel, BorderLayout.CENTER);

        mainPanel.add(passwordGroupPanel, groupName + "group");
    }

    //MODIFIES: this, group
    //EFFECTS: creates a new password and adds it to the password group, as well as the grid for the password group
    private void addNewPassword(String groupName, PasswordGroup group, JPanel gridPanel) {
        String website = JOptionPane.showInputDialog("Enter Website Name:");
        String username = JOptionPane.showInputDialog("Enter Username:");
        try {
            Password password = new Password(website, username);
            group.addPasswordToGroup(password);
            handleAddNewPassword(password);
            JButton passwordButton = new JButton(website);
            passwordButton.addActionListener(e -> passwordScreen(password, group, gridPanel, passwordButton));
            gridPanel.add(passwordButton);
            mainPanel.revalidate();
            mainPanel.repaint();
        } catch (NameLengthException e) {
            JOptionPane.showMessageDialog(frame, "Field(s) cannot be empty.");
        } catch (InGroupException e) {
            JOptionPane.showMessageDialog(frame, "Password is already in group.");
        }
    }

    //MODIFIES: this, password
    //EFFECTS: sets the actual password part of the password
    private void handleAddNewPassword(Password password) {
        String passwordLength = JOptionPane.showInputDialog("Enter password length (or 0 to enter manually):");
        int length;
        try {
            length = Integer.parseInt(passwordLength);
            if (length != 0) {
                password.generatePassword(length);
            } else {
                String manualPassword = JOptionPane.showInputDialog("Enter password:");
                try {
                    password.overridePassword(manualPassword);
                } catch (NameLengthException e) {
                    JOptionPane.showMessageDialog(frame, "Setting password to null.");
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(frame, "You have not entered a number. Setting password to null.");
        } catch (NegativeNumberException e) {
            JOptionPane.showMessageDialog(frame, "Password cannot be negative length. Setting password to null.");
        }
    }

    //MODIFIES: this
    //EFFECTS: creates the screens for each individual password in a password group
    private void passwordScreen(Password password, PasswordGroup group, JPanel gridPanel, JButton passwordButton) {
        JPanel passwordPanel = new JPanel(new BorderLayout());

        JPanel menuPanel = new JPanel(new GridLayout(3, 1));
        JButton overridePasswordButton = new JButton("Override Pw");
        JButton deletePasswordButton = new JButton("Delete Password");
        JButton backButton = new JButton("Back");

        backButton.addActionListener(e -> cardLayout.show(mainPanel, group.getGroupName() + "group"));
        overridePasswordButton.addActionListener(e -> overridePassword(password, passwordPanel));
        deletePasswordButton.addActionListener(e -> deletePassword(password, group, 
                passwordPanel, gridPanel, passwordButton));

        menuPanel.add(overridePasswordButton);
        menuPanel.add(deletePasswordButton);
        menuPanel.add(backButton);

        //Top Panel
        JPanel topPanel = createTopPanel("Website: " + password.getWebsite());

        JPanel contentPanel = new JPanel(new GridBagLayout());
        JLabel contentLabel = new JLabel("<html>Username: " + password.getUsername() 
                + "<br>" + "Password: " + password.getPassword() + "</html>");
        contentLabel.setFont(new Font("Calibri", Font.PLAIN, 20));
        contentPanel.add(contentLabel);

        passwordPanel.add(menuPanel, BorderLayout.WEST);
        passwordPanel.add(topPanel,BorderLayout.NORTH);
        passwordPanel.add(contentPanel, BorderLayout.CENTER);

        mainPanel.add(passwordPanel, password.getWebsite());
        cardLayout.show(mainPanel, password.getWebsite());
    }

    //EFFECTS: saves password groups to file
    private void saveState() {
        try {
            jsonWriter.open();
            jsonWriter.write(passwordGroups);
            jsonWriter.close();
            JOptionPane.showMessageDialog(frame, "Saved state to: " + JSON_STORE);
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(frame, "Unable to write to file: " + JSON_STORE);
        }
    }

    //MOFDIFIES: this
    //EFFECTS: loads password groups from file
    private void loadState() {
        try {
            passwordGroups = jsonReader.read();
            JOptionPane.showMessageDialog(frame, "Loaded state from: " + JSON_STORE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Unable to read from file: " + JSON_STORE);
        }
        loadGroups(passwordGroups);
    }

    //MODIFIES: this
    //EFFECTS: iterates over password groups to create the UI
    private void loadGroups(ArrayList<PasswordGroup> passwordGroups) {
        for (PasswordGroup passwordGroup : passwordGroups) {
            String groupName = passwordGroup.getGroupName();
            JButton groupButton = new JButton(groupName);
            passwordGroupScreen(groupName, passwordGroup);
            groupButton.addActionListener(e -> cardLayout.show(mainPanel, groupName + "group"));
            JPanel firstPanel = (JPanel) mainPanel.getComponent(0);
            BorderLayout layout1 = (BorderLayout) firstPanel.getLayout();
            JPanel centerPanel1 = (JPanel) layout1.getLayoutComponent(BorderLayout.CENTER);
            centerPanel1.add(groupButton);
            mainPanel.revalidate();
            mainPanel.repaint();
            for (Password password : passwordGroup.viewPasswordGroup()) {
                JButton passwordButton = new JButton(password.getWebsite());
                JPanel lastPanel = (JPanel) mainPanel.getComponent(mainPanel.getComponentCount() - 1);
                BorderLayout layout2 = (BorderLayout) lastPanel.getLayout();
                JPanel centerPanel2 = (JPanel) layout2.getLayoutComponent(BorderLayout.CENTER);
                passwordButton.addActionListener(e -> passwordScreen(password, passwordGroup, 
                        centerPanel2, passwordButton));
                centerPanel2.add(passwordButton);
                mainPanel.revalidate();
                mainPanel.repaint();
            }
        }
    }

    //MODIFIES: this, password
    //EFFECTS: overrides the password
    @SuppressWarnings("methodlength")
    private void overridePassword(Password password, JPanel panel) {
        String passwordLength = JOptionPane.showInputDialog("Enter new password length (or 0 to enter manually):");
        int length = Integer.parseInt(passwordLength);
        if (length != 0) {
            try {
                password.overridePasword(length);
            } catch (NegativeNumberException e) {
                JOptionPane.showMessageDialog(frame, "Number cannot be negative.");
            }
        } else {
            String manualPassword = JOptionPane.showInputDialog("Enter password:");
            try {
                password.overridePassword(manualPassword);
            } catch (NameLengthException e) {
                JOptionPane.showMessageDialog(frame, "Password cannot be empty.");
            }
        }
        panel.remove(panel.getComponent(panel.getComponentCount() - 1));
        JPanel contentPanel = new JPanel(new GridBagLayout());
        JLabel contentLabel = new JLabel("<html>Username: " + password.getUsername() 
                + "<br>" + "Password: " + password.getPassword() + "</html>");
        contentLabel.setFont(new Font("Calibri", Font.PLAIN, 20));
        contentPanel.add(contentLabel);
        panel.add(contentPanel, BorderLayout.CENTER);
        panel.revalidate();
        panel.repaint();
    }

    //MODIFIES: this, password
    //EFFECTS: deletes the password
    private void deletePassword(Password password, PasswordGroup group, 
            JPanel currentPanel, JPanel gridPanel, JButton passwordButton) {
        cardLayout.show(mainPanel, group.getGroupName() + "group");
        try {
            group.removePasswordFromGroup(password.getWebsite());
            mainPanel.remove(currentPanel);
            gridPanel.remove(passwordButton);
            mainPanel.revalidate();
            mainPanel.repaint();
            gridPanel.revalidate();
            gridPanel.repaint();
        } catch (NotInGroupException e) {
            JOptionPane.showMessageDialog(frame, "Password not in group.");
        }
    }
}
