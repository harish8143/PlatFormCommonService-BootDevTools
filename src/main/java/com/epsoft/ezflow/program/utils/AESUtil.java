package com.epsoft.ezflow.program.utils;

import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class AESUtil {

	private static SecretKeySpec encryptKey;
	private static byte[] byteKey;
	public static Logger LOGGER = LogManager.getLogger(AESUtil.class);

	/**
	 * Encrypts the given password using AES encryption with a provided secret key.
	 *
	 * @param strToEncrypt the password to be encrypted
	 * @param secret       the secret key used for encryption
	 * @return the Base64-encoded encrypted password
	 * @throws Exception if an error occurs during the encryption process
	 */
	public static String encryptPassword(String strToEncrypt, String secret) {
		try {
			setKey(secret);
			Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
			cipher.init(Cipher.ENCRYPT_MODE, encryptKey);
			return Base64.getEncoder().encodeToString(cipher.doFinal(strToEncrypt.getBytes("UTF-8")));
		} catch (Exception e) {
			LOGGER.error("Error while encrypting: " + e.toString());
		}
		return null;
	}

	/**
	 * Sets the encryption key used for AES encryption by deriving it from the
	 * provided key using SHA-1 hashing algorithm.
	 *
	 * @param key the key used for encryption
	 * @throws Exception if an error occurs during the key derivation process
	 */
	public static void setKey(String Key) {
		try {
			byteKey = Key.getBytes("UTF-8");
			MessageDigest sha = MessageDigest.getInstance("SHA-1");
			byteKey = sha.digest(byteKey);
			byteKey = Arrays.copyOf(byteKey, 16);
			encryptKey = new SecretKeySpec(byteKey, "AES");
		} catch (Exception e) {
			LOGGER.error("Error occured due to " + e.getMessage());
		}
	}

}
