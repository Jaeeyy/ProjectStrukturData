package com.miniengine.index;

import com.miniengine.model.Document;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Menghitung skor relevansi dokumen menggunakan rumus TF-IDF sederhana.
 *
 * TF  (Term Frequency)      = jumlah kemunculan term di dokumen / total term di dokumen
 * IDF (Inverse Doc Freq)    = log( (N + 1) / (df + 1) ) + 1   (pakai smoothing supaya tidak 0/negatif)
 * TF-IDF                    = TF * IDF
 *
 * Skor akhir sebuah dokumen terhadap query = jumlah TF-IDF dari semua term query.
 */
public class TFIDFEngine {

    private final InvertedIndex invertedIndex;

    public TFIDFEngine(InvertedIndex invertedIndex) {
        this.invertedIndex = invertedIndex;
    }

    public double tf(String term, Document doc) {
        if (doc.getTotalTerms() == 0) return 0.0;
        return (double) doc.getTermCount(term) / doc.getTotalTerms();
    }

    public double idf(String term) {
        int n = invertedIndex.getDocumentCount();
        int df = invertedIndex.getDocumentsContaining(term).size();
        return Math.log((double) (n + 1) / (df + 1)) + 1.0;
    }

    public double tfidf(String term, Document doc) {
        return tf(term, doc) * idf(term);
    }

    /** Skor relevansi dokumen terhadap seluruh kata pada query (dipakai untuk ranking). */
    public double scoreDocument(List<String> queryTerms, Document doc) {
        double score = 0.0;
        for (String term : queryTerms) {
            score += tfidf(term, doc);
        }
        return score;
    }

    /** Skor TF-IDF untuk setiap term yang ada pada satu dokumen (untuk ditampilkan sebagai output). */
    public Map<String, Double> getAllTermScores(Document doc) {
        Map<String, Double> scores = new HashMap<>();
        for (String term : doc.getTermFrequency().keySet()) {
            scores.put(term, tfidf(term, doc));
        }
        return scores;
    }
}
