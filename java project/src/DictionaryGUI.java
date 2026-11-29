import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.List;

/**
 * Swing GUI front-end for the Dictionary & Word Suggestion Tool.
 *
 * Layout
 * ──────
 *  ┌────────────────────────────────────────────────────────┐
 *  │  Header bar  (title + word-count badge)                │
 *  ├────────────────────────────────────────────────────────┤
 *  │  Search bar  [text field]  [Search btn] [Clear btn]    │
 *  │  Suggestion chips  (live Trie suggestions)             │
 *  ├─────────────────────┬──────────────────────────────────┤
 *  │  Word list (table)  │  Definition panel                │
 *  │  (alphabetical)     │  word + definition + actions     │
 *  ├────────────────────────────────────────────────────────┤
 *  │  Toolbar: [Add] [Remove] [Show All] [Export] [Import]  │
 *  └────────────────────────────────────────────────────────┘
 */
public class DictionaryGUI extends JFrame {

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final Color BG          = new Color(15,  17,  26);   // dark navy
    private static final Color PANEL_BG    = new Color(24,  27,  40);   // slightly lighter
    private static final Color CARD_BG     = new Color(32,  36,  54);   // card surfaces
    private static final Color ACCENT      = new Color(99, 102, 241);   // indigo
    private static final Color ACCENT_HOV  = new Color(79,  70, 229);
    private static final Color SUCCESS     = new Color(34, 197,  94);
    private static final Color DANGER      = new Color(239, 68,  68);
    private static final Color TEXT_PRI    = new Color(226, 232, 240);
    private static final Color TEXT_SEC    = new Color(148, 163, 184);
    private static final Color TEXT_MUT    = new Color( 71,  85, 105);
    private static final Color BORDER_COL  = new Color( 51,  65,  85);
    private static final Color SEL_BG      = new Color(99, 102, 241, 60);
    private static final Color CHIP_BG     = new Color(99, 102, 241, 40);

