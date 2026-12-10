package com.hamiguaemoji.yindun;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 第三方格式互导：8 种 CSV 导出 + 8 种导入源解析（纯本地，不联网） */
public final class ThirdParty {

    /** 导出格式：id 用于界面，header 是该格式的真实表头 */
    public static final String[][] FORMATS = {
            {"chrome", "Chrome / Edge", "name,url,username,password,note"},
            {"bitwarden", "Bitwarden", "folder,favorite,type,name,notes,fields,reprompt,login_uri,login_username,login_password,login_totp"},
            {"onepassword", "1Password", "Title,Url,Username,Password,OTPAuth,Notes"},
            {"lastpass", "LastPass", "url,username,password,totp,extra,name,grouping,fav"},
            {"firefox", "Firefox", "url,username,password,httpRealm,formActionOrigin,guid,timeCreated,timeLastUsed,timePasswordChanged"},
            {"safari", "Safari", "Title,URL,Username,Password,Notes"},
            {"nordpass", "NordPass", "name,url,username,password,note"},
            {"keepass", "KeePass", "Account,Login Name,Password,Web Site,Comments"}
    };

    private ThirdParty() {}

    // ───────────────────────── 导出 ─────────────────────────

    public static String exportCsv(List<Map<String, Object>> entries, String formatId) {
        String fmt = formatId == null ? "chrome" : formatId;
        StringBuilder sb = new StringBuilder();
        switch (fmt) {
            case "bitwarden":
                sb.append(FORMATS[1][2]).append('\n');
                for (Map<String, Object> e : entries) {
                    sb.append(row("", "0", "login", s(e, "platform"), s(e, "note"), "", "0",
                            "https://" + domain(s(e, "platform")),
                            s(e, "account"), s(e, "password"), s(e, "totp")));
                }
                break;
            case "onepassword":
                sb.append(FORMATS[2][2]).append('\n');
                for (Map<String, Object> e : entries) {
                    sb.append(row("", "https://" + domain(s(e, "platform")), s(e, "account"),
                            s(e, "password"), s(e, "totp"), s(e, "note")));
                }
                break;
            case "lastpass":
                sb.append(FORMATS[3][2]).append('\n');
                for (Map<String, Object> e : entries) {
                    sb.append(row("https://" + domain(s(e, "platform")), s(e, "account"),
                            s(e, "password"), s(e, "totp"), s(e, "note"), s(e, "platform"), "", "0"));
                }
                break;
            case "firefox":
                sb.append(FORMATS[4][2]).append('\n');
                for (Map<String, Object> e : entries) {
                    sb.append(row("https://" + domain(s(e, "platform")), s(e, "account"),
                            s(e, "password"), "", "", "", "", "", ""));
                }
                break;
            case "safari":
                sb.append(FORMATS[5][2]).append('\n');
                for (Map<String, Object> e : entries) {
                    sb.append(row(s(e, "platform"), "https://" + domain(s(e, "platform")),
                            s(e, "account"), s(e, "password"), s(e, "note")));
                }
                break;
            case "nordpass":
                sb.append(FORMATS[6][2]).append('\n');
                for (Map<String, Object> e : entries) {
                    sb.append(row(s(e, "platform"), "https://" + domain(s(e, "platform")),
                            s(e, "account"), s(e, "password"), s(e, "note")));
                }
                break;
            case "keepass":
                sb.append(FORMATS[7][2]).append('\n');
                for (Map<String, Object> e : entries) {
                    sb.append(row(s(e, "platform"), s(e, "account"), s(e, "password"),
                            "https://" + domain(s(e, "platform")), s(e, "note")));
                }
                break;
            default: // chrome / edge
                sb.append(FORMATS[0][2]).append('\n');
                for (Map<String, Object> e : entries) {
                    sb.append(row(s(e, "platform"), "https://" + domain(s(e, "platform")),
                            s(e, "account"), s(e, "password"), s(e, "note")));
                }
        }
        return sb.toString();
    }

    /** 生成默认文件名 */
    public static String fileNameFor(String formatId) {
        String id = formatId == null ? "chrome" : formatId;
        return "隐盾导出_" + id + "_" + System.currentTimeMillis() + ".csv";
    }

    // ───────────────────────── 导入 ─────────────────────────

