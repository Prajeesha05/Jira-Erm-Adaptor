package com.mgen.oslc.utils;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public class Encryptor {

	private static final byte[] FIXED_KEY_BYTES = "59$#E7da!_11@#!$".getBytes(StandardCharsets.UTF_8);
    private static final SecretKey secretKey = new SecretKeySpec(FIXED_KEY_BYTES, "AES");

    public static String encrypt(String plainText) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(encryptedBytes);
    }

    public static String decrypt(String encryptedText) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException{
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, secretKey);

        String base64Trimmed = encryptedText.trim();

        byte[] decodedBytes = Base64.getUrlDecoder().decode(base64Trimmed);
        return new String(cipher.doFinal(decodedBytes), StandardCharsets.UTF_8);
    }

}
