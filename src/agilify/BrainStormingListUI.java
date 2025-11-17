package agilify;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.util.regex.Pattern;

public class BrainStormingListUI extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private static final List<String> EDIT_ALLOWED_ROLES = 
            List.of("Product Owner", "Stakeholder");

    public BrainStormingListUI() {
        // as a JPanel we shouldn't call setSize / setLocation etc.
        setLayout(new BorderLayout(0, 15));
        setBackground(Color.decode("#F5F5F5"));

        SessionDAO.ensureTable();

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        JLabel heading = new JLabel("Storming Sessions");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        header.add(heading, BorderLayout.WEST);
        
        String role = UserManager.getInstance().getLoggedUser().getRole();
        if (EDIT_ALLOWED_ROLES.contains(role)) {
            header.add(new CreateSessionButton(role), BorderLayout.EAST);
        }

        add(header, BorderLayout.NORTH);

        // Search panel (put in NORTH so it doesn't expand vertically)
        JPanel search = new JPanel(new GridBagLayout());
        search.setBackground(Color.WHITE);
        search.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 8, 20),
                BorderFactory.createTitledBorder("Search")));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JTextField tTitle = new JTextField(); hint(tTitle, "Title...");
        JTextField tDesc  = new JTextField(); hint(tDesc , "Description...");
        JTextField tTags  = new JTextField(); hint(tTags , "Tags...");
        JTextField tDate  = new JTextField(); hint(tDate , "Date...");

        gc.gridx=0; gc.gridy=0; gc.weightx=0; search.add(new JLabel("Search by Title"), gc);
        gc.gridx=1; gc.weightx=1; search.add(tTitle, gc);
        gc.gridx=2; gc.weightx=0; search.add(new JLabel("Search by Description"), gc);
        gc.gridx=3; gc.weightx=1; search.add(tDesc, gc);

        gc.gridx=0; gc.gridy=1; gc.weightx=0; search.add(new JLabel("Search by Tags"), gc);
        gc.gridx=1; gc.weightx=1; search.add(tTags, gc);
        gc.gridx=2; gc.weightx=0; search.add(new JLabel("Search by Created Date"), gc);
        gc.gridx=3; gc.weightx=1; search.add(tDate, gc);

        // place the search panel above the table area
        add(search, BorderLayout.BEFORE_FIRST_LINE);

        // Table / card
        model = new DefaultTableModel(
                new Object[]{"ID","Title","Description","Tags","Created","View","Actions"}, 0) {
            @Override public boolean isCellEditable(int r,int c){ return c==5 || c==6; } // View or Actions
        };

        table = new JTable(model);
        table.setRowHeight(32);
        table.setShowGrid(true);
        table.setGridColor(new Color(220,220,220));
        table.setFillsViewportHeight(true);
     // Double-click a row to open the View window
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int vr = table.getSelectedRow();
                    if (vr < 0) return;
                    int mr = table.convertRowIndexToModel(vr);
                    viewRow(mr);
                }
            }
        });
        JTableHeader th = table.getTableHeader();
        th.setFont(th.getFont().deriveFont(Font.BOLD));
        th.setBackground(new Color(232,232,232));
        th.setReorderingAllowed(false);

        // hide the ID column
        TableColumn idCol = table.getColumnModel().getColumn(0);
        idCol.setMinWidth(0); idCol.setMaxWidth(0); idCol.setPreferredWidth(0);

        // column sizing
        table.getColumnModel().getColumn(1).setPreferredWidth(240); // Title
        table.getColumnModel().getColumn(2).setPreferredWidth(420); // Description
        table.getColumnModel().getColumn(3).setPreferredWidth(160); // Tags
        table.getColumnModel().getColumn(4).setPreferredWidth(120); // Created
        table.getColumnModel().getColumn(5).setPreferredWidth(80);  // View
        table.getColumnModel().getColumn(6).setPreferredWidth(90);  // Actions (Edit)

        // Edit button renderer/editor
        table.getColumn("Actions").setCellRenderer(new ButtonRenderer());
        table.getColumn("Actions").setCellEditor(new ButtonEditor());
        table.getColumn("View").setCellRenderer(new ViewRenderer());
        table.getColumn("View").setCellEditor(new ViewEditor());

        JScrollPane scroll = new JScrollPane(table);
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 20, 20),
                BorderFactory.createTitledBorder("")));
        tableCard.add(scroll, BorderLayout.CENTER);

        // footer with Refresh (right)
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        footer.setBackground(Color.WHITE);
        JButton refresh = new JButton("Refresh");
        refresh.setFocusPainted(false);
        refresh.addActionListener(e -> load());
        footer.add(refresh);
        tableCard.add(footer, BorderLayout.SOUTH);
        
        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.add(search, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        
        add(body, BorderLayout.CENTER);

        // filtering
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        java.awt.event.KeyAdapter ka = new java.awt.event.KeyAdapter(){
            public void keyReleased(java.awt.event.KeyEvent e){
                List<RowFilter<Object,Object>> fs = new ArrayList<>();

                if (isRealText(tTitle)) fs.add(RowFilter.regexFilter("(?i)"+Pattern.quote(tTitle.getText()), 1));
                if (isRealText(tDesc )) fs.add(RowFilter.regexFilter("(?i)"+Pattern.quote(tDesc .getText()), 2));
                if (isRealText(tTags )) fs.add(RowFilter.regexFilter("(?i)"+Pattern.quote(tTags .getText()), 3));
                if (isRealText(tDate )) fs.add(RowFilter.regexFilter(Pattern.quote(tDate .getText()), 4));

                sorter.setRowFilter(fs.isEmpty()? null : RowFilter.andFilter(fs));
            }
        };
        tTitle.addKeyListener(ka); tDesc.addKeyListener(ka); tTags.addKeyListener(ka); tDate.addKeyListener(ka);

        // populate table
        load();
    }

    /** Fill table from DB */
    private void load() {
        model.setRowCount(0);
        List<Session> rows = SessionDAO.listAll();
        for (Session s : rows) {
        	model.addRow(new Object[]{ s.id, s.title, s.description, s.tags, s.createdDate, "View", "Edit" });
        }
    }

    private static class ButtonRenderer extends JButton implements TableCellRenderer {
        private final String role = UserManager.getInstance().getLoggedUser().getRole();
        ButtonRenderer(){ 
        	setOpaque(true); 
        	setText("Edit"); 
        	setFocusPainted(false); 
        	}
        public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c){ 
        	if (!EDIT_ALLOWED_ROLES.contains(role)) {
            return new JPanel();
        }
        return this; }
    }

    private class ButtonEditor extends DefaultCellEditor {
        private final JButton btn = new JButton("Edit");
        private final String role = UserManager.getInstance().getLoggedUser().getRole();
        private int row = -1;
        ButtonEditor(){ super(new JCheckBox());
            btn.setFocusPainted(false);
            btn.addActionListener(e -> { if(row>=0){ editRow(row); } fireEditingStopped(); });
        }
        public Component getTableCellEditorComponent(JTable t,Object v,boolean s,int r,int c){ 
        	row=r; 
	        if (!EDIT_ALLOWED_ROLES.contains(role)) {
	            return new JPanel(); // disabled
	        }
	        return btn; 
	        }
        public Object getCellEditorValue(){ return "Edit"; }
    }
    private static class ViewRenderer extends JButton implements TableCellRenderer {
        ViewRenderer() {
            setOpaque(true);
            setText("View");        
            setFocusPainted(false);
        }
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            return this;            
        }
    }

    private class ViewEditor extends DefaultCellEditor {
        private final JButton btn = new JButton("View");
        private int row = -1;

        ViewEditor() {
            super(new JCheckBox());
            btn.setFocusPainted(false);
            btn.addActionListener(e -> {
                if (row >= 0) {
                    int modelRow = table.convertRowIndexToModel(row);
                    viewRow(modelRow);              // open read-only window
                }
                fireEditingStopped();
            });
        }
        @Override
        public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int r, int c) {
            row = r;
            return btn;                             // identical to your ButtonEditor
        }
        @Override
        public Object getCellEditorValue() { return "View"; }
    }
    private void editRow(int row) {
        int id      = (int)    model.getValueAt(row, 0);
        String title= (String) model.getValueAt(row, 1);
        String desc = (String) model.getValueAt(row, 2);
        String tags = (String) model.getValueAt(row, 3);

        JTextField fTitle = new JTextField(title);
        JTextArea  fDesc  = new JTextArea(desc, 6, 32);
        JTextField fTags  = new JTextField(tags == null ? "" : tags);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6,6,6,6);
        gc.gridx=0; gc.gridy=0; gc.anchor=GridBagConstraints.WEST;
        form.add(new JLabel("Title *"), gc);
        gc.gridx=1; gc.fill=GridBagConstraints.HORIZONTAL; gc.weightx=1.0;
        form.add(fTitle, gc);

        gc.gridx=0; gc.gridy++; gc.weightx=0; gc.fill=GridBagConstraints.NONE;
        form.add(new JLabel("Description *"), gc);
        gc.gridx=1; gc.fill=GridBagConstraints.BOTH; gc.weighty=1.0;
        form.add(new JScrollPane(fDesc), gc);

        gc.gridx=0; gc.gridy++; gc.weighty=0; gc.fill=GridBagConstraints.NONE;
        form.add(new JLabel("Tags"), gc);
        gc.gridx=1; gc.fill=GridBagConstraints.HORIZONTAL;
        form.add(fTags, gc);

        int res = JOptionPane.showConfirmDialog(this, form, "Edit Session", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            if (fTitle.getText().trim().isEmpty() || fDesc.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title and Description are required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            SessionDAO.update(id, fTitle.getText().trim(), fDesc.getText().trim(), fTags.getText().trim());
            load();
        }
    }
    private void viewRow(int row) {
        int id = (int) model.getValueAt(row, 0);
        Session session = SessionDAO.getSessionById(id);
        if (session != null) {
            new ViewStormingSessionUI(session).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Session not found!",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private static void hint(JTextField field, String text) {
        field.setName(text);
        field.setForeground(Color.GRAY);
        field.setText(text);
        field.addFocusListener(new java.awt.event.FocusAdapter(){
            public void focusGained(java.awt.event.FocusEvent e){
                if(field.getText().equals(text)){ field.setText(""); field.setForeground(Color.BLACK); }
            }
            public void focusLost(java.awt.event.FocusEvent e){
                if(field.getText().isBlank()){ field.setText(text); field.setForeground(Color.GRAY); }
            }
        });
    }

    // checks if the textfield contains user-typed content (not the placeholder)
    private static boolean isRealText(JTextField f) {
        String placeholder = f.getName();
        String txt = f.getText();
        return txt != null && !txt.isBlank() && (placeholder == null || !txt.equals(placeholder));
    }
}
