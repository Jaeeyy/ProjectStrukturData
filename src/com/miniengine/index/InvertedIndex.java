package com.miniengine.index;

import com.miniengine.model.Document;
import com.miniengine.util.TextUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * INVERTED INDEX -- ini bagian "HashMap (keyword -> document)" pada requirement.
 *
 * index   : HashMap<String, Set<Integer>>  -> setiap kata kunci dipetakan ke
 *           kumpulan ID dokumen yang mengandung kata tersebut.
 * documents : HashMap<Integer, Document>   -> menyimpan dokumen aktual berdasarkan ID.
 *
 * Struktur ini membuat pencarian dokumen yang mengandung sebuah kata menjadi O(1)
 * (sesuai requirement "search engine must be fast (hashing)").
 */
public class InvertedIndex {

    private final Map<String, Set<Integer>> index;
    private final Map<Integer, Document> documents;
    private int nextId;

    public InvertedIndex() {
        this.index = new HashMap<>();
        this.documents = new HashMap<>();
        this.nextId = 1;
    }

    public Document addDocument(String title, String content) {
        int id = nextId++;
        Document doc = new Document(id, title, content);

        List<String> titleTokens = TextUtils.tokenize(title);
        List<String> contentTokens = TextUtils.tokenize(content);
        for (String t : titleTokens) doc.addTerm(t);
        for (String t : contentTokens) doc.addTerm(t);

        for (String term : doc.getTermFrequency().keySet()) {
            index.computeIfAbsent(term, k -> new HashSet<>()).add(id);
        }
        documents.put(id, doc);
        return doc;
    }

    public boolean removeDocument(int id) {
        Document doc = documents.remove(id);
        if (doc == null) return false;
        for (String term : doc.getTermFrequency().keySet()) {
            Set<Integer> ids = index.get(term);
            if (ids != null) {
                ids.remove(id);
                if (ids.isEmpty()) index.remove(term);
            }
        }
        return true;
    }

    /** Mengambil semua ID dokumen yang mengandung term tertentu (lookup HashMap, O(1)). */
    public Set<Integer> getDocumentsContaining(String term) {
        return index.getOrDefault(term, Collections.emptySet());
    }

    public Document getDocument(int id) {
        return documents.get(id);
    }

    public Map<Integer, Document> getAllDocuments() {
        return documents;
    }

    public int getDocumentCount() {
        return documents.size();
    }

    public Set<String> getVocabulary() {
        return index.keySet();
    }
}
