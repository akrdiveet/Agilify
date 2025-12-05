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

    private final JTextField tTitle = new JTextField(18);
    private final JTextField tDesc = new JTextField(18);
    private final JTextField tTags = new JTextField(18);
    private final JTextField tSession = new JTextField(18);
    private final JTextField tDate;

    private final JComboBox<String> cStatus;

    private final JComboBox<String> cPriority;
    private final JComboBox<String> cBV;
    private final JComboBox<String> cEffort;

    private final int dateCol;
    private final int sessionCol;

    public QuickStoryFilters(JTable table) {
        super(new GridBagLayout());
        this.table = table;
        this.sorter = new TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);

        setOpaque(true);
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Search"),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        dateCol = firstExisting("CreationDate", "CreatedDate", "Created Date");
        sessionCol = firstExisting(
                "Session", "Sessions",
                "LinkedSession", "Linked Sessions",
                "StormingSession", "Storming Sessions",
                "Dependencies", "Tags"
        );

        installPlaceholder(tTitle, "Title...");
        installPlaceholder(tDesc, "Description...");
        installPlaceholder(tTags, "Tags...");
        installPlaceholder(tSession, "Session...");

        if (dateCol >= 0) {
            tDate = new JTextField(18);
            installPlaceholder(tDate, "Date...");
        } else {
            tDate = null;
        }

        cStatus = new JComboBox<>(loadStatusOptions());

        cPriority = new JComboBox<>(loadPriorityOptions());

        cBV = new JComboBox<>(new String[]{"All","1","2","3","4","5"});

        cEffort = new JComboBox<>(loadEffortOptions());

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 10, 4, 10);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        addLabeled(c, 0, 0, "Search by Title", tTitle);
        addLabeled(c, 2, 0, "Search by Description", tDesc);

        addLabeled(c, 0, 1, "Priority", cPriority);
        addLabeled(c, 2, 1, "Status", cStatus);

        addLabeled(c, 0, 2, "Business Value", cBV);
        addLabeled(c, 2, 2, "Effort Level", cEffort);

        addLabeled(c, 0, 3, "Linked Sessions", tSession);
        addLabeled(c, 2, 3, "Search by Tags", tTags);

        if (tDate != null) {
            addLabeled(c, 0, 4, "Search by Created Date", tDate);
        }

        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> {
            clearField(tTitle);
            clearField(tDesc);
            clearField(tTags);
            clearField(tSession);
            if (tDate != null) clearField(tDate);

            cPriority.setSelectedIndex(0);
            cStatus.setSelectedIndex(0);
            cBV.setSelectedIndex(0);
            cEffort.setSelectedIndex(0);

            sorter.setRowFilter(null);
        });

        c.gridx = 3;
        c.gridy = 5;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        add(clearBtn, c);

        DocumentListener dl = new DL(this::applyFilters);
        tTitle.getDocument().addDocumentListener(dl);
        tDesc.getDocument().addDocumentListener(dl);
        tTags.getDocument().addDocumentListener(dl);
        tSession.getDocument().addDocumentListener(dl);
        if (tDate != null) tDate.getDocument().addDocumentListener(dl);

        cPriority.addActionListener(e -> applyFilters());
        cStatus.addActionListener(e -> applyFilters());
        cBV.addActionListener(e -> applyFilters());
        cEffort.addActionListener(e -> applyFilters());

        applyFilters();
    }

    private void applyFilters() {
        List<RowFilter<Object, Object>> filters = new ArrayList<>();

        addTextFilter(filters, col("Title"), tTitle);
        addTextFilter(filters, col("Description"), tDesc);
        addTextFilter(filters, col("Tags"), tTags);

        if (tDate != null && dateCol >= 0)
            addTextFilter(filters, dateCol, tDate);

        String p = (String) cPriority.getSelectedItem();
        if (p != null && !"All".equalsIgnoreCase(p)) {
            int col = col("Priority");
            if (col >= 0) filters.add(exactMatch(col, p));
        }

        String st = (String) cStatus.getSelectedItem();
        int statusCol = col("Status");
        if (statusCol >= 0 && st != null && !"All".equalsIgnoreCase(st)) {
            filters.add(exactMatch(statusCol, st));
        }

        String bv = (String) cBV.getSelectedItem();
        if (bv != null && !"All".equalsIgnoreCase(bv)) {
            int col = col("BusinessValue");
            if (col >= 0) filters.add(exactMatch(col, bv));
        }

        String eff = (String) cEffort.getSelectedItem();
        if (eff != null && !"All".equalsIgnoreCase(eff)) {
            int col = col("EffortLevel");
            if (col >= 0) filters.add(exactMatch(col, eff));
        }

        if (sessionCol >= 0)
            addTextFilter(filters, sessionCol, tSession);

        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    private RowFilter<Object, Object> exactMatch(int col, String value) {
        String rx = "(?i)^\\s*" + Pattern.quote(value.trim()) + "\\s*$";
        return RowFilter.regexFilter(rx, col);
    }

    private void addTextFilter(List<RowFilter<Object, Object>> fs, int col, JTextField field) {
        if (col < 0 || field == null) return;
        String ph = (String) field.getClientProperty("ph");
        String v = field.getText().trim();
        if (v.isEmpty() || v.equals(ph)) return;
        fs.add(RowFilter.regexFilter("(?i)" + Pattern.quote(v), col));
    }

    private int col(String name) {
        TableModel m = table.getModel();
        for (int i = 0; i < m.getColumnCount(); i++)
            if (name.equalsIgnoreCase(m.getColumnName(i)))
                return i;
        return -1;
    }

    private int firstExisting(String... names) {
        for (String n : names) {
            int i = col(n);
            if (i >= 0) return i;
        }
        return -1;
    }

    private String[] loadStatusOptions() {
        List<String> s = new ArrayList<>();
        s.add("All");
        s.add("Draft");
        s.add("Sprint Ready");
        s.add("In Progress");
        s.add("Completed");
        return s.toArray(new String[0]);
    }

    private String[] loadPriorityOptions() {
        Set<String> found = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        int col = col("Priority");

        if (col >= 0) {
            TableModel m = table.getModel();
            for (int r = 0; r < m.getRowCount(); r++) {
                Object v = m.getValueAt(r, col);
                if (v != null) found.add(v.toString().trim());
            }
        }

        List<String> list = new ArrayList<>();
        list.add("All");

        if (found.isEmpty()) list.addAll(Arrays.asList("High", "Medium", "Low"));
        else list.addAll(found);

        return list.toArray(new String[0]);
    }

    private String[] loadNumberOptions(String columnName, int fallbackMax) {
        Set<Integer> nums = new TreeSet<>();
        int col = col(columnName);

        if (col >= 0) {
            TableModel m = table.getModel();
            for (int r = 0; r < m.getRowCount(); r++) {
                try {
                    Object v = m.getValueAt(r, col);
                    if (v != null) nums.add(Integer.parseInt(v.toString().trim()));
                } catch (Exception ignore) {}
            }
        }

        List<String> list = new ArrayList<>();
        list.add("All");

        if (nums.isEmpty()) {
            for (int i = 1; i <= fallbackMax; i++) list.add(String.valueOf(i));
        } else {
            for (Integer i : nums) list.add(String.valueOf(i));
        }

        return list.toArray(new String[0]);
    }

    private String[] loadEffortOptions() {
        int[] allowed = {1, 2, 3, 5, 8, 13};

        Set<Integer> nums = new TreeSet<>();
        int col = col("EffortLevel");

        if (col >= 0) {
            TableModel m = table.getModel();
            for (int r = 0; r < m.getRowCount(); r++) {
                try {
                    Object v = m.getValueAt(r, col);
                    if (v != null) nums.add(Integer.parseInt(v.toString().trim()));
                } catch (Exception ignore) { }
            }
        }

        List<String> list = new ArrayList<>();
        list.add("All");

        boolean filterToPresent = (col >= 0 && !nums.isEmpty());

        for (int a : allowed) {
            if (!filterToPresent || nums.contains(a)) {
                list.add(String.valueOf(a));
            }
        }

        return list.toArray(new String[0]);
    }

    private void installPlaceholder(JTextField f, String ph) {
        f.putClientProperty("ph", ph);
        f.setForeground(Color.GRAY);
        f.setText(ph);

        f.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (f.getText().equals(ph)) {
                    f.setText("");
                    f.setForeground(Color.BLACK);
                }
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (f.getText().trim().isEmpty()) {
                    f.setText(ph);
                    f.setForeground(Color.GRAY);
                }
            }
        });
    }

    private void clearField(JTextField f) {
        f.setText("");
        restorePlaceholderIfNeeded(f);
    }

    private void restorePlaceholderIfNeeded(JTextField f) {
        String ph = (String) f.getClientProperty("ph");
        if (f.getText().trim().isEmpty()) {
            f.setText(ph);
            f.setForeground(Color.GRAY);
        }
    }

    private static class DL implements DocumentListener {
        private final Runnable r;
        DL(Runnable r) { this.r = r; }
        public void insertUpdate(DocumentEvent e) { r.run(); }
        public void removeUpdate(DocumentEvent e) { r.run(); }
        public void changedUpdate(DocumentEvent e) { r.run(); }
    }

    private void addLabeled(GridBagConstraints c, int gridx, int gridy,
                            String label, JComponent comp) {

        JLabel lbl = new JLabel(label);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));

        c.gridx = gridx;
        c.gridy = gridy;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        add(lbl, c);

        c.gridx = gridx + 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        add(comp, c);
    }
}