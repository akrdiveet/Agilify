package agilify;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class QuickStoryFilters extends JPanel {
    private final JTable table;
    private final TableRowSorter<TableModel> sorter;

    private final JTextField tTitle = new JTextField(18);
    private final JTextField tDesc  = new JTextField(18);
    private final JTextField tTags  = new JTextField(18);
    private final JTextField tDate  = new JTextField(18); // free text; e.g. "2025-01-12" or "2025-01"

    public QuickStoryFilters(JTable table) {
        super(new GridBagLayout());
        this.table = table;
        this.sorter = new TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);

        setOpaque(true);
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Search"),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        installPlaceholder(tTitle, "Title...");
        installPlaceholder(tDesc,  "Description...");
        installPlaceholder(tTags,  "Tags...");
        installPlaceholder(tDate,  "Date...");

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 10, 4, 10);
        c.gridy = 0;

        addRow(c, "Search by Title", tTitle, 0);
        addRow(c, "Search by Description", tDesc, 2);

        c.gridy = 1;
        addRow(c, "Search by Tags", tTags, 0);
        addRow(c, "Search by Created Date", tDate, 2);

        DocumentListener dl = new DL(this::applyFilters);
        tTitle.getDocument().addDocumentListener(dl);
        tDesc.getDocument().addDocumentListener(dl);
        tTags.getDocument().addDocumentListener(dl);
        tDate.getDocument().addDocumentListener(dl);

        applyFilters();
    }

    private void addRow(GridBagConstraints c, String label, JTextField field, int gridx) {
        JLabel l = new JLabel(label);
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        c.gridx = gridx; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        add(l, c);
        c.gridx = gridx + 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        add(field, c);
    }

    private void applyFilters() {
        List<RowFilter<Object,Object>> fs = new ArrayList<>();
        addText(fs, col("Title"), tTitle);
        addText(fs, col("Description"), tDesc);
        addText(fs, col("Tags"), tTags);

        // Creation/Created date: supports several header variants
        int dCol = firstExisting("CreationDate","CreatedDate","Created Date");
        if (dCol >= 0) addText(fs, dCol, tDate);

        sorter.setRowFilter(fs.isEmpty() ? null : RowFilter.andFilter(fs));
    }

    private void addText(List<RowFilter<Object,Object>> fs, int col, JTextField f) {
        if (col < 0) return;
        String ph = (String) f.getClientProperty("ph");
        String v = f.getText().trim();
        if (v.isEmpty() || v.equals(ph)) return;
        fs.add(RowFilter.regexFilter("(?i)" + Pattern.quote(v), col));
    }

    private int col(String name) {
        TableModel m = table.getModel();
        for (int i = 0; i < m.getColumnCount(); i++) {
            if (name.equalsIgnoreCase(m.getColumnName(i))) return i;
        }
        return -1;
    }
    private int firstExisting(String... names){
        for (String n : names) { int i = col(n); if (i >= 0) return i; }
        return -1;
    }

    private void installPlaceholder(JTextField f, String ph) {
        f.putClientProperty("ph", ph);
        f.setForeground(Color.GRAY);
        f.setText(ph);
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (ph.equals(f.getText())) { f.setText(""); f.setForeground(Color.BLACK); }
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (f.getText().trim().isEmpty()) { f.setForeground(Color.GRAY); f.setText(ph); }
            }
        });
    }

    private static final class DL implements DocumentListener {
        private final Runnable r; DL(Runnable r){this.r=r;}
        public void insertUpdate(DocumentEvent e){r.run();}
        public void removeUpdate(DocumentEvent e){r.run();}
        public void changedUpdate(DocumentEvent e){r.run();}
    }
}
