package com.miniengine.structure;

import java.util.ArrayList;
import java.util.List;

/**
 * RANKING TREE -- ini bagian "Tree (ranking / sorting)" pada requirement.
 *
 * Binary Search Tree sederhana yang menyimpan pasangan (skor TF-IDF, ID dokumen).
 * Node dibandingkan berdasarkan skor: skor lebih kecil ke kiri, lebih besar ke kanan.
 * Dokumen dengan skor sama disimpan dalam satu node (list docId).
 *
 * Untuk mendapatkan hasil terurut dari skor TERTINGGI ke TERENDAH (ranking),
 * kita lakukan reverse in-order traversal (kanan -> tengah -> kiri).
 */
public class RankingBST {

    /** Hasil ranking: pasangan id dokumen dan skornya. */
    public static class ResultItem {
        public final int docId;
        public final double score;

        public ResultItem(int docId, double score) {
            this.docId = docId;
            this.score = score;
        }
    }

    private static class Node {
        final double score;
        final List<Integer> docIds;
        Node left;
        Node right;
        int height; // Menyimpan tinggi node untuk kalkulasi keseimbangan pohon

        Node(double score, int docId) {
            this.score = score;
            this.docIds = new ArrayList<>();
            this.docIds.add(docId);
            this.height = 1;
        }
    }

    private Node root;

    public void insert(int docId, double score) {
        root = insertRec(root, docId, score);
    }

    private Node insertRec(Node node, int docId, double score) {
        if (node == null) {
            return new Node(score, docId);
        }

        // Optimasi 1: Pengelompokkan Skor Kembar (O(1) handling)
        if (Double.compare(score, node.score) == 0) {
            node.docIds.add(docId);
            return node;
        }

        if (score < node.score) {
            node.left = insertRec(node.left, docId, score);
        } else {
            node.right = insertRec(node.right, docId, score);
        }

        // Perbarui tinggi node setelah operasi insert selesai
        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));

        return node;
    }

    /** Mengembalikan hasil terurut menurun (skor tertinggi di paling atas / ranking #1). */
    public List<ResultItem> getRankedResults() {
        List<ResultItem> result = new ArrayList<>();

        // Optimasi 2: Lakukan balance check sebelum traversal dijalankan
        if (isSkewed(root)) {
            root = balanceTree();
        }

        reverseInOrder(root, result);
        return result;
    }

    // Melakukan traversal Kanan -> Tengah -> Kiri untuk mendapatkan urutan descending (skor tertinggi ke terendah)
    private void reverseInOrder(Node node, List<ResultItem> result) {
        if (node == null) return;

        reverseInOrder(node.right, result);

        // Masukkan semua dokumen yang memiliki skor relevansi yang sama
        for (int id : node.docIds) {
            result.add(new ResultItem(id, node.score));
        }

        reverseInOrder(node.left, result);
    }

    // --- FITUR UTILITY OPTIMASI UTK MENJAGA KINERJA POHON O(log N) ---

    private int getHeight(Node node) {
        return node == null ? 0 : node.height;
    }

    // Mendeteksi apakah balance factor timpang (pohon condong)
    private boolean isSkewed(Node node) {
        if (node == null) return false;
        int balance = getHeight(node.left) - getHeight(node.right);
        return Math.abs(balance) > 2; // Jika ketimpangan tinggi kiri & kanan lebih dari 2 tingkatan
    }

    // Membangun ulang pohon agar presisi seimbang secara struktural
    private Node balanceTree() {
        List<Node> nodes = new ArrayList<>();
        storeNodesInOrder(root, nodes);
        int n = nodes.size();
        return buildBalancedTreeRec(nodes, 0, n - 1);
    }

    private void storeNodesInOrder(Node node, List<Node> nodes) {
        if (node == null) return;
        storeNodesInOrder(node.left, nodes);
        nodes.add(node);
        storeNodesInOrder(node.right, nodes);
    }

    private Node buildBalancedTreeRec(List<Node> nodes, int start, int end) {
        if (start > end) return null;

        int mid = (start + end) / 2;
        Node node = nodes.get(mid);

        node.left = buildBalancedTreeRec(nodes, start, mid - 1);
        node.right = buildBalancedTreeRec(nodes, mid + 1, end);
        node.height = 1 + Math.max(getHeight(node.left), getHeight(node.right));

        return node;
    }
}
