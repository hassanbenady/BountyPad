package com.example.bountypad.model;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Conversions locales utiles pour analyser une requete ou un parametre (aucun reseau). */
public class Encoder {

    public static final String[] OPERATIONS = {"URL encoder", "URL décoder", "Base64 encoder", "Base64 décoder",
            "Hex encoder", "Hex décoder", "SHA-256", "SHA-1", "MD5"};

    private static final String B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";

    /** Applique l'operation d'index donne ; renvoie un message d'erreur lisible si l'entree est invalide. */
    public static String run(int op, String in) {
        try {
            switch (op) {
                case 0: return urlEncode(in);
                case 1: return urlDecode(in);
                case 2: return base64Encode(in.getBytes(StandardCharsets.UTF_8));
                case 3: return new String(base64Decode(in), StandardCharsets.UTF_8);
                case 4: return hexEncode(in.getBytes(StandardCharsets.UTF_8));
                case 5: return new String(hexDecode(in), StandardCharsets.UTF_8);
                case 6: return hash("SHA-256", in);
                case 7: return hash("SHA-1", in);
                case 8: return hash("MD5", in);
                default: return "";
            }
        } catch (Exception e) {
            return "Entrée invalide pour cette opération.";
        }
    }

    public static String urlEncode(String s) throws Exception {
        return java.net.URLEncoder.encode(s, "UTF-8").replace("+", "%20");
    }

    public static String urlDecode(String s) throws Exception {
        return java.net.URLDecoder.decode(s.replace("+", "%2B"), "UTF-8");
    }

    public static String base64Encode(byte[] d) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < d.length; i += 3) {
            int b0 = d[i] & 0xFF, b1 = i + 1 < d.length ? d[i + 1] & 0xFF : 0, b2 = i + 2 < d.length ? d[i + 2] & 0xFF : 0;
            sb.append(B64.charAt(b0 >> 2)).append(B64.charAt(((b0 & 3) << 4) | (b1 >> 4)));
            sb.append(i + 1 < d.length ? B64.charAt(((b1 & 15) << 2) | (b2 >> 6)) : '=');
            sb.append(i + 2 < d.length ? B64.charAt(b2 & 63) : '=');
        }
        return sb.toString();
    }

    public static byte[] base64Decode(String s) {
        String t = s.replaceAll("\\s", "").replace('-', '+').replace('_', '/');   // accepte aussi Base64URL
        while (t.endsWith("=")) t = t.substring(0, t.length() - 1);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int buf = 0, bits = 0;
        for (char ch : t.toCharArray()) {
            int v = B64.indexOf(ch);
            if (v < 0) throw new IllegalArgumentException("caractere invalide");
            buf = (buf << 6) | v;
            bits += 6;
            if (bits >= 8) { bits -= 8; out.write((buf >> bits) & 0xFF); }
        }
        return out.toByteArray();
    }

    public static String hexEncode(byte[] d) {
        StringBuilder sb = new StringBuilder();
        for (byte b : d) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    public static byte[] hexDecode(String s) {
        String t = s.replaceAll("[\\s:]|0x", "");
        if (t.length() % 2 != 0) throw new IllegalArgumentException("longueur impaire");
        byte[] out = new byte[t.length() / 2];
        for (int i = 0; i < out.length; i++) out[i] = (byte) Integer.parseInt(t.substring(2 * i, 2 * i + 2), 16);
        return out;
    }

    public static String hash(String algo, String s) throws Exception {
        return hexEncode(MessageDigest.getInstance(algo).digest(s.getBytes(StandardCharsets.UTF_8)));
    }
}
