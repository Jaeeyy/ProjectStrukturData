package com.miniengine.structure;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * TRIE -- dipakai untuk fitur "Output: Autocomplete" dan bonus "Keyword suggestions".
 *
 * Setiap karakter dari sebuah kata direpresentasikan sebagai satu node.
 * Pencarian kata berdasarkan prefix (awalan) bisa dilakukan dalam waktu
 * proporsional terhadap panjang prefix, lalu menyusuri seluruh cabang di bawahnya.
 *
 * Field `frequency` di setiap kata dipakai untuk melacak seberapa sering
 * kata tersebut dicari, sehingga saran yang ditampilkan bisa diurutkan
 * berdasarkan kata yang paling populer dicari (bonus: keyword suggestion).
 */
public class Trie {

    private static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        boolean isEndOfWord = false;
        int frequency = 0;
    }

    private final TrieNode root = new TrieNode();

    public void insert(String word) {
        if (word == null || word.isEmpty()) return;
        TrieNode current = root;
        for (char c : word.toCharArray()) {
            current = current.children.computeIfAbsent(c, k -> new TrieNode());
        }
        current.isEndOfWord = true;
    }

    /** Dipanggil setiap kali sebuah kata digunakan dalam pencarian, untuk melacak popularitas. */
    public void recordUsage(String word) {
        TrieNode node = findNode(word);
        if (node != null && node.isEndOfWord) {
            node.frequency++;
        }
    }

    public boolean contains(String word) {
        TrieNode node = findNode(word);
        return node != null && node.isEndOfWord;
    }

    private TrieNode findNode(String prefix) {
        TrieNode current = root;
        for (char c : prefix.toCharArray()) {
            current = current.children.get(c);
            if (current == null) return null;
        }
        return current;
    }

    /**
     * Autocomplete: mengembalikan semua kata pada vocabulary yang berawalan `prefix`,
     * diurutkan dari yang paling sering dicari (frequency tertinggi), lalu alfabetis.
     */
    public List<String> getSuggestions(String prefix, int limit) {
        List<String> results = new ArrayList<>();
        if (prefix == null || prefix.isEmpty()) return results;

        TrieNode node = findNode(prefix.toLowerCase());
        if (node == null) return results;

        List<Map.Entry<String, Integer>> collected = new ArrayList<>();
        collectWords(node, new StringBuilder(prefix.toLowerCase()), collected);
        collected.sort((a, b) -> {
            int cmp = b.getValue().compareTo(a.getValue());
            if (cmp != 0) return cmp;
            return a.getKey().compareTo(b.getKey());
        });

        for (Map.Entry<String, Integer> entry : collected) {
            results.add(entry.getKey());
            if (results.size() >= limit) break;
        }
        return results;
    }

    private void collectWords(TrieNode node, StringBuilder prefix, List<Map.Entry<String, Integer>> out) {
        if (node.isEndOfWord) {
            out.add(new AbstractMap.SimpleEntry<>(prefix.toString(), node.frequency));
        }
        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            prefix.append(entry.getKey());
            collectWords(entry.getValue(), prefix, out);
            prefix.deleteCharAt(prefix.length() - 1);
        }
    }
}
