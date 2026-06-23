package com.miniengine.history;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * SEARCH HISTORY -- bonus "Search history" pada requirement.
 *
 * Diimplementasikan dengan LinkedList yang dipakai seperti stack:
 * pencarian terbaru selalu ditambahkan di posisi paling depan (addFirst),
 * sehingga ketika ditampilkan, riwayat paling baru muncul paling atas.
 * Ukuran dibatasi (maxSize) agar riwayat tidak membesar tanpa batas.
 */
public class SearchHistory {

    private final LinkedList<String> history;
    private final int maxSize;

    public SearchHistory(int maxSize) {
        this.history = new LinkedList<>();
        this.maxSize = maxSize;
    }

    public void add(String query) {
        if (query == null) return;
        String trimmed = query.trim();
        if (trimmed.isEmpty()) return;

        history.remove(trimmed); // hindari duplikat, pindahkan ke paling atas
        history.addFirst(trimmed);

        while (history.size() > maxSize) {
            history.removeLast();
        }
    }

    public List<String> getHistory() {
        return new ArrayList<>(history);
    }

    public void clear() {
        history.clear();
    }
}
