package com.codehck.BooksWave.Utils;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;

public class Validater {
    public static boolean validateEmail(String email) {
        try {
            InternetAddress emailAddr = new InternetAddress(email);
            emailAddr.validate();
            return true;
        } catch (AddressException ex) {
            return false;
        }
    }
}