    /** 解析导入文本，返回新增记录数（已按平台+账号去重） */
    public static int importText(Vault vault, String content) throws Exception {
        if (content == null) throw new Exception("文件是空的");
        String text = content.replace("\uFEFF", "").trim();
        if (text.isEmpty()) throw new Exception("文件是空的");

        List<Map<String, Object>> rows;
        if (text.startsWith("ACCOUNTBOX_JSON_13")) {
            rows = parseAccountBox(text);
        } else if (text.startsWith("{") || text.startsWith("[")) {
            rows = parseGenericJson(text);
        } else {
            rows = parseCsv(text);
        }
        if (rows.isEmpty()) throw new Exception("没解析出任何记录，检查一下文件格式");

        java.util.Set<String> seen = new java.util.HashSet<>();
        for (Map<String, Object> e : vault.entries) {
            seen.add(key(s(e, "platform"), s(e, "account")));
        }
        int added = 0;
        for (Map<String, Object> r : rows) {
            String k = key(s(r, "platform"), s(r, "account"));
            if (k.equals("|") || seen.contains(k)) continue;
            seen.add(k);
            Map<String, Object> e = new LinkedHashMap<>();
            e.put("id", "e" + System.currentTimeMillis() + (int) (Math.random() * 10000));
            e.put("createdAt", System.currentTimeMillis());
            e.put("platform", s(r, "platform"));
            e.put("account", s(r, "account"));
            e.put("password", s(r, "password"));
            e.put("totp", s(r, "totp"));
            e.put("note", s(r, "note"));
            vault.entries.add(e);
            added++;
        }
        if (added > 0) vault.save();
        return added;
    }

    // 账号本子：首行版本标记 + 第二行 JSON
    private static List<Map<String, Object>> parseAccountBox(String text) throws Exception {
        int nl = text.indexOf('\n');
        if (nl < 0) throw new Exception("账号本子文件格式不对");
        String json = text.substring(nl + 1).trim();
        Map<String, Object> root = Json.parseObject(json);
        List<Map<String, Object>> out = new ArrayList<>();
        Object list = root.get("accountItemList");
        if (!(list instanceof List)) throw new Exception("账号本子文件里没有记录");
        for (Object o : (List<?>) list) {
            if (!(o instanceof Map)) continue;
            Map<?, ?> m = (Map<?, ?>) o;
            String name = str(m.get("itemName"));
            Object items = m.get("itemValue");
            String account = "", password = "", note = "";
            if (items instanceof List) {
                for (Object it : (List<?>) items) {
                    if (!(it instanceof Map)) continue;
                    Map<?, ?> im = (Map<?, ?>) it;
                    String label = str(im.get("itemLabel")).toLowerCase();
                    String value = str(im.get("itemValue"));
                    if (label.contains("账号") || label.contains("account") || label.contains("邮箱")) account = value;
                    else if (label.contains("密码") || label.contains("password")) password = value;
                    else if (!value.isEmpty()) note = note.isEmpty() ? value : note + " " + value;
                }
            }
            Map<String, Object> e = new LinkedHashMap<>();
            e.put("platform", name);
            e.put("account", account);
            e.put("password", password);
            e.put("totp", "");
            e.put("note", note);
            if (!name.isEmpty()) out.add(e);
        }
        return out;
    }

    private static List<Map<String, Object>> parseGenericJson(String text) throws Exception {
        List<Map<String, Object>> out = new ArrayList<>();
        Object parsed = Json.parseObject(text);
        List<?> list = null;
        if (parsed instanceof List) list = (List<?>) parsed;
        else {
            Map<String, Object> m = Json.parseObject(text);
            for (String k : new String[]{"entries", "items", "accounts", "data"}) {
                Object v = m.get(k);
                if (v instanceof List) { list = (List<?>) v; break; }
            }
        }
        if (list == null) throw new Exception("JSON 里找不到记录数组");
        for (Object o : list) {
            if (!(o instanceof Map)) continue;
            Map<?, ?> m = (Map<?, ?>) o;
            Map<String, Object> e = new LinkedHashMap<>();
            e.put("platform", first(m, "platform", "name", "title", "itemName"));
            e.put("account", first(m, "account", "username", "login", "user"));
            e.put("password", first(m, "password", "pass", "pwd"));
            e.put("totp", first(m, "totp", "otp", "secret"));
            e.put("note", first(m, "note", "notes", "remark", "comment"));
            if (!s(e, "platform").isEmpty() || !s(e, "account").isEmpty()) out.add(e);
        }
        return out;
    }

