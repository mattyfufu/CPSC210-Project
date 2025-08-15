package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import exceptions.InGroupException;
import exceptions.NameLengthException;
import exceptions.NotInGroupException;

public class TestPasswordGroup {
    PasswordGroup testPasswordGroup;
    Password testPassword;
    Password testPassword2;
    
    @BeforeEach
    void runBefore() {
        try {
            testPasswordGroup = new PasswordGroup("Test");
        } catch (NameLengthException e) {
            fail();
        }
        try {
            testPassword = new Password("Test", "Matt");
        } catch (NameLengthException e) {
            fail();
        }
        try {
            testPassword2 = new Password("Test2", "Terry");
        } catch (NameLengthException e) {
            fail();
        }
    }

    @Test
    void testPasswordGroupConstructor() {
        assertEquals(0, testPasswordGroup.viewPasswordGroup().size());
        assertEquals("Test", testPasswordGroup.getGroupName());
    }

    @Test
    void testPasswordGroupConstructorNoName() {
        try {
            PasswordGroup testPasswordGroup2 = new PasswordGroup("");
            fail();
        } catch (NameLengthException e) {
            // expected
        }
    }

    @Test
    void testAddPasswordToGroup() {
        try {
            testPasswordGroup.addPasswordToGroup(testPassword);
        } catch (InGroupException e) {
            fail();
        }
        assertEquals(1, testPasswordGroup.viewPasswordGroup().size());
        assertEquals(testPassword, testPasswordGroup.viewPasswordGroup().get(0));
    }

    @Test
    void testAddSamePasswordToGroupTwice() {
        try {
            testPasswordGroup.addPasswordToGroup(testPassword);
        } catch (InGroupException e) {
            fail();
        }
        try {
            testPasswordGroup.addPasswordToGroup(testPassword);
            fail();
        } catch (InGroupException e) {
            // expected
        }
        assertEquals(1, testPasswordGroup.viewPasswordGroup().size());
        assertEquals(testPassword, testPasswordGroup.viewPasswordGroup().get(0));
    }

    @Test
    void testAddPasswordToGroupMultipleTimes() {
        try {
            testPasswordGroup.addPasswordToGroup(testPassword);
        } catch (InGroupException e) {
            fail();
        }
        try {
            testPasswordGroup.addPasswordToGroup(testPassword2);
        } catch (InGroupException e) {
            fail();
        }
        assertEquals(2, testPasswordGroup.viewPasswordGroup().size());
        assertEquals(testPassword, testPasswordGroup.viewPasswordGroup().get(0));
        assertEquals(testPassword2, testPasswordGroup.viewPasswordGroup().get(1));
    }

    @Test
    void testRemovePasswordFromGroup() {
        try {
            testPasswordGroup.addPasswordToGroup(testPassword);
        } catch (InGroupException e) {
            fail();
        }
        try {
            testPasswordGroup.addPasswordToGroup(testPassword2);
        } catch (InGroupException e) {
            fail();
        }
        try {
            testPasswordGroup.removePasswordFromGroup("Test");
        } catch (NotInGroupException e) {
            fail();
        }
        assertEquals(1, testPasswordGroup.viewPasswordGroup().size());
        assertEquals(testPassword2, testPasswordGroup.viewPasswordGroup().get(0));
    }

    @Test
    void testRemovePasswordNotInGroup() {
        try {
            testPasswordGroup.addPasswordToGroup(testPassword2);
        } catch (InGroupException e) {
            fail();
        }
        try {
            testPasswordGroup.removePasswordFromGroup("Test");
            fail();
        } catch (NotInGroupException e) {
            // expected
        }
        assertEquals(1, testPasswordGroup.viewPasswordGroup().size());
        assertEquals(testPassword2, testPasswordGroup.viewPasswordGroup().get(0));
    }

    @Test
    void testRemovePasswordFromGroupMultipleTimes() {
        try {
            testPasswordGroup.addPasswordToGroup(testPassword);
        } catch (InGroupException e) {
            fail();
        }
        try {
            testPasswordGroup.addPasswordToGroup(testPassword2);
        } catch (InGroupException e) {
            fail();
        }
        try {
            testPasswordGroup.removePasswordFromGroup("Test");
        } catch (NotInGroupException e) {
            fail();
        }
        try {
            testPasswordGroup.removePasswordFromGroup("Test2");
        } catch (NotInGroupException e) {
            fail();
        }
        assertTrue(testPasswordGroup.viewPasswordGroup().isEmpty());
    }

    @Test
    void testViewPasswordGroup() {
        try {
            testPasswordGroup.addPasswordToGroup(testPassword);
        } catch (InGroupException e) {
            fail();
        }
        try {
            testPasswordGroup.addPasswordToGroup(testPassword2);
        } catch (InGroupException e) {
            fail();
        }
        testPasswordGroup.viewPasswordGroup();
        assertEquals(testPassword, testPasswordGroup.viewPasswordGroup().get(0));
        assertEquals(testPassword2, testPasswordGroup.viewPasswordGroup().get(1));
    }

    @Test
    void testSearchInGroup() {
        try {
            testPassword.overridePassword("Hello");
        } catch (NameLengthException e) {
            fail();
        }
        try {
            testPassword2.overridePassword("Bye");
        } catch (NameLengthException e) {
            fail();
        }
        try {
            testPasswordGroup.addPasswordToGroup(testPassword);
        } catch (InGroupException e) {
            fail();
        }
        try {
            testPasswordGroup.addPasswordToGroup(testPassword2);
        } catch (InGroupException e) {
            fail();
        }
        try {
            assertEquals("Hello", testPasswordGroup.search("Test"));
        } catch (NotInGroupException e) {
            fail();
        }
        try {
            assertEquals("Bye", testPasswordGroup.search("Test2"));
        } catch (NotInGroupException e) {
            fail();
        }
    }

    @Test
    void testSearchNotInGroup() {
        try {
            testPassword.overridePassword("Hello");
        } catch (NameLengthException e) {
            fail();
        }
        try {
            testPassword2.overridePassword("Bye");
        } catch (NameLengthException e) {
            fail();
        }
        try {
            testPasswordGroup.addPasswordToGroup(testPassword);
        } catch (InGroupException e) {
            fail();
        }
        try {
            testPasswordGroup.search("Test2");
            fail();
        } catch (NotInGroupException e) {
            // expected
        }
    }
}
