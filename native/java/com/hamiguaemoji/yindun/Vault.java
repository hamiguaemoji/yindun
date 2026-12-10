package com.hamiguaemoji.yindun;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 保险库：加载 / 解锁 / 保存 / 改密码 */
public final class Vault {

    public final Store store;
    public int iterations = Crypto.ITERATIONS;
    public byte[] salt;
    public byte[] iv;
    public byte[] ct;
    public String saltB64, ivB64, ctB64;
    public List<Map<String, Object>> entries = new ArrayList<>();
    public javax.crypto.SecretKey key;

    public Vault(Store store) { this.store = store; }

    public boolean exists() { return store.hasVault(); }

    /** 从本地读回 meta（不解密） */
    public boolean loadMeta() throws Exception {
        String raw = store.readVault();
        if (raw == null) return false;
        Map<String, Object> m = Json.parseObject(raw);
        String s = Json.s(m, "s"), i = Json.s(m, "i"), d = Json.s(m, "d");
        if (s.isEmpty() || i.isEmpty() || d.isEmpty()) throw new Exception("本地数据已损坏");
        iterations = (int) Json.l(m, "it", Crypto.ITERATIONS);
        if (iterations < Crypto.MIN_ITER || iterations > Crypto.MAX_ITER) throw new Exception("加密强度异常");
        saltB64 = s; ivB64 = i; ctB64 = d;
        salt = Crypto.unb64(s); iv = Crypto.unb64(i); ct = Crypto.unb64(d);
        return true;
    }

    public void unlock(String pwd) throws Exception {
        key = Crypto.deriveKey(pwd.toCharArray(), salt, iterations);
        byte[] pt;
        try {
            pt = Crypto.decrypt(key, iv, ct);
        } catch (javax.crypto.AEADBadTagException e) {
            throw new Exception("主密码错误（或本地数据已损坏）");
        }
        String json = new String(pt, "UTF-8");
        Map<String, Object> root = Json.parseObject(json);
        entries = new ArrayList<>();
        Object arr = root.get("entries");
        if (arr instanceof List) {
            for (Object o : (List<?>) arr) {
                if (o instanceof Map) {
                    @SuppressWarnings("unchecked") Map<String, Object> e = (Map<String, Object>) o;
                    entries.add(e);
                }
            }
        }
    }

    /** 首次建库 */
    public void create(String pwd) throws Exception {
        salt = Crypto.random(Crypto.SALT_LEN);
        iterations = Crypto.ITERATIONS;
        key = Crypto.deriveKey(pwd.toCharArray(), salt, iterations);
        entries = new ArrayList<>();
        save();
    }

    public void save() throws Exception {
        if (key == null) throw new Exception("保险库未解锁");
        iv = Crypto.random(Crypto.IV_LEN);
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("entries", new ArrayList<Object>(entries));
        byte[] pt = Json.write(root).getBytes("UTF-8");
        ct = Crypto.encrypt(key, iv, pt);
        saltB64 = Crypto.b64(salt);
        ivB64 = Crypto.b64(iv);
        ctB64 = Crypto.b64(ct);
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("v", 1L);
        meta.put("it", (long) iterations);
        meta.put("s", saltB64);
        meta.put("i", ivB64);
        meta.put("d", ctB64);
        store.writeVault(Json.write(meta));
    }

    /** 已解锁状态下直接换凭据（不需要旧凭据），用于切换解锁方式 */
    public void rekey(String newCred) throws Exception {
        if (key == null) throw new Exception("保险库未解锁");
        salt = Crypto.random(Crypto.SALT_LEN);
        iterations = Crypto.ITERATIONS;
        key = Crypto.deriveKey(newCred.toCharArray(), salt, iterations);
        save();
    }

    public void changePassword(String oldPwd, String newPwd) throws Exception {
        unlock(oldPwd);
        salt = Crypto.random(Crypto.SALT_LEN);
        iterations = Crypto.ITERATIONS;
        key = Crypto.deriveKey(newPwd.toCharArray(), salt, iterations);
        save();
    }

    public String exportJson() { return Json.write(root()); }

    private Map<String, Object> root() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("entries", new ArrayList<Object>(entries));
        return r;
    }

    /** 导入：合并 entries（按 id 去重） */
    public int importJson(String json) throws Exception {
        Map<String, Object> root = Json.parseObject(json);
        Object arr = root.get("entries");
        if (!(arr instanceof List)) throw new Exception("备份里没有记录");
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (Map<String, Object> e : entries) ids.add(Json.s(e, "id"));
        int added = 0;
        for (Object o : (List<?>) arr) {
            if (!(o instanceof Map)) continue;
            @SuppressWarnings("unchecked") Map<String, Object> e = (Map<String, Object>) o;
            String id = Json.s(e, "id");
            if (id.isEmpty() || ids.contains(id)) continue;
            ids.add(id);
            entries.add(e);
            added++;
        }
        if (added > 0) save();
        return added;
    }

    /** 生成 .yindun 文件字节 */
    public byte[] exportYindun(String backupPwd) throws Exception {
        return Crypto.writeYindun(exportJson(), backupPwd);
    }

    public static String readYindunJson(byte[] file, String pwd) throws Exception {
        return Crypto.readYindun(file, pwd);
    }

    /** 搜索：平台 / 账号 / 备注 */
    public List<Map<String, Object>> search(String q) {
        if (q == null || q.trim().isEmpty()) return entries;
        String k = q.trim().toLowerCase();
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> e : entries) {
            String p = Json.s(e, "platform").toLowerCase();
            String a = Json.s(e, "account").toLowerCase();
            String n = Json.s(e, "note").toLowerCase();
            if (p.contains(k) || a.contains(k) || n.contains(k)
                    || Pinyin.matches(Json.s(e, "platform"), k)
                    || Pinyin.matches(Json.s(e, "account"), k)
                    || Pinyin.matches(Json.s(e, "note"), k)) out.add(e);
        }
        return out;
    }
}
