package persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import exceptions.InGroupException;
import exceptions.NameLengthException;
import exceptions.NegativeNumberException;
import model.Password;
import model.PasswordGroup;

public class TestJsonWriter {
    PasswordGroup testPasswordGroup;
    ArrayList<PasswordGroup> testPasswordGroups;

    @BeforeEach
    void runBefore() {
        try {
            testPasswordGroup = new PasswordGroup("Test group");
        } catch (NameLengthException e) {
            fail();
        }
        testPasswordGroups = new ArrayList<PasswordGroup>();
    }

    @Test
    void testWriterInvalidFile() {
        try {
            JsonWriter writer = new JsonWriter("./data/my\0illegal:fileName.json");
            writer.open();
            fail("IOException was expected");
        } catch (IOException e) {
            // expected
        }
    }

    @Test
    void testWriterEmptyWorkroom() {
        try {
            JsonWriter writer = new JsonWriter("./data/testWriterEmptyPasswordGroup.json");
            writer.open();
            writer.write(testPasswordGroups);
            writer.close();

            JsonReader reader = new JsonReader("./data/testWriterEmptyPasswordGroup.json");
            testPasswordGroups = reader.read();
            assertEquals(0, testPasswordGroups.size());
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        } catch (InGroupException e) {
            fail();
        } catch (NameLengthException e) {
            fail();
        }
    }

    @Test
    void testWriterGeneralWorkroom() {
        try {
            Password password1 = null;
            try {
                password1 = new Password("Test website", "Test username");
            } catch (NameLengthException e) {
                fail();
            }
            try {
                password1.generatePassword(10);
            } catch (NegativeNumberException e) {
                fail();
            }
            try {
                testPasswordGroup.addPasswordToGroup(password1);
            } catch (InGroupException e) {
                fail();
            }

            Password password2 = null;
            try {
                password2 = new Password("Test website2", "Test username2");
            } catch (NameLengthException e) {
                fail();
            }
            try {
                password2.generatePassword(10);
            } catch (NegativeNumberException e) {
                fail();
            }
            try {
                testPasswordGroup.addPasswordToGroup(password2);
            } catch (InGroupException e) {
                fail();
            }
            JsonWriter writer = new JsonWriter("./data/testWriterGeneralPasswordGroup.json");
            testPasswordGroups.add(testPasswordGroup);
            writer.open();
            writer.write(testPasswordGroups);
            writer.close();

            JsonReader reader = new JsonReader("./data/testWriterGeneralPasswordGroup.json");
            ArrayList<PasswordGroup> pgs = reader.read();
            PasswordGroup pg = pgs.get(0);
            assertEquals("Test group", pg.getGroupName());
            ArrayList<Password> passwords = testPasswordGroup.viewPasswordGroup();

            assertEquals(2, passwords.size());
            assertEquals("Test website", passwords.get(0).getWebsite());
            assertEquals("Test username", passwords.get(0).getUsername());
            assertEquals("Test website2", passwords.get(1).getWebsite());
            assertEquals("Test username2", passwords.get(1).getUsername());
        } catch (IOException e) {
            fail("Exception should not have been thrown");
        } catch (InGroupException e) {
            fail();
        } catch (NameLengthException e) {
            fail();
        }
    }
}
