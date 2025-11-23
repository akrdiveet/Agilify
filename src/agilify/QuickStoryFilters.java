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

    private final JTextField tTitle = new JTextField(10);
    private final JTextField tDesc = new JTextField(10);
    private final JComboBox<String> cPriority = new JComboBox<>(new String[]{"All","High","Medium","Low"});
    private final JSpinner sMinBV = new JSpinner(new SpinnerNumberModel(0, 0, 9999, 1));
    private final JSpinner sMaxBV = new JSpinner(new SpinnerNumberModel(9999, 0, 9999, 1));
    private final JTextField tTag = new JTextField(8);
    private final JTextField tSession = new JTextField(8);

    public QuickStoryFilters(JTable table) {
        super(new FlowLayout(FlowLayout.LEFT, 8, 6));
        this.table = table;
        this.sorter = new TableRowSorter<>(table.getModel());
        table.setRowSorter(sorter);

        add(new JLabel("Title")); add(tTitle);
        add(new JLabel("Desc"));  add(tDesc);
        add(new JLabel("Priority")); add(cPriority);
        add(new JLabel("BV")); add(sMinBV); add(new JLabel("to")); add(sMaxBV);
        add(new JLabel("Tag")); add(tTag);
        add(new JLabel("Session")); add(tSession);
        JButton clear = new JButton("Clear");
        clear.addActionListener(e -> { tTitle.setText(""); tDesc.setText(""); tTag.setText(""); tSession.setText("");
                                       cPriority.setSelectedIndex(0); sMinBV.setValue(0); sMaxBV.setValue(9999); });
        add(clear);

        DocumentListener dl = new DL(this::applyFilters);
        tTitle.getDocument().addDocumentListener(dl);
        tDesc.getDocument().addDocumentListener(dl);
        tTag.getDocument().addDocumentListener(dl);
        tSession.getDocument().addDocumentListener(dl);
        cPriority.addActionListener(e -> applyFilters());
        sMinBV.addChangeListener(e -> applyFilters());
        sMaxBV.addChangeListener(e -> applyFilters());

        applyFilters();
    }

    private int col(String name) {
        TableModel m = table.getModel();
        for (int i = 0; i < m.getColumnCount(); i++) {
            if (name.equalsIgnoreCase(m.getColumnName(i))) return i;
        }
        return -1;
    }

    private void addText(List<RowFilter<Object, Object>> fs, int col, String txt) {
        if (col >= 0 && txt != null && !txt.trim().isEmpty()) {
            fs.add(RowFilter.regexFilter("(?i)" + Pattern.quote(txt.trim()), col));
        }
    }

    private void applyFilters() {
        List<RowFilter<Object, Object>> fs = new ArrayList<>();
        addText(fs, col("Title"), tTitle.getText());
        addText(fs, col("Description"), tDesc.getText());
        String p = (String) cPriority.getSelectedItem();
        if (p != null && !"All".equalsIgnoreCase(p)) {
            fs.add(RowFilter.regexFilter("(?i)^\\s*" + Pattern.quote(p) + "\\s*$", col("Priority")));
        }
        int bvCol = col("BusinessValue");
        if (bvCol >= 0) {
            int min = (Integer) sMinBV.getValue(), max = (Integer) sMaxBV.getValue();
            fs.add(new RowFilter<Object, Object>() {
                @Override public boolean include(Entry<?, ?> e) {
                    Object v = e.getValue(bvCol);
                    if (!(v instanceof Number)) return true;
                    int n = ((Number) v).intValue();
                    return n >= min && n <= max;
                }
            });
        }
        addText(fs, col("Tags"), tTag.getText());
        int sessionCol = col("Session");                   // falls back to Tags if Session column not present
        if (sessionCol < 0) sessionCol = col("Tags");
        addText(fs, sessionCol, tSession.getText());

        sorter.setRowFilter(fs.isEmpty() ? null : RowFilter.andFilter(fs));
    }

    private static final class DL implements DocumentListener {
        private final Runnable r; DL(Runnable r){this.r=r;}
        public void insertUpdate(DocumentEvent e){r.run();}
        public void removeUpdate(DocumentEvent e){r.run();}
        public void changedUpdate(DocumentEvent e){r.run();}
    }
}