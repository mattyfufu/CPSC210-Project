package persistence;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

import exceptions.InGroupException;
import exceptions.NameLengthException;
import model.Password;
import model.PasswordGroup;

public class TestJsonReader {
    @Test
    void testReaderNonExistentFile() {
        JsonReader reader = new JsonReader("./data/noSuchFile.json");
        try {
            ArrayList<PasswordGroup> testpasswordGroups = reader.read();
            fail("IOException expected");
        } catch (IOException e) {
            // expected
        } catch (InGroupException e) {
            fail();
        } catch (NameLengthException e) {
            fail();
        }
    }

    @Test
    void testReaderEmptyPasswordGroup() {
        JsonReader reader = new JsonReader("./data/testReaderEmptyPasswordGroup.json");
        try {
            ArrayList<PasswordGroup> testPasswordGroups = reader.read();
            assertEquals(0, testPasswordGroups.size());
        } catch (IOException e) {
            fail("Couldn't read from file");
        } catch (InGroupException e) {
            fail();
        } catch (NameLengthException e) {
            fail();
        }
    }

    @Test
    void testReaderGeneralPasswordGroup() {
        JsonReader reader = new JsonReader("./data/testReaderGeneralPasswordGroup.json");
        try {
            ArrayList<PasswordGroup> testPasswordGroups = reader.read();
            assertEquals("Test group", testPasswordGroups.get(0).getGroupName());
            ArrayList<Password> passwords = testPasswordGroups.get(0).viewPasswordGroup();

            assertEquals(2, passwords.size());
            assertEquals("Test website", passwords.get(0).getWebsite());
            assertEquals("Test username", passwords.get(0).getUsername());
            assertEquals("Test website2", passwords.get(1).getWebsite());
            assertEquals("Test username2", passwords.get(1).getUsername());
        } catch (IOException e) {
            fail("Couldn't read from file");
        } catch (InGroupException e) {
            fail();
        } catch (NameLengthException e) {
            fail();
        }
    }
    
}
