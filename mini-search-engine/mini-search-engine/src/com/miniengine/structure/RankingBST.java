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

        Node(double score, int docId) {
            this.score = score;
            this.docIds = new ArrayList<>();
            this.docIds.add(docId);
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
        if (Double.compare(score, node.score) == 0) {
            node.docIds.add(docId);
        } else if (score < node.score) {
            node.left = insertRec(node.left, docId, score);
        } else {
            node.right = insertRec(node.right, docId, score);
        }
        return node;
    }

    /** Mengembalikan hasil terurut menurun (skor tertinggi di paling atas / ranking #1). */
    public List<ResultItem> getRankedResults() {
        List<ResultItem> result = new ArrayList<>();
        reverseInOrder(root, result);
        return result;
    }

    private void reverseInOrder(Node node, List<ResultItem> result) {
        if (node == null) return;
        reverseInOrder(node.right, result);
        for (int docId : node.docIds) {
            result.add(new ResultItem(docId, node.score));
        }
        reverseInOrder(node.left, result);
    }
}
