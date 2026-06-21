package com.miniengine.ui;

import com.miniengine.history.SearchHistory;
import com.miniengine.index.InvertedIndex;
import com.miniengine.index.TFIDFEngine;
import com.miniengine.model.Document;
import com.miniengine.structure.RankingBST;
import com.miniengine.structure.Trie;
import com.miniengine.util.TextUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Jendela utama aplikasi Mini Search Engine.
 * Terdiri dari 3 tab: Dokumen (input), Cari (search + autocomplete + hasil), Riwayat (history).
 */
public class MainFrame extends JFrame {

    // ---- "backend" search engine ----
    private final InvertedIndex invertedIndex = new InvertedIndex();
    private final TFIDFEngine tfidfEngine = new TFIDFEngine(invertedIndex);
    private final Trie vocabularyTrie = new Trie();
    private final SearchHistory searchHistory = new SearchHistory(20);

    // ---- komponen tab Dokumen ----
    private JTextField titleField;
    private JTextArea contentArea;
    private DefaultListModel<String> documentListModel;
    private JList<String> documentList;
    private JLabel docCountLabel;

    // ---- komponen tab Cari ----
    private JTextField searchField;
    private DefaultListModel<String> suggestionListModel;
    private JList<String> suggestionList;
    private DefaultTableModel resultTableModel;
    private JTable resultTable;
    private JLabel resultInfoLabel;
    private List<RankingBST.ResultItem> lastResults = new ArrayList<>();
    private List<String> lastQueryTerms = new ArrayList<>();

    // ---- komponen tab Riwayat ----
    private DefaultListModel<String> historyListModel;
    private JList<String> historyList;

    private JTabbedPane tabbedPane;

    public MainFrame() {
        super("Mini Search Engine - Tugas Besar Struktur Data");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 680);
        setMinimumSize(new Dimension(820, 560));
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Dokumen", buildDocumentPanel());
        tabbedPane.addTab("Cari", buildSearchPanel());
        tabbedPane.addTab("Riwayat", buildHistoryPanel());
        add(tabbedPane);

