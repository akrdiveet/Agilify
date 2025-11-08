package agilify;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

public class BrainStormingListUI extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    
    private JTextField searchTitle;
    private JTextField searchDescription;
    private JTextField searchTags;
    private JTextField searchDate;

    public BrainStormingListUI() {
        setTitle("Storming Sessions");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 580);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.decode("#F5F5F5"));
        setLayout(new BorderLayout(0, 15));

        SessionDAO.ensureTable();

        add(createHeader(), BorderLayout.NORTH);
        add(createSearchPanel(), BorderLayout.CENTER);
        add(createTablePanel(), BorderLayout.SOUTH);

        loadSessions();
    }

    // ===== HEADER =====
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        JLabel heading = new JLabel("Storming Sessions");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        header.add(heading, BorderLayout.WEST);

        return header;
    }

    private JPanel createSearchPanel() {
        JPanel search = new JPanel(new GridBagLayout());
        search.setBackground(Color.WHITE);
        search.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 8, 20),
                BorderFactory.createTitledBorder("Search & Filter")));
        
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        searchTitle = new JTextField();
        searchDescription = new JTextField();
        searchTags = new JTextField();
        searchDate = new JTextField();

        setPlaceholder(searchTitle, "Filter by title...");
        setPlaceholder(searchDescription, "Filter by description...");
        setPlaceholder(searchTags, "Filter by tags...");
        setPlaceholder(searchDate, "Filter by date...");

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        search.add(new JLabel("Title:"), gc);
        gc.gridx = 1; gc.weightx = 1;
        search.add(searchTitle, gc);
        
        gc.gridx = 2; gc.weightx = 0;
        search.add(new JLabel("Description:"), gc);
        gc.gridx = 3; gc.weightx = 1;
        search.add(searchDescription, gc);

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        search.add(new JLabel("Tags:"), gc);
        gc.gridx = 1; gc.weightx = 1;
        search.add(searchTags, gc);
        
        gc.gridx = 2; gc.weightx = 0;
        search.add(new JLabel("Created Date:"), gc);
        gc.gridx = 3; gc.weightx = 1;
        search.add(searchDate, gc);

        attachFilterListeners();

        return search;
    }

    private JPanel createTablePanel() {
        model = new DefaultTableModel(
                new Object[]{"ID", "Title", "Description", "Tags", "Created", "Actions"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 5; // Only Actions column editable
            }
        };

        table = new JTable(model);
        table.setRowHeight(32);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(header.getFont().deriveFont(Font.BOLD));
        header.setBackground(new Color(232, 232, 232));
        header.setReorderingAllowed(false);

        TableColumn idCol = table.getColumnModel().getColumn(0);
        idCol.setMinWidth(0);
        idCol.setMaxWidth(0);
        idCol.setPreferredWidth(0);

        table.getColumnModel().getColumn(1).setPreferredWidth(240); // Title
        table.getColumnModel().getColumn(2).setPreferredWidth(420); // Description
        table.getColumnModel().getColumn(3).setPreferredWidth(160); // Tags
        table.getColumnModel().getColumn(4).setPreferredWidth(120); // Created
        table.getColumnModel().getColumn(5).setPreferredWidth(90);  // Actions

        table.getColumn("Actions").setCellRenderer(new ButtonRenderer());
        table.getColumn("Actions").setCellEditor(new ButtonEditor());

        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        JScrollPane scroll = new JScrollPane(table);
        
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 20, 20),
                BorderFactory.createTitledBorder("")));
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        footer.setBackground(Color.WHITE);
        
        JButton refresh = new JButton("Refresh");
        refresh.setFocusPainted(false);
        refresh.addActionListener(e -> loadSessions());
        footer.add(refresh);
        
        tableCard.add(footer, BorderLayout.SOUTH);

        return tableCard;
    }

    private void attachFilterListeners() {
        java.awt.event.KeyAdapter filterListener = new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                applyFilters();
            }
        };

        searchTitle.addKeyListener(filterListener);
        searchDescription.addKeyListener(filterListener);
        searchTags.addKeyListener(filterListener);
        searchDate.addKeyListener(filterListener);
    }

    private void applyFilters() {
        List<RowFilter<Object, Object>> filters = new ArrayList<>();

        String titleText = getFilterText(searchTitle);
        if (!titleText.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + titleText, 1));
        }

        String descText = getFilterText(searchDescription);
        if (!descText.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + descText, 2));
        }

        String tagsText = getFilterText(searchTags);
        if (!tagsText.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + tagsText, 3));
        }

        String dateText = getFilterText(searchDate);
        if (!dateText.isEmpty()) {
            filters.add(RowFilter.regexFilter(dateText, 4));
        }

        if (filters.isEmpty()) {
            sorter.setRowFilter(null); // Show all
        } else {
            sorter.setRowFilter(RowFilter.andFilter(filters)); // Apply all filters
        }
    }

    private String getFilterText(JTextField field) {
        String text = field.getText().trim();
        return text.isEmpty() ? "" : java.util.regex.Pattern.quote(text);
    }

    private void loadSessions() {
        model.setRowCount(0);
        List<Session> sessions = SessionDAO.listAll();
        
        for (Session session : sessions) {
            model.addRow(new Object[]{
                session.id,
                session.title,
                session.description,
                session.tags,
                session.createdDate,
                "Edit"
            });
        }
    }

    private void editSession(int row) {
        int id = (int) model.getValueAt(row, 0);
        String title = (String) model.getValueAt(row, 1);
        String description = (String) model.getValueAt(row, 2);
        String tags = (String) model.getValueAt(row, 3);

        JTextField titleField = new JTextField(title);
        JTextArea descArea = new JTextArea(description, 6, 32);
        JTextField tagsField = new JTextField(tags == null ? "" : tags);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.anchor = GridBagConstraints.WEST;

        gc.gridx = 0; gc.gridy = 0;
        form.add(new JLabel("Title *"), gc);
        gc.gridx = 1; gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1.0;
        form.add(titleField, gc);

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
        form.add(new JLabel("Description *"), gc);
        gc.gridx = 1; gc.fill = GridBagConstraints.BOTH; gc.weighty = 1.0;
        form.add(new JScrollPane(descArea), gc);

        gc.gridx = 0; gc.gridy = 2; gc.weighty = 0; gc.fill = GridBagConstraints.NONE;
        form.add(new JLabel("Tags"), gc);
        gc.gridx = 1; gc.fill = GridBagConstraints.HORIZONTAL;
        form.add(tagsField, gc);

        int result = JOptionPane.showConfirmDialog(this, form, "Edit Session",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            if (titleField.getText().trim().isEmpty() || descArea.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title and Description are required.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            SessionDAO.update(id, titleField.getText().trim(),
                    descArea.getText().trim(), tagsField.getText().trim());
            loadSessions();
        }
    }

    private void setPlaceholder(JTextField field, String placeholder) {
        field.setForeground(Color.GRAY);
        field.setText(placeholder);
        
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getText().trim().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(Color.GRAY);
                }
            }
        });
    }

    private static class ButtonRenderer extends JButton implements TableCellRenderer {
        ButtonRenderer() {
            setOpaque(true);
            setText("Edit");
            setFocusPainted(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int col) {
            return this;
        }
    }

    private class ButtonEditor extends DefaultCellEditor {
        private final JButton button = new JButton("Edit");
        private int currentRow = -1;

        ButtonEditor() {
            super(new JCheckBox());
            button.setFocusPainted(false);
            button.addActionListener(e -> {
                if (currentRow >= 0) {
                    editSession(currentRow);
                }
                fireEditingStopped();
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int col) {
            currentRow = row;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return "Edit";
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> new BrainStormingListUI().setVisible(true));
    }
}