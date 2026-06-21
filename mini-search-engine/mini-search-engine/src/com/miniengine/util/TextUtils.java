package com.miniengine.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Kumpulan fungsi bantu untuk memproses teks sebelum di-index / dicari.
 * Proses: lowercase -> buang karakter non alfanumerik -> split spasi -> buang stopword.
 */
public class TextUtils {

    // Daftar stopword sederhana (gabungan kata umum bahasa Indonesia & Inggris).
    // Boleh ditambah/dikurangi sesuai kebutuhan dataset kamu.
    private static final Set<String> STOPWORDS = new HashSet<>(Arrays.asList(
            "yang", "untuk", "pada", "ke", "para", "namun", "menurut", "antara", "dia", "dua",
            "ini", "itu", "dengan", "dari", "akan", "dan", "atau", "juga", "tidak", "ada",
            "adalah", "oleh", "sudah", "saat", "karena", "jika", "maka", "saja", "lebih",
            "masih", "harus", "bisa", "tersebut", "secara", "sebagai", "dalam", "kita", "kami",
            "saya", "anda", "mereka", "nya", "di", "ya", "satu",
            "the", "a", "an", "of", "to", "in", "on", "for", "is", "are", "was", "were", "be",
            "this", "that", "it", "and", "or", "with", "as", "at", "by", "from", "but", "not"
    ));

    private TextUtils() {
    }

    public static List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        if (text == null || text.isEmpty()) return tokens;

        String cleaned = text.toLowerCase().replaceAll("[^a-z0-9\\s]", " ");
        String[] rawTokens = cleaned.trim().split("\\s+");

        for (String t : rawTokens) {
            if (t.isEmpty()) continue;
            if (t.length() < 2) continue;
            if (STOPWORDS.contains(t)) continue;
            tokens.add(t);
        }
        return tokens;
    }
}