        loadSampleDocuments();
    }

    // =========================================================
    // TAB 1: DOKUMEN
    // =========================================================
    private JPanel buildDocumentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // BorderLayout dipakai (bukan BoxLayout) agar baris judul & tombol tetap
        // berukuran pas (preferred height), sementara area isi dokumen yang melebar.
        JPanel formPanel = new JPanel(new BorderLayout(8, 8));

        JPanel titleRow = new JPanel(new BorderLayout(5, 5));
        titleRow.add(new JLabel("Judul Dokumen:"), BorderLayout.WEST);
        titleField = new JTextField();
        titleRow.add(titleField, BorderLayout.CENTER);
        JButton loadFileBtn = new JButton("Muat dari File .txt");
        loadFileBtn.addActionListener(e -> loadFromFile());
        titleRow.add(loadFileBtn, BorderLayout.EAST);

        contentArea = new JTextArea(12, 40);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setBorder(BorderFactory.createTitledBorder("Isi Dokumen"));

        JButton addBtn = new JButton("Tambah Dokumen ke Index");
        addBtn.addActionListener(e -> addDocumentFromForm());
        JPanel addBtnWrapper = new JPanel(new BorderLayout());
        addBtnWrapper.setBorder(new EmptyBorder(8, 0, 0, 0));
        addBtnWrapper.add(addBtn, BorderLayout.CENTER);

        formPanel.add(titleRow, BorderLayout.NORTH);
        formPanel.add(contentScroll, BorderLayout.CENTER);
        formPanel.add(addBtnWrapper, BorderLayout.SOUTH);

        documentListModel = new DefaultListModel<>();
        documentList = new JList<>(documentListModel);
        JScrollPane listScroll = new JScrollPane(documentList);
        listScroll.setBorder(BorderFactory.createTitledBorder("Daftar Dokumen Tersimpan"));
        listScroll.setPreferredSize(new Dimension(300, 0));

        docCountLabel = new JLabel("Total dokumen: 0");
        JButton deleteBtn = new JButton("Hapus Dokumen Terpilih");
        deleteBtn.addActionListener(e -> deleteSelectedDocument());

        JPanel rightBottom = new JPanel(new BorderLayout());
        rightBottom.add(docCountLabel, BorderLayout.WEST);
        rightBottom.add(deleteBtn, BorderLayout.EAST);

        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.add(listScroll, BorderLayout.CENTER);
        rightPanel.add(rightBottom, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formPanel, rightPanel);
        split.setResizeWeight(0.6);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void loadFromFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Text files", "txt"));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                String text = new String(Files.readAllBytes(file.toPath()));
                contentArea.setText(text);
                if (titleField.getText().trim().isEmpty()) {
                    String name = file.getName();
                    int dot = name.lastIndexOf('.');
                    titleField.setText(dot > 0 ? name.substring(0, dot) : name);
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal membaca file: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void addDocumentFromForm() {
        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();
        if (title.isEmpty() || content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul dan isi dokumen tidak boleh kosong.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Document doc = invertedIndex.addDocument(title, content);
        for (String term : doc.getTermFrequency().keySet()) {
            vocabularyTrie.insert(term);
        }
        documentListModel.addElement("#" + doc.getId() + " - " + doc.getTitle());
        docCountLabel.setText("Total dokumen: " + invertedIndex.getDocumentCount());
        titleField.setText("");
        contentArea.setText("");
    }

    private void deleteSelectedDocument() {
        int idx = documentList.getSelectedIndex();
        if (idx < 0) return;
        String entry = documentListModel.get(idx);
        int id = Integer.parseInt(entry.substring(1, entry.indexOf(" -")));
        invertedIndex.removeDocument(id);
        documentListModel.remove(idx);
        docCountLabel.setText("Total dokumen: " + invertedIndex.getDocumentCount());
    }

    // =========================================================
    // TAB 2: CARI
    // =========================================================
    private JPanel buildSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        searchField = new JTextField();
        searchField.setFont(searchField.getFont().deriveFont(16f));
        JButton searchBtn = new JButton("Cari");
        searchBtn.addActionListener(e -> performSearch(searchField.getText()));
        searchField.addActionListener(e -> performSearch(searchField.getText()));
        topPanel.add(new JLabel("Kata Kunci:"), BorderLayout.WEST);
        topPanel.add(searchField, BorderLayout.CENTER);
        topPanel.add(searchBtn, BorderLayout.EAST);

        suggestionListModel = new DefaultListModel<>();
        suggestionList = new JList<>(suggestionListModel);
        suggestionList.setVisibleRowCount(3);
        suggestionList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int idx = suggestionList.locationToIndex(e.getPoint());
                    if (idx >= 0) replaceLastWord(suggestionListModel.get(idx));
                }
            }
        });
        JScrollPane suggestionScroll = new JScrollPane(suggestionList);
        suggestionScroll.setBorder(BorderFactory.createTitledBorder(
                "Saran Autocomplete / Keyword Suggestion (klik 2x untuk memilih)"));
        suggestionScroll.setPreferredSize(new Dimension(0, 90));

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                updateSuggestions();
            }

            public void removeUpdate(DocumentEvent e) {
                updateSuggestions();
            }

            public void changedUpdate(DocumentEvent e) {
                updateSuggestions();
            }
        });

        JPanel northPanel = new JPanel(new BorderLayout(5, 5));
        northPanel.add(topPanel, BorderLayout.NORTH);
        northPanel.add(suggestionScroll, BorderLayout.CENTER);

        resultTableModel = new DefaultTableModel(
                new Object[]{"Peringkat", "Judul Dokumen", "Skor TF-IDF", "Cuplikan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        resultTable = new JTable(resultTableModel);
        resultTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        resultTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        resultTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        resultTable.getColumnModel().getColumn(3).setPreferredWidth(420);
        resultTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) showScoreDetail();
            }
        });
        JScrollPane tableScroll = new JScrollPane(resultTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder(
                "Hasil Pencarian - diurutkan oleh Ranking Tree (klik 2x baris untuk lihat rincian TF-IDF)"));

        resultInfoLabel = new JLabel(" ");

        panel.add(northPanel, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(resultInfoLabel, BorderLayout.SOUTH);
        return panel;
    }

    private void replaceLastWord(String suggestion) {
        String text = searchField.getText();
        int lastSpace = text.lastIndexOf(' ');
        String prefix = lastSpace >= 0 ? text.substring(0, lastSpace + 1) : "";
        searchField.setText(prefix + suggestion + " ");
        searchField.requestFocus();
    }

    private void updateSuggestions() {
        suggestionListModel.clear();
        String text = searchField.getText();
        if (text == null || text.trim().isEmpty()) return;
        int lastSpace = text.lastIndexOf(' ');
        String currentWord = (lastSpace >= 0 ? text.substring(lastSpace + 1) : text).toLowerCase();
        if (currentWord.isEmpty()) return;
        List<String> suggestions = vocabularyTrie.getSuggestions(currentWord, 8);
        for (String s : suggestions) suggestionListModel.addElement(s);
    }

    private void performSearch(String query) {
        if (query == null || query.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan kata kunci pencarian.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (invertedIndex.getDocumentCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "Belum ada dokumen di index. Tambahkan dokumen dulu di tab Dokumen.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<String> queryTerms = TextUtils.tokenize(query);
        if (queryTerms.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kata kunci tidak valid, coba kata lain.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Gunakan HashMap inverted index untuk menemukan kandidat dokumen secara cepat
        Set<Integer> candidateDocIds = new HashSet<>();
        for (String term : queryTerms) {
            candidateDocIds.addAll(invertedIndex.getDocumentsContaining(term));
            vocabularyTrie.recordUsage(term);
        }

        // Gunakan Tree (BST) untuk meranking dokumen berdasarkan skor TF-IDF
        RankingBST rankingTree = new RankingBST();
        for (int docId : candidateDocIds) {
            Document doc = invertedIndex.getDocument(docId);
            double score = tfidfEngine.scoreDocument(queryTerms, doc);
            rankingTree.insert(docId, score);
        }

        lastResults = rankingTree.getRankedResults();
        lastQueryTerms = queryTerms;

        resultTableModel.setRowCount(0);
        int rank = 1;
        for (RankingBST.ResultItem item : lastResults) {
            Document doc = invertedIndex.getDocument(item.docId);
            resultTableModel.addRow(new Object[]{
                    rank++,
                    doc.getTitle(),
                    String.format("%.4f", item.score),
                    doc.getSnippet(90)
            });
        }

        resultInfoLabel.setText(lastResults.isEmpty()
                ? "Tidak ada dokumen relevan ditemukan untuk \"" + query + "\"."
                : "Ditemukan " + lastResults.size() + " dokumen relevan untuk \"" + query + "\".");

        searchHistory.add(query.trim());
        refreshHistoryList();
    }

    private void showScoreDetail() {
        int row = resultTable.getSelectedRow();
        if (row < 0 || row >= lastResults.size()) return;
        RankingBST.ResultItem item = lastResults.get(row);
        Document doc = invertedIndex.getDocument(item.docId);

        StringBuilder sb = new StringBuilder();
        sb.append("Rincian TF-IDF untuk dokumen: ").append(doc.getTitle()).append("\n\n");
        sb.append(String.format("%-15s %-10s %-10s %-10s%n", "Term", "TF", "IDF", "TF-IDF"));
        sb.append("---------------------------------------------\n");
        for (String term : lastQueryTerms) {
            double tf = tfidfEngine.tf(term, doc);
            double idf = tfidfEngine.idf(term);
            sb.append(String.format("%-15s %-10.4f %-10.4f %-10.4f%n", term, tf, idf, tf * idf));
        }
        sb.append("---------------------------------------------\n");
        sb.append(String.format("Total Skor Relevansi: %.4f", item.score));

        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Detail Skor TF-IDF", JOptionPane.INFORMATION_MESSAGE);
    }

    // =========================================================
    // TAB 3: RIWAYAT
    // =========================================================
    private JPanel buildHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        historyListModel = new DefaultListModel<>();
        historyList = new JList<>(historyListModel);
        historyList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int idx = historyList.locationToIndex(e.getPoint());
                    if (idx >= 0) {
                        String query = historyListModel.get(idx);
                        searchField.setText(query);
                        tabbedPane.setSelectedIndex(1);
                        performSearch(query);
                    }
                }
            }
        });
        JScrollPane scroll = new JScrollPane(historyList);
        scroll.setBorder(BorderFactory.createTitledBorder("Riwayat Pencarian (klik 2x untuk mencari ulang)"));

        JButton clearBtn = new JButton("Hapus Semua Riwayat");
        clearBtn.addActionListener(e -> {
            searchHistory.clear();
            refreshHistoryList();
        });

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(clearBtn, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshHistoryList() {
        historyListModel.clear();
        for (String q : searchHistory.getHistory()) {
            historyListModel.addElement(q);
        }
    }

    // =========================================================
    // DATA CONTOH (agar bisa langsung didemokan tanpa input manual)
    // =========================================================
    private void loadSampleDocuments() {
        String[][] samples = {
                {"Pengenalan Struktur Data",
                        "Struktur data adalah cara menyimpan dan mengatur data agar dapat digunakan secara efisien. " +
                                "Contoh struktur data antara lain array, linked list, stack, queue, tree, dan hash map. " +
                                "Setiap struktur data memiliki kelebihan masing masing tergantung kebutuhan algoritma."},
                {"HashMap dan Hash Table",
                        "HashMap adalah struktur data yang menyimpan pasangan key dan value menggunakan fungsi hashing. " +
                                "Hashing membuat pencarian data menjadi sangat cepat karena akses data dilakukan secara " +
                                "langsung tanpa perlu menelusuri seluruh data satu per satu."},
                {"Binary Search Tree",
                        "Binary search tree atau BST adalah struktur data tree dimana setiap node memiliki maksimal " +
                                "dua anak. Node sebelah kiri selalu lebih kecil dan node sebelah kanan selalu lebih besar. " +
                                "BST sangat cocok digunakan untuk keperluan pengurutan dan ranking data."},
                {"Algoritma Pencarian Informasi",
                        "Search engine atau mesin pencari bekerja dengan cara membangun index dari banyak dokumen. " +
                                "Index ini memetakan setiap kata kunci ke dokumen yang relevan. Algoritma TF IDF " +
                                "digunakan untuk menghitung skor relevansi setiap dokumen terhadap kata kunci pencarian."},
                {"Trie dan Autocomplete",
                        "Trie adalah struktur data pohon yang digunakan untuk menyimpan kumpulan string, biasanya " +
                                "untuk keperluan autocomplete dan pencarian prefix. Setiap node pada trie merepresentasikan " +
                                "satu karakter dari kata yang disimpan."}
        };

        for (String[] s : samples) {
            Document doc = invertedIndex.addDocument(s[0], s[1]);
            for (String term : doc.getTermFrequency().keySet()) {
                vocabularyTrie.insert(term);
            }
            documentListModel.addElement("#" + doc.getId() + " - " + doc.getTitle());
        }
        docCountLabel.setText("Total dokumen: " + invertedIndex.getDocumentCount());
    }
}
