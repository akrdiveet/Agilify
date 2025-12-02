package agilify;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

public class QuickStoryFilters extends JPanel {
    private final JTable table;
    private final TableRowSorter<TableModel> sorter;

    private final JTextField tTitle   = new JTextField(18);
    private final JTextField tDesc    = new JTextField(18);
    private final JTextField tTags    = new JTextField(18);
    private final JTextField tDate    = new JTextField(18);
    private final JTextField tSession = new JTextField(18);

    private final JComboBox<String> cPriority;
    private final JSpinner sMinBV = new JSpinner(new SpinnerNumberModel(0,     0, 999999, 1));
    private final JSpinner sMaxBV = new JSpinner(new SpinnerNumberModel(9999,  0, 999999, 1));

    public QuickStoryFilters(JTable table) {
        super(new GridBagLayout());
        this.table  = table;
        this.sorter = new TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);

        setOpaque(true);
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Search"),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        installPlaceholder(tTitle,   "Title...");
        installPlaceholder(tDesc,    "Description...");
        installPlaceholder(tTags,    "Tags...");
        installPlaceholder(tDate,    "Date...");
        installPlaceholder(tSession, "Session...");

        cPriority = new JComboBox<>(loadPriorityOptions());
        cPriority.setPrototypeDisplayValue("LongestValueHere");

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 10, 4, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        addLabeled(c, 0, 0, "Search by Title", tTitle);
        addLabeled(c, 2, 0, "Search by Description", tDesc);

        addLabeled(c, 0, 1, "Search by Tags", tTags);
        addLabeled(c, 2, 1, "Search by Created Date", tDate);

        addLabeled(c, 0, 2, "Priority", cPriority);
        JPanel bvPane = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        bvPane.setOpaque(false);
        bvPane.add(sMinBV);
        bvPane.add(new JLabel("to"));
        bvPane.add(sMaxBV);
        addLabeled(c, 2, 2, "Business Value", bvPane);

        addLabeled(c, 0, 3, "Linked Sessions", tSession);
        JButton clear = new JButton("Clear");
        clear.addActionListener(e -> {
            tTitle.setText(""); tDesc.setText(""); tTags.setText(""); tDate.setText(""); tSession.setText("");
            cPriority.setSelectedIndex(0);
            sMinBV.setValue(0); sMaxBV.setValue(9999);
            for (JTextField f : new JTextField[]{tTitle, tDesc, tTags, tDate, tSession}) restorePlaceholderIfEmpty(f);
        });
        c.gridx = 3; c.gridy = 3; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        add(clear, c);

        DocumentListener dl = new DL(this::applyFilters);
        tTitle.getDocument().addDocumentListener(dl);
        tDesc.getDocument().addDocumentListener(dl);
        tTags.getDocument().addDocumentListener(dl);
        tDate.getDocument().addDocumentListener(dl);
        tSession.getDocument().addDocumentListener(dl);
        cPriority.addActionListener(e -> applyFilters());
        sMinBV.addChangeListener(e -> applyFilters());
        sMaxBV.addChangeListener(e -> applyFilters());

        applyFilters();
    }

    private void addLabeled(GridBagConstraints c, int gridx, int gridy, String label, JComponent comp) {
        JLabel l = new JLabel(label);
        l.setFont(l.getFont().deriveFont(Font.BOLD));

        c.gridx = gridx; c.gridy = gridy; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        add(l, c);

        c.gridx = gridx + 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        add(comp, c);
    }

    private void applyFilters() {
        List<RowFilter<Object, Object>> fs = new ArrayList<>();

        addText(fs, col("Title"), tTitle);
        addText(fs, col("Description"), tDesc);
        addText(fs, col("Tags"), tTags);

        int dateCol = firstExisting("CreationDate", "CreatedDate", "Created Date");
        if (dateCol >= 0) addText(fs, dateCol, tDate);

        String p = (String) cPriority.getSelectedItem();
        if (p != null && !"All".equalsIgnoreCase(p)) {
            int pCol = col("Priority");
            if (pCol >= 0) fs.add(RowFilter.regexFilter("(?i)^\\s*" + Pattern.quote(p) + "\\s*$", pCol));
        }

        int bvCol = col("BusinessValue");
        if (bvCol >= 0) {
            int min = ((Number) sMinBV.getValue()).intValue();
            int max = ((Number) sMaxBV.getValue()).intValue();
            fs.add(new RowFilter<Object, Object>() {
                @Override public boolean include(Entry<?, ?> e) {
                    Object v = e.getValue(bvCol);
                    if (v == null) return true;
                    try {
                        int n = (v instanceof Number) ? ((Number) v).intValue() : Integer.parseInt(v.toString().trim());
                        return n >= min && n <= max;
                    } catch (NumberFormatException ex) {
                        return true; // ignore non-numeric rows
                    }
                }
            });
        }

        int sCol = firstExisting("Session", "Sessions", "LinkedSession", "Linked Sessions", "StormingSession", "Storming Sessions");
        if (sCol < 0) sCol = col("Tags");
        addText(fs, sCol, tSession);

        sorter.setRowFilter(fs.isEmpty() ? null : RowFilter.andFilter(fs));
    }

    private void addText(List<RowFilter<Object, Object>> fs, int col, JTextField field) {
        if (col < 0) return;
        String ph = (String) field.getClientProperty("ph");
        String v  = field.getText().trim();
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
    private int firstExisting(String... names) {
        for (String n : names) { int i = col(n); if (i >= 0) return i; }
        return -1;
    }

    private String[] loadPriorityOptions() {
        Set<String> found = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        int pCol = col("Priority");
        if (pCol >= 0) {
            TableModel m = table.getModel();
            for (int r = 0; r < m.getRowCount(); r++) {
                Object v = m.getValueAt(r, pCol);
                if (v != null) {
                    String s = v.toString().trim();
                    if (!s.isEmpty()) found.add(s);
                }
            }
        }
        java.util.List<String> list = new ArrayList<>();
        list.add("All");
        if (found.isEmpty()) {
            list.addAll(Arrays.asList("High", "Medium", "Low"));
        } else {
            list.addAll(found);
        }
        return list.toArray(new String[0]);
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
    private void restorePlaceholderIfEmpty(JTextField f) {
        String ph = (String) f.getClientProperty("ph");
        if (ph != null && f.getText().trim().isEmpty()) {
            f.setForeground(Color.GRAY);
            f.setText(ph);
        }
    }

    private static final class DL implements DocumentListener {
        private final Runnable r; DL(Runnable r){ this.r = r; }
        public void insertUpdate(DocumentEvent e){ r.run(); }
        public void removeUpdate(DocumentEvent e){ r.run(); }
        public void changedUpdate(DocumentEvent e){ r.run(); }
    }
}
