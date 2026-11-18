package com.mipt.portal1.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.mipt.portal1.model.Password;
import com.mipt.portal1.repository.PostgreSQL;

import java.util.Random;



public class Crypto {
  private static final String pepper="67portal67";
  private static final String chars="ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
  private static final Random rand=new Random();

  public static Password hashPassword(String plainPassword) {
    StringBuilder salt = new StringBuilder(7);

    for (int i = 0; i < 7; i++) {
      int index = rand.nextInt(chars.length());
      salt.append(chars.charAt(index));
    }

    return new Password(BCrypt.withDefaults().hashToString(
      12, (pepper+plainPassword+salt.toString()).toCharArray()),
      salt.toString());
  }

  public static boolean checkPassword(String plainPassword, String email) {
    Password pass= PostgreSQL.getPassword(email);
    BCrypt.Result result = BCrypt.verifyer().verify((
      pepper+plainPassword+pass.salt()).toCharArray(),
    pass.hash());
    return result.verified;
  }
}
