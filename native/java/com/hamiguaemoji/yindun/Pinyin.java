package com.hamiguaemoji.yindun;

import android.content.Context;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

/** 中文↔拼音搜索：内置两万常用汉字的首读音表（res/raw/pinyin.txt，约 164 KB） */
public final class Pinyin {

    private static final Map<Character, String> table = new HashMap<>();
    private static final Map<String, String[]> cache = new HashMap<>();
    private static boolean loaded = false;

    private Pinyin() {}

    public static synchronized void init(Context c) {
        if (loaded) return;
        loaded = true;
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(c.getResources().openRawResource(R.raw.pinyin), "UTF-8"))) {
            String line;
            while ((line = r.readLine()) != null) {
                int tab = line.indexOf('\t');
                if (tab != 1) continue;
                table.put(line.charAt(0), line.substring(2));
            }
        } catch (Exception ignore) {
        }
    }

    /** 返回 {全拼, 首字母} */
    private static String[] of(String text) {
        String[] hit = cache.get(text);
        if (hit != null) return hit;
        StringBuilder full = new StringBuilder();
        StringBuilder first = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            String py = table.get(ch);
            if (py == null) {
                if (ch < 128) {
                    full.append(Character.toLowerCase(ch));
                    first.append(Character.toLowerCase(ch));
                }
                continue;
            }
            full.append(py);
            first.append(py.charAt(0));
        }
        hit = new String[]{full.toString(), first.toString()};
        if (cache.size() < 4000) cache.put(text, hit);
        return hit;
    }

    /** query 全是英文/数字时按拼音匹配，否则交给普通包含匹配 */
    public static boolean isAsciiQuery(String q) {
        for (int i = 0; i < q.length(); i++) {
            char c = q.charAt(i);
            if (c > 127) return false;
        }
        return true;
    }

    public static boolean matches(String text, String q) {
        if (text == null || text.isEmpty() || q == null || q.isEmpty()) return false;
        if (text.toLowerCase().contains(q)) return true;
        if (!loaded || !isAsciiQuery(q)) return false;
        String[] py = of(text);
        return py[0].contains(q) || py[1].contains(q);
    }
}
