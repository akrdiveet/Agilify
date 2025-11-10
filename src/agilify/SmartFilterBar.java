// File: SmartFilterBar.java
package agilify;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Drop‑in search bar for BrainStormingListUI (cols: 1=Title, 2=Desc, 3=Tags, 4=Created). */
public class SmartFilterBar extends JPanel {
    private final JTextField tTitle = field("Title...");
    private final JTextField tDesc  = field("Description...");
    private final JTextField tTags  = field("Tags (comma = OR)...");
    private final JTextField tDate  = field("Created date...");
    private TableRowSorter<DefaultTableModel> sorter;

    public SmartFilterBar() {
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 8, 20),
                BorderFactory.createTitledBorder("Search")));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx=0; gc.gridy=0; gc.weightx=0; add(new JLabel("Title"), gc);
        gc.gridx=1; gc.weightx=1; add(tTitle, gc);
        gc.gridx=2; gc.weightx=0; add(new JLabel("Description"), gc);
        gc.gridx=3; gc.weightx=1; add(tDesc, gc);

        gc.gridx=0; gc.gridy=1; gc.weightx=0; add(new JLabel("Tags"), gc);
        gc.gridx=1; gc.weightx=1; add(tTags, gc);
        gc.gridx=2; gc.weightx=0; add(new JLabel("Created"), gc);
        gc.gridx=3; gc.weightx=1; add(tDate, gc);

        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e){ update(); }
            public void removeUpdate(DocumentEvent e){ update(); }
            public void changedUpdate(DocumentEvent e){ update(); }
        };
        tTitle.getDocument().addDocumentListener(dl);
        tDesc .getDocument().addDocumentListener(dl);
        tTags .getDocument().addDocumentListener(dl);
        tDate .getDocument().addDocumentListener(dl);
    }

    public SmartFilterBar(TableRowSorter<DefaultTableModel> s){ this(); setSorter(s); }
    public void setSorter(TableRowSorter<DefaultTableModel> s){ this.sorter = s; update(); }

    private void update() {
        if (sorter == null) return;
        List<RowFilter<Object,Object>> fs = new ArrayList<>();

        String title = clean(tTitle), desc = clean(tDesc), tags = clean(tTags), date = clean(tDate);
        if (!title.isEmpty()) fs.add(RowFilter.regexFilter("(?i)"+Pattern.quote(title), 1));
        if (!desc .isEmpty()) fs.add(RowFilter.regexFilter("(?i)"+Pattern.quote(desc ), 2));
        if (!tags .isEmpty()) {
            List<RowFilter<Object,Object>> any = new ArrayList<>();
            for (String t : tags.split("[,;\\s]+"))
                if (!t.isBlank()) any.add(RowFilter.regexFilter("(?i)"+Pattern.quote(t), 3));
            if (!any.isEmpty()) fs.add(RowFilter.orFilter(any)); // any tag
        }
        if (!date .isEmpty()) fs.add(RowFilter.regexFilter(Pattern.quote(date), 4)); // simple contains

        sorter.setRowFilter(fs.isEmpty()? null : RowFilter.andFilter(fs));
    }

    private static String clean(JTextField f){
        String hint = (String) f.getClientProperty("hint");
        String v = f.getText().trim();
        return v.equals(hint) ? "" : v;
    }
    private static JTextField field(String hint){
        JTextField f = new JTextField();
        f.putClientProperty("hint", hint);
        f.setForeground(Color.GRAY); f.setText(hint);
        f.addFocusListener(new java.awt.event.FocusAdapter(){
            public void focusGained(java.awt.event.FocusEvent e){
                if(f.getText().equals(hint)){ f.setText(""); f.setForeground(Color.BLACK); }
            }
            public void focusLost(java.awt.event.FocusEvent e){
                if(f.getText().isBlank()){ f.setText(hint); f.setForeground(Color.GRAY); }
            }
        });
        return f;
    }
}