    private static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  22);
    private static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_BOLD    = new Font("Segoe UI", Font.BOLD,  14);
    private static final Font FONT_WORD    = new Font("Segoe UI", Font.BOLD,  28);
    private static final Font FONT_MONO    = new Font("Consolas",  Font.PLAIN, 13);

    // ── Backend ───────────────────────────────────────────────────────────────
    private final Dictionary dictionary;

    // ── Widgets ───────────────────────────────────────────────────────────────
    private JTextField    searchField;
    private JPanel        chipPanel;
    private JTable        wordTable;
    private DefaultTableModel tableModel;
    private JLabel        defWordLabel;
    private JTextArea     defArea;
    private JLabel        wordCountLabel;
    private JButton       btnRemove;
    private JLabel        statusLabel;

    // ─────────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new DictionaryGUI().setVisible(true);
        });
    }

    public DictionaryGUI() {
        dictionary = new Dictionary();
        seedWords();
        buildUI();
        refreshTable(dictionary.getAllSorted());
        updateWordCount();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  UI construction
    // ─────────────────────────────────────────────────────────────────────────

    private void buildUI() {
        setTitle("Dictionary & Word Suggestion Tool");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 680);
        setMinimumSize(new Dimension(800, 550));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG);

        root.add(buildHeader(),    BorderLayout.NORTH);
        root.add(buildCenter(),    BorderLayout.CENTER);
        root.add(buildToolbar(),   BorderLayout.SOUTH);

        setContentPane(root);
        setJMenuBar(buildMenuBar());
    }

    // ── Header ────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(PANEL_BG);
        header.setBorder(new CompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COL),
            BorderFactory.createEmptyBorder(14, 20, 14, 20)));

        // Left: icon + title
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        JLabel icon  = new JLabel("📖");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        JLabel title = new JLabel("Dictionary & Word Suggestion Tool");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_PRI);
        left.add(icon);
        left.add(title);

        // Right: word count badge
        wordCountLabel = new JLabel("0 words");
        wordCountLabel.setFont(FONT_SMALL);
        wordCountLabel.setForeground(TEXT_SEC);
        wordCountLabel.setOpaque(true);
        wordCountLabel.setBackground(CARD_BG);
        wordCountLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COL, 1, true),
            BorderFactory.createEmptyBorder(4, 12, 4, 12)));

        header.add(left,           BorderLayout.WEST);
        header.add(wordCountLabel, BorderLayout.EAST);
        return header;
    }

    // ── Center split ──────────────────────────────────────────────────────────
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 0));
        center.setBackground(BG);
        center.add(buildSearchBar(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildWordListPanel(), buildDefinitionPanel());
        split.setDividerLocation(340);
        split.setDividerSize(3);
        split.setBorder(null);
        split.setBackground(BG);
        center.add(split, BorderLayout.CENTER);
        return center;
    }

    // ── Search bar ────────────────────────────────────────────────────────────
    private JPanel buildSearchBar() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 0));
        wrapper.setBackground(PANEL_BG);
        wrapper.setBorder(new CompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COL),
            BorderFactory.createEmptyBorder(12, 20, 0, 20)));

        // Top row: field + buttons
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);

        searchField = new JTextField();
        searchField.setFont(FONT_BODY);
        searchField.setBackground(CARD_BG);
        searchField.setForeground(TEXT_PRI);
        searchField.setCaretColor(TEXT_PRI);
        searchField.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(BORDER_COL, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        searchField.putClientProperty("JTextField.placeholderText", "Search a word…");

        JButton btnSearch = accentButton("🔍  Search", ACCENT, ACCENT_HOV);
        JButton btnClear  = ghostButton("✕  Clear");

        btnSearch.addActionListener(e -> doSearch());
        btnClear .addActionListener(e -> clearSearch());
        searchField.addActionListener(e -> doSearch());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { liveUpdate(); }
            public void removeUpdate(DocumentEvent e) { liveUpdate(); }
            public void changedUpdate(DocumentEvent e) {}
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btns.setOpaque(false);
        btns.add(btnSearch);
        btns.add(btnClear);

        row.add(searchField, BorderLayout.CENTER);
        row.add(btns,        BorderLayout.EAST);

        // Chip row for suggestions
        chipPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        chipPanel.setOpaque(false);

        wrapper.add(row,       BorderLayout.CENTER);
        wrapper.add(chipPanel, BorderLayout.SOUTH);
        return wrapper;
    }

    // ── Word list panel ───────────────────────────────────────────────────────
    private JPanel buildWordListPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(PANEL_BG);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COL));

        // Section label
        JLabel lbl = sectionLabel("WORDS");
        lbl.setBorder(BorderFactory.createEmptyBorder(10, 16, 6, 16));
        panel.add(lbl, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new Object[]{"Word"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        wordTable = new JTable(tableModel) {
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                c.setBackground(isRowSelected(row) ? SEL_BG : (row % 2 == 0 ? PANEL_BG : CARD_BG));
                c.setForeground(isRowSelected(row) ? TEXT_PRI : TEXT_PRI);
                return c;
            }
        };
        styleTable(wordTable);
        wordTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onWordSelected();
        });

        JScrollPane scroll = darkScroll(wordTable);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ── Definition panel ──────────────────────────────────────────────────────
    private JPanel buildDefinitionPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(PANEL_BG);

        JLabel lbl = sectionLabel("DEFINITION");
        lbl.setBorder(BorderFactory.createEmptyBorder(10, 20, 6, 20));
        panel.add(lbl, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 1, 1, 1, BORDER_COL),
            BorderFactory.createEmptyBorder(20, 24, 20, 24)));

        defWordLabel = new JLabel("Select a word");
        defWordLabel.setFont(FONT_WORD);
        defWordLabel.setForeground(ACCENT);

        defArea = new JTextArea("Search or click a word from the list to see its definition here.");
        defArea.setFont(FONT_BODY);
        defArea.setForeground(TEXT_SEC);
        defArea.setBackground(CARD_BG);
        defArea.setLineWrap(true);
        defArea.setWrapStyleWord(true);
        defArea.setEditable(false);
        defArea.setBorder(null);

        // Action row inside card
        JPanel cardActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cardActions.setOpaque(false);
        JButton btnEdit = ghostButton("✏  Edit Definition");
        btnRemove = dangerButton("🗑  Remove Word");
        btnEdit  .addActionListener(e -> doEditDefinition());
        btnRemove.addActionListener(e -> doRemoveSelected());
        cardActions.add(btnEdit);
        cardActions.add(btnRemove);

        card.add(defWordLabel, BorderLayout.NORTH);
        card.add(new JScrollPane(defArea) {{ setBorder(null); setOpaque(false); getViewport().setOpaque(false); }}, BorderLayout.CENTER);
        card.add(cardActions,  BorderLayout.SOUTH);

        JPanel padded = new JPanel(new BorderLayout());
        padded.setBackground(PANEL_BG);
        padded.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));
        padded.add(card);
        panel.add(padded, BorderLayout.CENTER);

        // Status bar at bottom of definition panel
        statusLabel = new JLabel(" ");
        statusLabel.setFont(FONT_SMALL);
        statusLabel.setForeground(TEXT_MUT);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 20, 6, 20));
        panel.add(statusLabel, BorderLayout.SOUTH);

        return panel;
    }

    // ── Bottom toolbar ────────────────────────────────────────────────────────
    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        bar.setBackground(PANEL_BG);
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COL));

        JButton btnAdd     = accentButton("＋  Add Word",      ACCENT,   ACCENT_HOV);
        JButton btnShowAll = ghostButton("≡  Show All");
        JButton btnExport  = ghostButton("⬆  Export");
        JButton btnImport  = ghostButton("⬇  Import");

        btnAdd    .addActionListener(e -> doAddWord());
        btnShowAll.addActionListener(e -> { clearSearch(); refreshTable(dictionary.getAllSorted()); });
        btnExport .addActionListener(e -> doExport());
        btnImport .addActionListener(e -> doImport());

        bar.add(btnAdd);
        bar.add(btnShowAll);
        bar.add(sep());
        bar.add(btnExport);
        bar.add(btnImport);
        return bar;
    }

    // ── Menu bar ──────────────────────────────────────────────────────────────
    private JMenuBar buildMenuBar() {
        JMenuBar mb = new JMenuBar();
        mb.setBackground(PANEL_BG);
        mb.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COL));

        JMenu file = darkMenu("File");
        file.add(darkMenuItem("Import Dictionary…", e -> doImport()));
        file.add(darkMenuItem("Export Dictionary…", e -> doExport()));
        file.addSeparator();
        file.add(darkMenuItem("Exit", e -> System.exit(0)));

        JMenu edit = darkMenu("Edit");
        edit.add(darkMenuItem("Add Word…",    e -> doAddWord()));
        edit.add(darkMenuItem("Remove Word",  e -> doRemoveSelected()));
        edit.add(darkMenuItem("Edit Definition…", e -> doEditDefinition()));

        JMenu view = darkMenu("View");
        view.add(darkMenuItem("Show All Words",   e -> { clearSearch(); refreshTable(dictionary.getAllSorted()); }));
        view.add(darkMenuItem("Clear Search",     e -> clearSearch()));

        JMenu help = darkMenu("Help");
        help.add(darkMenuItem("About", e -> showAbout()));

        mb.add(file); mb.add(edit); mb.add(view); mb.add(help);
        return mb;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Actions
    // ─────────────────────────────────────────────────────────────────────────

    /** Live suggestions while typing */
    private void liveUpdate() {
        String text = searchField.getText().trim();
        chipPanel.removeAll();
        if (!text.isEmpty()) {
            List<String> suggestions = dictionary.getSuggestions(text);
            int max = Math.min(suggestions.size(), 8);
            for (int i = 0; i < max; i++) {
                String w = suggestions.get(i);
                chipPanel.add(chip(w));
            }
            if (suggestions.size() > 8) {
                JLabel more = new JLabel("+" + (suggestions.size() - 8) + " more");
                more.setFont(FONT_SMALL);
                more.setForeground(TEXT_MUT);
                chipPanel.add(more);
            }
        }
        chipPanel.revalidate();
        chipPanel.repaint();
    }

    private void doSearch() {
        String word = searchField.getText().trim();
        if (word.isEmpty()) return;

        DictionaryEntry entry = dictionary.search(word);
        if (entry != null) {
            // Show only this word in the table and select it
            List<DictionaryEntry> single = List.of(entry);
            refreshTable(single);
            wordTable.setRowSelectionInterval(0, 0);
            showDefinition(entry);
            setStatus("Found: \"" + entry.getWord() + "\"");
        } else {
            // Show suggestions
            List<String> sug = dictionary.getSuggestions(word.length() >= 2 ? word.substring(0, 2) : word);
            tableModel.setRowCount(0);
            for (String s : sug) {
                tableModel.addRow(new Object[]{s});
            }
            defWordLabel.setText("Not found");
            defArea.setText("\"" + word + "\" is not in the dictionary.\n\n"
                + (sug.isEmpty() ? "No suggestions found." : "Showing suggestions for similar prefixes."));
            defArea.setForeground(TEXT_SEC);
            setStatus("\"" + word + "\" not found — showing suggestions");
        }
    }

    private void clearSearch() {
        searchField.setText("");
        chipPanel.removeAll();
        chipPanel.revalidate();
        chipPanel.repaint();
        defWordLabel.setText("Select a word");
        defArea.setText("Search or click a word from the list to see its definition here.");
        defArea.setForeground(TEXT_SEC);
        setStatus("");
        refreshTable(dictionary.getAllSorted());
    }

    private void onWordSelected() {
        int row = wordTable.getSelectedRow();
        if (row < 0) return;
        String word = (String) tableModel.getValueAt(row, 0);
        DictionaryEntry entry = dictionary.search(word);
        if (entry != null) showDefinition(entry);
    }

    private void showDefinition(DictionaryEntry entry) {
        defWordLabel.setText(entry.getWord());
        defArea.setText(entry.getDefinition());
        defArea.setForeground(TEXT_PRI);
    }

    private void doAddWord() {
        JTextField wordField = styledField();
        JTextArea  defField  = new JTextArea(4, 30);
        defField.setFont(FONT_BODY);
        defField.setBackground(CARD_BG);
        defField.setForeground(TEXT_PRI);
        defField.setCaretColor(TEXT_PRI);
        defField.setLineWrap(true);
        defField.setWrapStyleWord(true);
        defField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COL),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        form.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.anchor = GridBagConstraints.WEST;

        gc.gridx = 0; gc.gridy = 0; form.add(label("Word:"), gc);
        gc.gridx = 1; gc.fill  = GridBagConstraints.HORIZONTAL; gc.weightx = 1;
        form.add(wordField, gc);
        gc.gridx = 0; gc.gridy = 1; gc.fill = GridBagConstraints.NONE; gc.weightx = 0;
        form.add(label("Definition:"), gc);
        gc.gridx = 1; gc.fill = GridBagConstraints.BOTH; gc.weighty = 1;
        form.add(new JScrollPane(defField) {{ setBorder(null); }}, gc);

        int result = JOptionPane.showConfirmDialog(this, form, "Add / Update Word",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String word = wordField.getText().trim();
        String def  = defField.getText().trim();
        if (word.isEmpty() || def.isEmpty()) { showError("Word and definition cannot be empty."); return; }

        boolean isNew = dictionary.addWord(word, def);
        refreshTable(dictionary.getAllSorted());
        updateWordCount();
        selectWord(word.toLowerCase());
        setStatus(isNew ? "Added \"" + word.toLowerCase() + "\"" : "Updated definition of \"" + word.toLowerCase() + "\"");
    }

    private void doRemoveSelected() {
        int row = wordTable.getSelectedRow();
        if (row < 0) { showError("Please select a word to remove."); return; }
        String word = (String) tableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Remove \"" + word + "\" from the dictionary?", "Confirm Removal",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        dictionary.removeWord(word);
        refreshTable(dictionary.getAllSorted());
        updateWordCount();
        defWordLabel.setText("Select a word");
        defArea.setText("");
        setStatus("Removed \"" + word + "\"");
    }

    private void doEditDefinition() {
        int row = wordTable.getSelectedRow();
        if (row < 0) { showError("Please select a word to edit."); return; }
        String word  = (String) tableModel.getValueAt(row, 0);
        DictionaryEntry entry = dictionary.search(word);
        if (entry == null) return;

        JTextArea defField = new JTextArea(entry.getDefinition(), 5, 35);
        defField.setFont(FONT_BODY);
        defField.setBackground(CARD_BG);
        defField.setForeground(TEXT_PRI);
        defField.setCaretColor(TEXT_PRI);
        defField.setLineWrap(true);
        defField.setWrapStyleWord(true);

        int result = JOptionPane.showConfirmDialog(this,
            new JScrollPane(defField), "Edit definition of \"" + word + "\"",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String newDef = defField.getText().trim();
        if (newDef.isEmpty()) { showError("Definition cannot be empty."); return; }
        dictionary.addWord(word, newDef);
        showDefinition(dictionary.search(word));
        setStatus("Updated definition of \"" + word + "\"");
    }

    private void doExport() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Export Dictionary");
        fc.setSelectedFile(new java.io.File("dictionary_export.txt"));
        fc.setFileFilter(new FileNameExtensionFilter("Text files (*.txt)", "txt"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            dictionary.exportToFile(fc.getSelectedFile().getAbsolutePath());
            setStatus("Exported " + dictionary.size() + " entries to: " + fc.getSelectedFile().getName());
            JOptionPane.showMessageDialog(this,
                "Successfully exported " + dictionary.size() + " entries.",
                "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            showError("Export failed: " + ex.getMessage());
        }
    }

    private void doImport() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Import Dictionary");
        fc.setFileFilter(new FileNameExtensionFilter("Text files (*.txt)", "txt"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            int count = dictionary.importFromFile(fc.getSelectedFile().getAbsolutePath());
            refreshTable(dictionary.getAllSorted());
            updateWordCount();
            setStatus("Imported " + count + " entries from: " + fc.getSelectedFile().getName());
            JOptionPane.showMessageDialog(this,
                "Successfully imported " + count + " entries.",
                "Import Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            showError("Import failed: " + ex.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Helpers
    // ─────────────────────────────────────────────────────────────────────────

    private void refreshTable(List<DictionaryEntry> entries) {
        tableModel.setRowCount(0);
        for (DictionaryEntry e : entries) {
            tableModel.addRow(new Object[]{e.getWord()});
        }
    }

    private void updateWordCount() {
        wordCountLabel.setText(dictionary.size() + " words");
    }

    private void selectWord(String word) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (tableModel.getValueAt(i, 0).equals(word)) {
                wordTable.setRowSelectionInterval(i, i);
                wordTable.scrollRectToVisible(wordTable.getCellRect(i, 0, true));
                onWordSelected();
                return;
            }
        }
    }

    private void setStatus(String msg) {
        statusLabel.setText(msg.isEmpty() ? " " : "  " + msg);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this,
            "<html><b>Dictionary & Word Suggestion Tool</b><br><br>" +
            "Data structures:<br>" +
            "• HashMap — O(1) word lookup<br>" +
            "• Trie — prefix suggestions &amp; alphabetical order<br><br>" +
            "Built with Java Swing</html>",
            "About", JOptionPane.INFORMATION_MESSAGE);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Widget factories
    // ─────────────────────────────────────────────────────────────────────────

    private JButton accentButton(String text, Color bg, Color hover) {
        JButton b = new JButton(text);
        b.setFont(FONT_BOLD);
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(hover); }
            public void mouseExited (MouseEvent e) { b.setBackground(bg); }
        });
        return b;
    }

    private JButton ghostButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_BODY);
        b.setForeground(TEXT_SEC);
        b.setBackground(CARD_BG);
        b.setFocusPainted(false);
        b.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(BORDER_COL, 1, true),
            BorderFactory.createEmptyBorder(7, 16, 7, 16)));
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setForeground(TEXT_PRI); b.setBackground(new Color(45, 50, 70)); }
            public void mouseExited (MouseEvent e) { b.setForeground(TEXT_SEC); b.setBackground(CARD_BG); }
        });
        return b;
    }

    private JButton dangerButton(String text) {
        JButton b = ghostButton(text);
        b.setForeground(DANGER);
        b.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(239, 68, 68, 80), 1, true),
            BorderFactory.createEmptyBorder(7, 16, 7, 16)));
        return b;
    }

    /** A clickable suggestion chip */
    private JButton chip(String word) {
        JButton c = new JButton(word);
        c.setFont(FONT_SMALL);
        c.setForeground(ACCENT);
        c.setBackground(CHIP_BG);
        c.setFocusPainted(false);
        c.setBorderPainted(false);
        c.setOpaque(true);
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        c.addActionListener(e -> {
            searchField.setText(word);
            doSearch();
        });
        c.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { c.setBackground(new Color(99, 102, 241, 80)); }
            public void mouseExited (MouseEvent e) { c.setBackground(CHIP_BG); }
        });
        return c;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(TEXT_MUT);
        return l;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BODY);
        l.setForeground(TEXT_SEC);
        return l;
    }

    private JTextField styledField() {
        JTextField f = new JTextField(25);
        f.setFont(FONT_BODY);
        f.setBackground(CARD_BG);
        f.setForeground(TEXT_PRI);
        f.setCaretColor(TEXT_PRI);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COL),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        return f;
    }

    private JSeparator sep() {
        JSeparator s = new JSeparator(JSeparator.VERTICAL);
        s.setPreferredSize(new Dimension(1, 24));
        s.setForeground(BORDER_COL);
        return s;
    }

    private void styleTable(JTable t) {
        t.setBackground(PANEL_BG);
        t.setForeground(TEXT_PRI);
        t.setFont(FONT_MONO);
        t.setRowHeight(32);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(SEL_BG);
        t.setSelectionForeground(TEXT_PRI);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setBackground(CARD_BG);
        t.getTableHeader().setForeground(TEXT_MUT);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COL));
        t.getColumnModel().getColumn(0).setCellRenderer((tbl, val, sel, foc, row, col) -> {
            JLabel l = new JLabel("  " + val);
            l.setFont(FONT_MONO);
            l.setForeground(sel ? TEXT_PRI : ACCENT);
            l.setBackground(sel ? SEL_BG : (row % 2 == 0 ? PANEL_BG : CARD_BG));
            l.setOpaque(true);
            l.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
            return l;
        });
    }

    private JScrollPane darkScroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(null);
        sp.getViewport().setBackground(PANEL_BG);
        sp.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            protected void configureScrollBarColors() {
                this.thumbColor = BORDER_COL;
                this.trackColor = PANEL_BG;
            }
        });
        return sp;
    }

    private JMenu darkMenu(String title) {
        JMenu m = new JMenu(title);
        m.setForeground(TEXT_SEC);
        m.setFont(FONT_BODY);
        m.getPopupMenu().setBackground(PANEL_BG);
        m.getPopupMenu().setBorder(BorderFactory.createLineBorder(BORDER_COL));
        return m;
    }

    private JMenuItem darkMenuItem(String title, ActionListener al) {
        JMenuItem mi = new JMenuItem(title);
        mi.setBackground(PANEL_BG);
        mi.setForeground(TEXT_PRI);
        mi.setFont(FONT_BODY);
        mi.addActionListener(al);
        return mi;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Seed data (same 37 words as CLI version)
    // ─────────────────────────────────────────────────────────────────────────

    private void seedWords() {
        String[][] words = {
            {"algorithm",   "A step-by-step procedure for solving a problem."},
            {"array",       "A data structure storing elements at contiguous memory locations."},
            {"binary",      "Relating to a system of numerical notation with base 2."},
            {"cache",       "A hardware or software component that stores data for fast access."},
            {"class",       "A blueprint for creating objects in OOP."},
            {"compile",     "To translate source code into machine code."},
            {"data",        "Raw, unprocessed facts, figures, symbols, or values (numbers, text, images, etc.) that a computer collects, stores, and processes to produce meaningful information."},
            {"database",    "An organized collection of structured information."},
            {"debug",       "To identify and fix errors in source code."},
            {"exception",   "An error event that disrupts normal program execution."},
            {"framework",   "A platform for developing software applications."},
            {"function",    "A reusable block of code that performs a specific task."},
            {"graph",       "A data structure of nodes connected by edges."},
            {"hashmap",     "A key-value data structure providing O(1) average lookup."},
            {"heap",        "A specialized tree-based data structure satisfying the heap property."},
            {"inheritance", "An OOP mechanism where a class acquires properties of another class."},
            {"interface",   "A reference type in Java specifying a contract of methods."},
            {"iterator",    "An object for traversing a collection sequentially."},
            {"java",        "A high-level, class-based, object-oriented programming language."},
            {"lambda",      "An anonymous function used as a value."},
            {"library",     "A collection of pre-written code for reuse."},
            {"linked list", "A sequence of nodes where each node points to the next."},
            {"loop",        "A control structure that repeats a block of code."},
            {"method",      "A function defined inside a class in Java."},
            {"node",        "A basic unit of a data structure such as a tree or list."},
            {"object",      "An instance of a class containing state and behaviour."},
            {"package",     "A namespace that organises related classes and interfaces."},
            {"polymorphism","The ability of different objects to respond to the same interface."},
            {"queue",       "A FIFO data structure where elements are added at rear and removed from front."},
            {"recursion",   "A technique where a function calls itself to solve sub-problems."},
            {"stack",       "A LIFO data structure where elements are pushed and popped from the top."},
            {"string",      "A sequence of characters treated as a single data item."},
            {"syntax",      "The set of rules that define the structure of a programming language."},
            {"thread",      "The smallest unit of execution within a process."},
            {"tree",        "A hierarchical data structure with a root and subtrees of children."},
            {"trie",        "A tree-like data structure for efficient prefix-based string retrieval."},
            {"variable",    "A named storage location in memory that holds a value."},
        };
        for (String[] pair : words) {
            dictionary.addWord(pair[0], pair[1]);
        }
    }
}

