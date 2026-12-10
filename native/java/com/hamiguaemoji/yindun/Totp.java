package com.hamiguaemoji.yindun;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** TOTP（RFC 6238）：纯本地算验证码，不需要网络 */
public final class Totp {

    private static final String B32 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

    private Totp() {}

    /** 从 otpauth:// 链接里提取 secret */
    public static String extractSecret(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.startsWith("otpauth://")) {
            int i = s.toUpperCase().indexOf("SECRET=");
            if (i < 0) return "";
            String v = s.substring(i + 7);
            int amp = v.indexOf('&');
            if (amp > 0) v = v.substring(0, amp);
            return v.replace(" ", "").toUpperCase();
        }
        return s.replace(" ", "").toUpperCase();
    }

    public static byte[] base32(String s) {
        s = s.replace("=", "").replace(" ", "").toUpperCase();
        int bits = 0, value = 0, idx = 0;
        byte[] out = new byte[s.length() * 5 / 8];
        for (int i = 0; i < s.length(); i++) {
            int v = B32.indexOf(s.charAt(i));
            if (v < 0) continue;
            value = (value << 5) | v;
            bits += 5;
            if (bits >= 8) {
                out[idx++] = (byte) ((value >>> (bits - 8)) & 0xFF);
                bits -= 8;
            }
        }
        byte[] res = new byte[idx];
        System.arraycopy(out, 0, res, 0, idx);
        return res;
    }

    /** 六位验证码；secret 不合法时返回空串 */
    public static String code(String secret, long timeMillis) {
        try {
            byte[] key = base32(extractSecret(secret));
            if (key.length == 0) return "";
            long step = timeMillis / 1000L / 30L;
            byte[] msg = new byte[8];
            for (int i = 7; i >= 0; i--) {
                msg[i] = (byte) (step & 0xFF);
                step >>>= 8;
            }
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] h = mac.doFinal(msg);
            int off = h[h.length - 1] & 0x0F;
            int bin = ((h[off] & 0x7F) << 24) | ((h[off + 1] & 0xFF) << 16)
                    | ((h[off + 2] & 0xFF) << 8) | (h[off + 3] & 0xFF);
            return String.format("%06d", bin % 1000000);
        } catch (Exception e) {
            return "";
        }
    }

    /** 当前 30 秒窗口剩余秒数 */
    public static int remainSeconds(long timeMillis) {
        return (int) (30 - (timeMillis / 1000L) % 30);
    }
}
