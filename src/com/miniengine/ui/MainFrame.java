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
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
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
 * Jendela utama aplikasi Mini Search Engine dengan UI/UX Modern yang Dipercantik.
 */
public class MainFrame extends JFrame {

    // ---- Backend Search Engine ----
    private final InvertedIndex invertedIndex = new InvertedIndex();
    private final TFIDFEngine tfidfEngine = new TFIDFEngine(invertedIndex);
    private final Trie vocabularyTrie = new Trie();
    private final SearchHistory searchHistory = new SearchHistory(20);

    // ---- Komponen UI ----
    private JTabbedPane tabbedPane;

    // Tab 1: Management Dokumen
    private DefaultListModel<String> documentListModel;
    private JList<String> documentList;
    private JTextField titleField;
    private JTextArea contentArea;
    private JLabel docCountLabel;

    // Tab 2: Pencarian
    private JTextField searchField;
    private JPopupMenu autocompletePopupMenu;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JLabel searchStatsLabel;

    // Tab 3: Riwayat
    private DefaultListModel<String> historyListModel;
    private JList<String> historyList;

    // ---- Skema Warna Modern (Flat UI) ----
    private final Color PRIMARY_COLOR = new Color(30, 144, 255);   // Dodger Blue
    private final Color BACKGROUND_COLOR = new Color(245, 247, 250); // Off-White/Light Gray
    private final Color TEXT_DARK = new Color(44, 62, 80);         // Midnight Blue Dark
    private final Color ACCENT_GREEN = new Color(46, 204, 113);    // Emerald Green

    public MainFrame() {
        setTitle("Mini Search Engine v2.0 - Dashboard");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Pasang Font Global yang lebih bersih
        setFont(new Font("Segoe UI", Font.PLAIN, 14));

        initComponents();
        loadSampleData();
    }