    private static List<Map<String, Object>> parseCsv(String text) {
        List<String[]> rows = splitCsv(text);
        List<Map<String, Object>> out = new ArrayList<>();
        if (rows.isEmpty()) return out;

        String[] head = rows.get(0);
        int iName = -1, iUser = -1, iPass = -1, iNote = -1, iTotp = -1, iUrl = -1;
        for (int i = 0; i < head.length; i++) {
            String h = head[i].trim().toLowerCase();
            if (iName < 0 && (h.equals("name") || h.equals("title") || h.equals("account")
                    || h.equals("平台") || h.equals("名称"))) iName = i;
            if (iUser < 0 && (h.equals("username") || h.equals("login name") || h.equals("login_username")
                    || h.equals("账号") || h.equals("用户名") || h.equals("账户"))) iUser = i;
            if (iPass < 0 && (h.equals("password") || h.equals("login_password") || h.equals("密码")))
                iPass = i;
            if (iNote < 0 && (h.equals("note") || h.equals("notes") || h.equals("comments")
                    || h.equals("extra") || h.equals("备注"))) iNote = i;
            if (iTotp < 0 && (h.equals("totp") || h.equals("otpauth") || h.equals("otp"))) iTotp = i;
            if (iUrl < 0 && (h.equals("url") || h.equals("login_uri") || h.equals("web site")
                    || h.equals("website") || h.equals("链接"))) iUrl = i;
        }
        if (iPass < 0 && iUser < 0) return out; // 不是密码表格

        for (int r = 1; r < rows.size(); r++) {
            String[] c = rows.get(r);
            String name = cell(c, iName);
            String url = cell(c, iUrl);
            if (name.isEmpty()) name = hostOf(url);
            Map<String, Object> e = new LinkedHashMap<>();
            e.put("platform", name);
            e.put("account", cell(c, iUser));
            e.put("password", cell(c, iPass));
            e.put("totp", cell(c, iTotp));
            String note = cell(c, iNote);
            e.put("note", note);
            if (!name.isEmpty() || !cell(c, iUser).isEmpty()) out.add(e);
        }
        return out;
    }

    /** RFC4180 简化解析：支持双引号包裹、引号内逗号与换行 */
    static List<String[]> splitCsv(String text) {
        List<String[]> out = new ArrayList<>();
        List<String> cur = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean q = false;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (q) {
                if (ch == '"') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '"') { sb.append('"'); i++; }
                    else q = false;
                } else sb.append(ch);
            } else {
                if (ch == '"') q = true;
                else if (ch == ',') { cur.add(sb.toString()); sb.setLength(0); }
                else if (ch == '\n') { cur.add(sb.toString()); sb.setLength(0); out.add(cur.toArray(new String[0])); cur = new ArrayList<>(); }
                else if (ch != '\r') sb.append(ch);
            }
        }
        if (sb.length() > 0 || !cur.isEmpty()) {
            cur.add(sb.toString());
            out.add(cur.toArray(new String[0]));
        }
        return out;
    }

    // ───────────────────────── 小工具 ─────────────────────────

    private static String row(String... cells) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(esc(cells[i]));
        }
        return sb.append('\n').toString();
    }

    private static String esc(String v) {
        String s = v == null ? "" : v;
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static String s(Map<String, Object> m, String k) {
        Object v = m == null ? null : m.get(k);
        return v == null ? "" : String.valueOf(v);
    }

    private static String str(Object o) { return o == null ? "" : String.valueOf(o); }

    private static String cell(String[] row, int i) {
        if (i < 0 || i >= row.length) return "";
        return row[i] == null ? "" : row[i].trim();
    }

    private static String first(Map<?, ?> m, String... keys) {
        for (String k : keys) {
            Object v = m.get(k);
            if (v != null && !String.valueOf(v).isEmpty()) return String.valueOf(v);
        }
        return "";
    }

    private static String key(String platform, String account) {
        return (platform + "|" + account).toLowerCase();
    }

    /** 平台名 → 伪域名，供导出链接列使用 */
    private static String domain(String platform) {
        String p = platform == null ? "" : platform.trim().toLowerCase().replace(" ", "");
        if (p.isEmpty()) return "example.com";
        if (p.matches("[a-z0-9.-]+\\.[a-z]{2,}")) return p;
        return "account.local/" + p;
    }

    private static String hostOf(String url) {
        if (url == null) return "";
        String u = url.trim();
        int p = u.indexOf("://");
        if (p >= 0) u = u.substring(p + 3);
        int slash = u.indexOf('/');
        if (slash > 0) u = u.substring(0, slash);
        return u;
    }
}
