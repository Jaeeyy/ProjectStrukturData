package com.miniengine.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Merepresentasikan satu dokumen di dalam search engine.
 * Menyimpan judul, isi, dan term frequency (jumlah kemunculan setiap kata)
 * yang akan dipakai oleh TFIDFEngine untuk menghitung skor relevansi.
 */
public class Document {

    private final int id;
    private final String title;
    private final String content;
    private final Map<String, Integer> termFrequency;
    private int totalTerms;

    public Document(int id, String title, String content) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.termFrequency = new HashMap<>();
        this.totalTerms = 0;
    }

    /** Menambahkan satu kemunculan term ke dalam dokumen ini (dipanggil saat indexing). */
    public void addTerm(String term) {
        termFrequency.merge(term, 1, Integer::sum);
        totalTerms++;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public Map<String, Integer> getTermFrequency() {
        return termFrequency;
    }

    public int getTotalTerms() {
        return totalTerms;
    }

    public int getTermCount(String term) {
        return termFrequency.getOrDefault(term, 0);
    }

    /** Cuplikan isi dokumen untuk ditampilkan di hasil pencarian. */
    public String getSnippet(int maxLength) {
        String oneLine = content.replaceAll("\\s+", " ").trim();
        if (oneLine.length() <= maxLength) return oneLine;
        return oneLine.substring(0, maxLength) + "...";
    }
}
