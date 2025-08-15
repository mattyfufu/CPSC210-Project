package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import exceptions.NameLengthException;
import exceptions.NegativeNumberException;

public class TestPassword {
    Password testPassword;
    
    @BeforeEach
    void runBefore() {
        try {
            testPassword = new Password("Test", "Matt");
        } catch (NameLengthException e) {
            fail();
        }
    }

    @Test
    void testPasswordConstructor() {
        assertEquals("Test", testPassword.getWebsite());
    }

    @Test
    void testPasswordConstructorEmptyWebsite() {
        try {
            Password testPassword2 = new Password("", "Hi");
            fail();
        } catch (NameLengthException e) {
            // expected
        }
    }

    @Test
    void testPasswordConstructorEmptyUsername() {
        try {
            Password testPassword2 = new Password("Hi", "");
            fail();
        } catch (NameLengthException e) {
            // expected
        }
    }

    @Test
    void testGeneratePassword() {
        String lowercase = "abcdefghijklmnopqrstuvwxyz";
        String uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String numbers = "1234567890";
        String special = "!@#$%^&*";
        String pickFrom = lowercase + uppercase + numbers + special;

        try {
            testPassword.generatePassword(-10);
            fail();
        } catch (NegativeNumberException e) {
            // expected
        }

        try {
            testPassword.generatePassword(10);
        } catch (NegativeNumberException e) {
            fail();
        }

        String password = testPassword.getPassword();
        assertEquals(10, password.length());
        for (int i = 0; i < password.length(); i++) {
            assertTrue(pickFrom.contains(password.substring(i, i+1)));
        }
    }

    @Test
    void testOverridePasswordGivenPassword() {
        try {
            testPassword.setPassword(testPassword.generatePassword(9));
        } catch (NegativeNumberException e) {
            fail();
        }
        assertFalse(testPassword.getPassword() == "AnotherTest");

        try {
            testPassword.overridePassword("AnotherTest");
        } catch (NameLengthException e) {
            fail();
        }
        assertTrue(testPassword.getPassword() == "AnotherTest");

        try {
            testPassword.overridePassword("");
            fail();
        } catch (NameLengthException e) {
            // expected
        }
    }

    @Test
    void testOverridePasswordGenerate() {
        testPassword.setPassword("AnotherTest");
        assertTrue(testPassword.getPassword() == "AnotherTest");
        try {
            testPassword.overridePasword(10);
        } catch (NegativeNumberException e) {
            fail();
        }
        assertFalse(testPassword.getPassword() == "AnotherTest");

        try {
            testPassword.overridePasword(-10);
            fail();
        } catch (NegativeNumberException e) {
            // expected
        }
    }

    @Test
    void testoverrideUsername() {
        assertEquals("Matt", testPassword.getUsername());
        try {
            testPassword.overrideUsername("Terry");
        } catch (NameLengthException e) {
            fail();
        }
        assertEquals("Terry", testPassword.getUsername());

        try {
            testPassword.overrideUsername("");
            fail();
        } catch (NameLengthException e) {
            // expected
        }
        assertEquals("Terry", testPassword.getUsername());
    }
}
