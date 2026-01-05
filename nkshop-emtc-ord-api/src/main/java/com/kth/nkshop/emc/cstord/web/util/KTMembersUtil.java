package com.kth.nkshop.emc.cstord.web.util;

import com.kth.nkshop.common.encrypt.Aes256Cipher;
import com.kth.nkshop.emc.common.exception.RestException;
import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

@Component
public class KTMembersUtil {
	
	@Value("${ktmembers.inapp.encryptkey}")
	private String secretKey;
	
	@Value("${ktmembers.inapp.encryptiv}")
	private String iv;
	
	@Autowired
	protected Aes256Cipher aes256Cipher;
	
	public String encrypt(String plainText) throws RestException {
		String encryptTxt = null;
		byte[] keyData = secretKey.getBytes();
		
		SecretKeySpec secretKey = new SecretKeySpec(keyData, "AES");
		IvParameterSpec IV = new IvParameterSpec(iv.getBytes());
		
		Cipher c;
		try {
			c = Cipher.getInstance("AES/CBC/PKCS5Padding");
			c.init(Cipher.ENCRYPT_MODE, secretKey, IV);
			
			byte[] encrypted = c.doFinal(plainText.getBytes("UTF-8"));
			encryptTxt = new String(Base64.encodeBase64String(encrypted));
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
		return encryptTxt;
	}
	
	public String decrypt(String encryptTxt) throws RestException {
		String decryptTxt = null;
		byte[] keyData = secretKey.getBytes();

		SecretKeySpec secretKey = new SecretKeySpec(keyData, "AES");
		IvParameterSpec IV = new IvParameterSpec(iv.getBytes());

		Cipher c;
		try {
			c = Cipher.getInstance("AES/CBC/PKCS5Padding");
			c.init(Cipher.DECRYPT_MODE, secretKey, IV);

			byte[] decodeByte = Base64.decodeBase64(encryptTxt);
			decryptTxt = new String(c.doFinal(decodeByte), "UTF-8");
		} catch (Exception e) {
			throw new RestException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
		}
		return decryptTxt;
	}
}
