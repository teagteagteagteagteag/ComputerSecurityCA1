package org.example;

import java.io.File;
import java.util.Scanner;
import java.io.IOException;
import javax.crypto.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.spec.KeySpec;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;



// FORGOT TO ADD ALL SOURCES IVE USED !!

// https://www.geeksforgeeks.org/java/what-is-java-aes-encryption-and-decryption/ -- major help with the ivpara for cbc, and the secret + salt, made me understand how it works
// https://www.baeldung.com/java-aes-encryption-decryption -- CBC help
// https://www.youtube.com/watch?v=LtUU8Q3rgjM -- helped greatly with the creation of ciphers
// https://docs.oracle.com/middleware/1213/idm/crypto-fips-api-ref/oracle/security/crypto/core/AES.html -- for most of the classes/imports and how they work
// https://mojoauth.com/security-guides/aes-256-encryption--java -- simple example

// all of the above were used to aid me within this project.
// menu code was taken from an older java encryption program i had

// was not able to have the user input valid keys as the code kept bugging out on me, alongside creating new files.

public class Main {
    // creating the secret key and salt. both are finals due to not needing to change their values.
    private static final String SECRET_KEY = "superdupersecret-keythatnobodywill-everguess"; // key
    private static final String SALT = "superduperawesome-secretsalt-thatnobodywill-evercrack!!!!"; // salt

    // menu / main
    public static void main(String [] args) throws IOException, InvalidAlgorithmParameterException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, InvalidKeySpecException, BadPaddingException, InvalidKeyException {
        Scanner keyboard = new Scanner(System.in);

        int choice = 0;
        boolean isActive = true;

        while (isActive) {

            System.out.println("\nEncryption menu \n 1. Encrypt \n 2. Decrypt \n 3. Exit");

            if (keyboard.hasNextInt()) { // error checking, doesnt allow user to input anything but a number.
                // checks for an int, and if its not, it will not go into the loop nor crash (hopefully :D)

                choice = keyboard.nextInt();
                keyboard.nextLine();

                if (choice == 1) {

                    System.out.println("You have chosen encryption.");
                    System.out.println("Type the name of the file you wish to encrypt below");

                    String chosenFileName = keyboard.nextLine();
                    File fileName = new File(chosenFileName);

                    // check whether the file actually exists or not
                    if (!fileName.exists() || !fileName.isFile()) {

                        System.out.println("File not found. Please check the filename.");

                        // testing if it ends in txt or not again just to catch any errors that are very common for users
                    } else if (!chosenFileName.toLowerCase().endsWith(".txt")) {

                        System.out.println("Please select a txt file.");

                    } else {

                        // read the file
                        Scanner fileReader = new Scanner(fileName);
                        // decided against using the standardcharsets.utf_8 thing, as i dont think its really necessary

                        String inputString = "";

                        while (fileReader.hasNextLine()) {
                            inputString = inputString + fileReader.nextLine();

                            if (fileReader.hasNextLine()) {
                                inputString = inputString + "\n";
                            }
                        }

                        String encryptedText = encrypt(inputString);

                        // making sure its not null.
                        if (encryptedText != null) {
                            System.out.println("\n Raw text:");
                            System.out.println(inputString);

                            System.out.println("\n Encrypted text:");
                            System.out.println(encryptedText);
                        }
                    }

                    // need to work on creating an error handle here
                    // idea is to have it search for a file with the input name, if it doesnt find it, it'll return and ask
                    // the user to reenter the name and check their spelling and whatnot. this is to avoid the users
                    // unintentionally crashing the program. mistypes are a common thing

                } else if (choice == 2) {

                    System.out.println("You have chosen decryption.");
                    System.out.println("Type the name of the file you wish to decrypt below");

                    String chosenFileName = keyboard.nextLine();
                    File fileName = new File(chosenFileName);

                    // check whether the file actually exists or not
                    if (!fileName.exists() || !fileName.isFile()) {

                        System.out.println("File not found. Please check the filename.");

                    } else if (!chosenFileName.toLowerCase().endsWith(".txt")) {

                        System.out.println("Please select a txt file.");

                    } else {

                        // read the file
                        Scanner fileReader = new Scanner(fileName, StandardCharsets.UTF_8);
                        String encryptedString = "";

                        while (fileReader.hasNextLine()) {
                            encryptedString = encryptedString + fileReader.nextLine();
                        }

                        // decrypting the text using the decryption method
                        String decryptedText = decrypt(encryptedString);

                        if (decryptedText != null) {
                            System.out.println("\n Raw text:");
                            System.out.println(encryptedString);

                            System.out.println("\n Decrypted text:");
                            System.out.println(decryptedText);
                        }
                    }
                }

                    else if (choice == 3) {
                    isActive = false;
                    System.out.println("Exiting...");

                } else{
                    System.out.println("\nInvalid input.\n");
            }
            }
        else {

            System.out.println("Please enter a number.");
            keyboard.nextLine(); // clears the invalid input
        }

    }
    }


    // encryption method
    public static String encrypt(String inputString) throws NoSuchAlgorithmException, InvalidKeySpecException, NoSuchPaddingException, InvalidAlgorithmParameterException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
        // creating the byte array
        try {
        byte[] iv = { 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 };
        IvParameterSpec ivspec = new IvParameterSpec(iv);

        // generating the secret key with the secret key factory method bundled with the javax imports
        SecretKeyFactory keyfact = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        // creation of the keyspec / key specification (A (transparent) specification of the key material that constitutes a cryptographic key.) -- https://docs.oracle.com/javase/8/docs/api/java/security/spec/KeySpec.html has this definition
        KeySpec spec = new PBEKeySpec(SECRET_KEY.toCharArray(), SALT.getBytes(), 65536, 256);
        // takes the password and salt information stored in spec and uses the secret key factory to generate a secret key
        SecretKey tmp = keyfact.generateSecret(spec);
        // takes the generated key and converts it into a format that Java's AES encryption system can understand.
        SecretKeySpec secretKey = new SecretKeySpec(tmp.getEncoded(), "AES");

        // creating a cipher object
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        // initialising the cipher for encryption
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivspec);

        return Base64.getEncoder().encodeToString(
                cipher.doFinal(inputString.getBytes(StandardCharsets.UTF_8)));
    }
        // catching the error if encryption fails. this again avoids the entire program from just crashing and breaking on the user.
    catch (Exception e) {
        System.out.println("Error during encryption: " + e.toString()); // error message
        return null; // return nothing as a result.
        }
    }


    // decryption method
    public static String decrypt(String encryptedString) {
    try {
        // creating the same iv used for encryption
        byte[] iv = new byte[16];
        IvParameterSpec ivspec = new IvParameterSpec(iv);

        // generating the secret key using the same key and salt
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(SECRET_KEY.toCharArray(), SALT.getBytes(), 65536, 256);
        SecretKey tmp = factory.generateSecret(spec);
        SecretKeySpec secretKey = new SecretKeySpec(tmp.getEncoded(), "AES");

        // setting up the cipher to decrypt using AES
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivspec);

        // decoding the encrypted text
        byte[] decodedText = Base64.getDecoder().decode(encryptedString);

        // decrypting the text and converting it back into a string
        return new String(cipher.doFinal(decodedText), StandardCharsets.UTF_8);

    } catch (Exception e) {
        System.out.println("Error during decryption: " + e.getMessage());
        return null;
    }
}
}