    private void initComponents() {
        // Gunakan layout border untuk container utama
        setLayout(new BorderLayout());

        // 1. Header Panel (Sebagai Brand/Identitas Aplikasi)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("⚡ MINI SEARCH ENGINE");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        headerPanel.add(titleLabel, BorderLayout.WEST);

        docCountLabel = new JLabel("Total dokumen: 0");
        docCountLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        docCountLabel.setForeground(Color.WHITE);
        headerPanel.add(docCountLabel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // 2. Tabbed Pane Utama
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(Color.WHITE);

        tabbedPane.addTab("📂 Kelola Dokumen", createDocumentPanel());
        tabbedPane.addTab("🔍 Mesin Pencari", createSearchPanel());
        tabbedPane.addTab("📜 Riwayat Pencarian", createHistoryPanel());

        add(tabbedPane, BorderLayout.CENTER);

        // Inisialisasi Popup Autocomplete
        autocompletePopupMenu = new JPopupMenu();
        autocompletePopupMenu.setFocusable(false);
    }

    // ==========================================
    // TAB 1: PANEL MANAJEMEN DOKUMEN
    // ==========================================
    private JPanel createDocumentPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // -- SEBELAH KIRI: Daftar Dokumen --
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBackground(BACKGROUND_COLOR);
        leftPanel.setPreferredSize(new Dimension(320, 0));
        leftPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Daftar Dokumen Terindeks",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), TEXT_DARK));

        documentListModel = new DefaultListModel<>();
        documentList = new JList<>(documentListModel);
        documentList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        documentList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        documentList.setFixedCellHeight(28); // Padding list item lebih lega

        JScrollPane listScrollPane = new JScrollPane(documentList);
        leftPanel.add(listScrollPane, BorderLayout.CENTER);

        // Tombol Hapus Dokumen di bawah list
        JButton deleteBtn = new JButton("🗑️ Hapus Dokumen");
        styleButton(deleteBtn, new Color(231, 76, 60), Color.WHITE);
        deleteBtn.addActionListener(e -> deleteSelectedDocument());
        leftPanel.add(deleteBtn, BorderLayout.SOUTH);

        // -- SEBELAH KANAN: Form Tambah/Input Dokumen --
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230), 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);

        // Judul Form
        JLabel formTitle = new JLabel("Tambah Dokumen Baru");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formTitle.setForeground(TEXT_DARK);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        rightPanel.add(formTitle, gbc);

        // Input Judul
        JLabel titleLabel = new JLabel("Judul Dokumen:");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0;
        rightPanel.add(titleLabel, gbc);

        titleField = new JTextField();
        titleField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        titleField.setPreferredSize(new Dimension(0, 32)); // Input lebih tebal
        gbc.gridx = 1; gbc.weightx = 1.0;
        rightPanel.add(titleField, gbc);

        // Input Konten
        JLabel contentLabel = new JLabel("Isi Konten:");
        contentLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        rightPanel.add(contentLabel, gbc);

        contentArea = new JTextArea();
        contentArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane areaScrollPane = new JScrollPane(contentArea);
        areaScrollPane.setPreferredSize(new Dimension(0, 220));
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        rightPanel.add(areaScrollPane, gbc);

        // Baris Tombol Aksi (Simpan & Upload File)
        JPanel btnGroup = new JPanel(new GridLayout(1, 2, 10, 0));
        btnGroup.setBackground(Color.WHITE);

        JButton uploadBtn = new JButton("📁 Upload File (.txt)");
        styleButton(uploadBtn, new Color(149, 165, 166), Color.WHITE);
        uploadBtn.addActionListener(e -> uploadTxtFile());
        btnGroup.add(uploadBtn);

        JButton saveBtn = new JButton("💾 Simpan & Indeks");
        styleButton(saveBtn, ACCENT_GREEN, Color.WHITE);
        saveBtn.addActionListener(e -> saveDocument());
        btnGroup.add(saveBtn);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weighty = 0;
        rightPanel.add(btnGroup, gbc);

        // Gabungkan kiri dan kanan ke panel utama
        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.CENTER);

        // Listener klik list untuk melihat pratinjau dokumen
        documentList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDocumentPreview();
            }
        });

        return panel;
    }

    // ==========================================
    // TAB 2: PANEL MESIN PENCARI
    // ==========================================
    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // -- Panel Atas: Kolom Input Pencarian --
        JPanel topBar = new JPanel(new BorderLayout(10, 10));
        topBar.setBackground(BACKGROUND_COLOR);

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        searchField.setPreferredSize(new Dimension(0, 40)); // Kolom pencarian tinggi & modern
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 1, true),
                new EmptyBorder(0, 12, 0, 12)
        ));
        topBar.add(searchField, BorderLayout.CENTER);

        JButton searchBtn = new JButton("🔍 Cari");
        searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        styleButton(searchBtn, PRIMARY_COLOR, Color.WHITE);
        searchBtn.setPreferredSize(new Dimension(120, 40));
        searchBtn.addActionListener(e -> executeSearch(searchField.getText()));
        topBar.add(searchBtn, BorderLayout.EAST);

        panel.add(topBar, BorderLayout.NORTH);

        // -- Panel Tengah: Tabel Hasil Pencarian --
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230), 1, true));

        // Judul Status & Ringkasan Hasil
        searchStatsLabel = new JLabel("Masukkan kata kunci untuk memulai pencarian.");
        searchStatsLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        searchStatsLabel.setBorder(new EmptyBorder(8, 12, 8, 12));
        searchStatsLabel.setForeground(Color.GRAY);
        centerPanel.add(searchStatsLabel, BorderLayout.NORTH);

        // Model Tabel: ID, Judul, Cuplikan Konten, Skor Relevansi
        String[] columns = {"ID", "Judul Dokumen", "Cuplikan Konten", "Skor (TF-IDF)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabel read-only
            }
        };

        resultTable = new JTable(tableModel);
        resultTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        resultTable.setRowHeight(32); // Baris tabel tinggi dan tidak berhimpitan
        resultTable.setShowGrid(true);
        resultTable.setGridColor(new Color(240, 240, 240));
        resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Kustomisasi Header Tabel
        JTableHeader header = resultTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(236, 240, 241));
        header.setForeground(TEXT_DARK);
        header.setPreferredSize(new Dimension(0, 35));

        // Mengatur lebar spesifik kolom tabel
        resultTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        resultTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        resultTable.getColumnModel().getColumn(2).setPreferredWidth(450);
        resultTable.getColumnModel().getColumn(3).setPreferredWidth(100);

        // Aligment teks tengah untuk Kolom ID dan Skor
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        resultTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        resultTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        JScrollPane tableScrollPane = new JScrollPane(resultTable);
        centerPanel.add(tableScrollPane, BorderLayout.CENTER);

        panel.add(centerPanel, BorderLayout.CENTER);

        // Fitur Live Autocomplete sewaktu mengetik
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                // Dipanggil saat user menambah huruf
                SwingUtilities.invokeLater(() -> showAutocomplete());
            }
            @Override
            public void removeUpdate(DocumentEvent e) {
                // Dipanggil saat user menghapus huruf (backspace)
                SwingUtilities.invokeLater(() -> showAutocomplete());
            }
            @Override
            public void changedUpdate(DocumentEvent e) {
                SwingUtilities.invokeLater(() -> showAutocomplete());
            }
        });

        // 2. Klik dua kali pada baris hasil pencarian untuk melihat isi dokumen penuh
        resultTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showFullDocumentFromTable();
                }
            }
        });

        return panel;
    }

    // ==========================================
    // TAB 3: PANEL RIWAYAT PENCARIAN
    // ==========================================
    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel innerPanel = new JPanel(new BorderLayout(10, 10));
        innerPanel.setBackground(Color.WHITE);
        innerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel historyTitle = new JLabel("Riwayat Kata Kunci Terkini");
        historyTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        historyTitle.setForeground(TEXT_DARK);
        innerPanel.add(historyTitle, BorderLayout.NORTH);

        historyListModel = new DefaultListModel<>();
        historyList = new JList<>(historyListModel);
        historyList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        historyList.setFixedCellHeight(30);

        JScrollPane historyScrollPane = new JScrollPane(historyList);
        innerPanel.add(historyScrollPane, BorderLayout.CENTER);

        // Tombol Hapus Riwayat
        JButton clearHistoryBtn = new JButton("🗑️ Bersihkan Semua Riwayat");
        styleButton(clearHistoryBtn, new Color(231, 76, 60), Color.WHITE);
        clearHistoryBtn.addActionListener(e -> {
            searchHistory.clear();
            refreshHistoryList();
            JOptionPane.showMessageDialog(this, "Riwayat pencarian dikosongkan!");
        });
        innerPanel.add(clearHistoryBtn, BorderLayout.SOUTH);

        panel.add(innerPanel, BorderLayout.CENTER);

        // Klik ganda pada item riwayat akan langsung memicu pencarian ulang kata tersebut
        historyList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    String selectedQuery = historyList.getSelectedValue();
                    if (selectedQuery != null) {
                        searchField.setText(selectedQuery);
                        tabbedPane.setSelectedIndex(1); // Alihkan langsung ke tab Search
                        executeSearch(selectedQuery);
                    }
                }
            }
        });

        return panel;
    }

    // ==========================================
    // UTILITY HELPER FOR STYLING
    // ==========================================
    private void styleButton(JButton button, Color bg, Color fg) {
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Memberikan efek hover sederhana
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bg.brighter());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bg);
            }
        });
    }

    // ==========================================
    // LOGIC & FUNCTIONAL METHODS
    // ==========================================

    private void saveDocument() {
        String title = titleField.getText().trim();
        String content = contentArea.getText().trim();

        if (title.isEmpty() || content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul dan konten tidak boleh kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
        JOptionPane.showMessageDialog(this, "Dokumen sukses disimpan dan di-indeks!");
    }

    private void uploadTxtFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));
        int returnVal = fileChooser.showOpenDialog(this);

        if (returnVal == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                String content = new String(Files.readAllBytes(file.toPath()));
                String title = file.getName().replace(".txt", "");

                titleField.setText(title);
                contentArea.setText(content);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal memuat file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelectedDocument() {
        int selectedIdx = documentList.getSelectedIndex();
        if (selectedIdx == -1) {
            JOptionPane.showMessageDialog(this, "Pilih dokumen dari list terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String value = documentListModel.get(selectedIdx);
        int id = Integer.parseInt(value.split(" ")[0].replace("#", ""));

        if (invertedIndex.removeDocument(id)) {
            documentListModel.remove(selectedIdx);
            docCountLabel.setText("Total dokumen: " + invertedIndex.getDocumentCount());
            titleField.setText("");
            contentArea.setText("");
            JOptionPane.showMessageDialog(this, "Dokumen sukses dihapus dari indeks!");
        }
    }

    private void showDocumentPreview() {
        String selected = documentList.getSelectedValue();
        if (selected == null) return;

        int id = Integer.parseInt(selected.split(" ")[0].replace("#", ""));
        Document doc = invertedIndex.getDocument(id);
        if (doc != null) {
            titleField.setText(doc.getTitle());
            contentArea.setText(doc.getContent());
        }
    }

    private void showAutocomplete() {
        String text = searchField.getText();
        autocompletePopupMenu.removeAll();

        // Jika input kosong, sembunyikan pop-up dan keluar
        if (text == null || text.trim().isEmpty()) {
            autocompletePopupMenu.setVisible(false);
            return;
        }

        // Ambil kata terakhir yang sedang diketik oleh user (berdasarkan spasi)
        String[] words = text.split("\\s+");
        if (words.length == 0) {
            autocompletePopupMenu.setVisible(false);
            return;
        }

        // Kata terakhir inilah yang akan dijadikan prefix untuk mencari di Trie
        String lastWord = words[words.length - 1].toLowerCase();

        // Batasi rekomendasi maksimal 6 kata terpopuler dari Trie
        List<String> suggestions = vocabularyTrie.getSuggestions(lastWord, 6);

        // Jika tidak ada kecocokan prefix di dalam Trie, sembunyikan pop-up
        if (suggestions.isEmpty()) {
            autocompletePopupMenu.setVisible(false);
            return;
        }

        // Masukkan setiap saran kata dari Trie ke dalam komponen JPopupMenu
        for (String suggestion : suggestions) {
            JMenuItem item = new JMenuItem(suggestion);
            item.setFont(new Font("Segoe UI", Font.PLAIN, 13));

            // Aksi ketika salah satu saran kata diklik oleh user
            item.addActionListener(e -> {
                int lastSpace = text.lastIndexOf(" ");
                String newText;

                if (lastSpace == -1) {
                    // Jika baru mengetik kata pertama
                    newText = suggestion + " ";
                } else {
                    // Jika mengetik kata kedua, ketiga, dst (pertahankan kata-kata sebelumnya)
                    newText = text.substring(0, lastSpace + 1) + suggestion + " ";
                }

                searchField.setText(newText);
                autocompletePopupMenu.setVisible(false);
                searchField.requestFocus(); // Kembalikan fokus kursor ke textfield
            });
            autocompletePopupMenu.add(item);
        }

        // Tampilkan pop-up tepat di bawah JTextField pencarian
        autocompletePopupMenu.show(searchField, 0, searchField.getHeight());

        // Kembalikan fokus kursor agar user bisa lanjut mengetik tanpa terganggu pop-up
        searchField.requestFocus();
    }

    private void executeSearch(String query) {
        tableModel.setRowCount(0);
        if (query == null || query.trim().isEmpty()) {
            searchStatsLabel.setText("Masukkan kata kunci untuk memulai pencarian.");
            return;
        }

        searchHistory.add(query);
        refreshHistoryList();

        List<String> queryTerms = TextUtils.tokenize(query);
        Set<Integer> matchedDocIds = new HashSet<>();

        for (String term : queryTerms) {
            matchedDocIds.addAll(invertedIndex.getDocumentsContaining(term));
            vocabularyTrie.recordUsage(term);
        }

        if (matchedDocIds.isEmpty()) {
            searchStatsLabel.setText("Hasil pencarian untuk '" + query + "': 0 dokumen ditemukan.");
            return;
        }

        // Proses Perangkingan dengan menggunakan Binary Search Tree (RankingBST)
        RankingBST rankingTree = new RankingBST();
        for (int id : matchedDocIds) {
            Document doc = invertedIndex.getDocument(id);
            double score = tfidfEngine.scoreDocument(queryTerms, doc);
            if (score > 0) {
                rankingTree.insert(id, score);
            }
        }

        List<RankingBST.ResultItem> rankedResults = rankingTree.getRankedResults();
        searchStatsLabel.setText("Hasil pencarian untuk '" + query + "': " + rankedResults.size() + " dokumen ditemukan.");

        for (RankingBST.ResultItem item : rankedResults) {
            Document doc = invertedIndex.getDocument(item.docId);
            tableModel.addRow(new Object[]{
                    doc.getId(),
                    doc.getTitle(),
                    doc.getSnippet(90),
                    String.format("%.4f", item.score)
            });
        }
    }

    private void showFullDocumentFromTable() {
        int selectedRow = resultTable.getSelectedRow();
        if (selectedRow == -1) return;

        int docId = (int) tableModel.getValueAt(selectedRow, 0);
        Document doc = invertedIndex.getDocument(docId);

        if (doc != null) {
            JTextArea textArea = new JTextArea(doc.getContent());
            textArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            textArea.setEditable(false);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);

            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 350));

            JOptionPane.showMessageDialog(this, scrollPane, "📄 " + doc.getTitle(), JOptionPane.PLAIN_MESSAGE);
        }
    }

    private void refreshHistoryList() {
        historyListModel.clear();
        for (String h : searchHistory.getHistory()) {
            historyListModel.addElement(h);
        }
    }

    private void loadSampleData() {
        String[][] samples = {
                {"Pengenalan Struktur Data",
                        "Struktur data adalah cara menyimpan, menyusun, dan mengatur data di dalam media penyimpanan " +
                                "komputer agar data tersebut dapat digunakan secara efisien. Contoh struktur data meliputi " +
                                "Array, Linked List, Stack, Queue, Tree, dan Graph."},
                {"Konsep Binary Search Tree",
                        "Binary Search Tree atau BST adalah struktur data pohon biner berbasis node dimana setiap node memiliki maksimal " +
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