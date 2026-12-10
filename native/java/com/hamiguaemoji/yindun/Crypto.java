package com.hamiguaemoji.yindun;

import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/** 与 HTML 版完全一致的加密实现 */
public final class Crypto {

    public static final int ITERATIONS = 250000;
    public static final int SALT_LEN = 16;
    public static final int IV_LEN = 12;
    public static final int TAG_BITS = 128;
    public static final int MIN_ITER = 100000;
    public static final int MAX_ITER = 2000000;

    private static final SecureRandom RND = new SecureRandom();

    private Crypto() {}

    public static byte[] random(int n) {
        byte[] b = new byte[n];
        RND.nextBytes(b);
        return b;
    }

    public static SecretKey deriveKey(char[] pwd, byte[] salt, int iterations) throws Exception {
        if (iterations < MIN_ITER || iterations > MAX_ITER) {
            throw new IllegalArgumentException("加密强度异常");
        }
        PBEKeySpec spec = new PBEKeySpec(pwd, salt, iterations, 256);
        try {
            SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] kb = f.generateSecret(spec).getEncoded();
            return new SecretKeySpec(kb, "AES");
        } finally {
            spec.clearPassword();
        }
    }

    public static byte[] encrypt(SecretKey key, byte[] iv, byte[] plain) throws Exception {
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
        return c.doFinal(plain);
    }

    public static byte[] decrypt(SecretKey key, byte[] iv, byte[] ct) throws Exception {
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
        return c.doFinal(ct);
    }

    /** 生成 .yindun V2 文件内容 */
    public static byte[] writeYindun(String json, String pwd) throws Exception {
        byte[] salt = random(SALT_LEN);
        SecretKey key = deriveKey(pwd.toCharArray(), salt, ITERATIONS);
        byte[] iv = random(IV_LEN);
        byte[] ct = encrypt(key, iv, json.getBytes("UTF-8"));
        int padLen = RND.nextInt(2048);
        byte[] pad = random(padLen);
        byte[] out = new byte[48 + ct.length + padLen];
        System.arraycopy(random(16), 0, out, 0, 16);       // 魔数（随机，不校验）
        System.arraycopy(salt, 0, out, 16, 16);
        System.arraycopy(iv, 0, out, 32, 12);
        int len = ct.length;
        out[44] = (byte) ((len >>> 24) & 0xff);
        out[45] = (byte) ((len >>> 16) & 0xff);
        out[46] = (byte) ((len >>> 8) & 0xff);
        out[47] = (byte) (len & 0xff);
        System.arraycopy(ct, 0, out, 48, ct.length);
        System.arraycopy(pad, 0, out, 48 + ct.length, padLen);
        return out;
    }

    /** 读取 .yindun V2，返回 JSON 明文 */
    public static String readYindun(byte[] arr, String pwd) throws Exception {
        if (arr == null || arr.length < 48) throw new Exception("文件损坏或不是隐盾备份");
        byte[] salt = new byte[16], iv = new byte[12];
        System.arraycopy(arr, 16, salt, 0, 16);
        System.arraycopy(arr, 32, iv, 0, 12);
        int len = ((arr[44] & 0xff) << 24) | ((arr[45] & 0xff) << 16)
                | ((arr[46] & 0xff) << 8) | (arr[47] & 0xff);
        if (len <= 0 || 48L + len > arr.length) throw new Exception("文件损坏（密文长度异常）");
        byte[] ct = new byte[len];
        System.arraycopy(arr, 48, ct, 0, len);
        SecretKey key = deriveKey(pwd.toCharArray(), salt, ITERATIONS);
        try {
            return new String(decrypt(key, iv, ct), "UTF-8");
        } catch (javax.crypto.AEADBadTagException e) {
            throw new Exception("密码错误或文件已损坏");
        }
    }

    public static String b64(byte[] b) { return Base64.getEncoder().encodeToString(b); }
    public static byte[] unb64(String s) { return Base64.getDecoder().decode(s); }
}
