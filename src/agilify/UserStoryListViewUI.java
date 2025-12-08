package agilify;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

// User Story List View
public class UserStoryListViewUI extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    public UserStoryListViewUI() {

        setLayout(new BorderLayout(0, 15));
        setBackground(Color.decode("#F5F5F5"));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        JLabel heading = new JLabel("User Stories");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        header.add(heading, BorderLayout.WEST);

        JButton createBtn = new JButton("Create User Story");
        createBtn.setFont(heading.getFont().deriveFont(Font.PLAIN, 16f));
        createBtn.addActionListener(e -> new CreateUserStoryUI(this::refreshTable).setVisible(true));

        header.add(createBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new Object[]{
                        "Select", "ID", "Title", "Description", "UserAcceptanceTest",
                        "Priority", "BusinessValue", "EffortLevel",
                        "Dependencies", "Tags", "Status",
                        "Linked Sessions", "Assignee", "Edit"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 0 || col == 13;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class;
                return super.getColumnClass(columnIndex);
            }
        };


        // ---------- TABLE INITIALIZATION ----------
        table = new JTable(model);
        table.setRowHeight(32);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));
        table.setFillsViewportHeight(true);

        JTableHeader th = table.getTableHeader();
        th.setFont(th.getFont().deriveFont(Font.BOLD));
        th.setBackground(new Color(232, 232, 232));
        th.setReorderingAllowed(false);

        TableColumnModel colModel = table.getColumnModel();

        TableColumn idCol = colModel.getColumn(1);
        idCol.setMinWidth(0);
        idCol.setMaxWidth(0);
        idCol.setPreferredWidth(0);

        colModel.getColumn(0).setPreferredWidth(40);   // Select
        colModel.getColumn(2).setPreferredWidth(200);  // Title
        colModel.getColumn(3).setPreferredWidth(250);  // Description
        colModel.getColumn(4).setPreferredWidth(250);  // UAT
        colModel.getColumn(5).setPreferredWidth(80);   // Priority
        colModel.getColumn(6).setPreferredWidth(100);  // Business Value
        colModel.getColumn(7).setPreferredWidth(80);   // Effort Level
        colModel.getColumn(8).setPreferredWidth(120);  // Dependencies
        colModel.getColumn(9).setPreferredWidth(120);  // Tags
        colModel.getColumn(10).setPreferredWidth(120); // Status
        colModel.getColumn(11).setPreferredWidth(140); // Linked Sessions
        colModel.getColumn(12).setPreferredWidth(120); // Assignee


        //EDIT COLUMN
        TableColumn editCol = colModel.getColumn(13);
        editCol.setPreferredWidth(80);
        editCol.setCellRenderer(new EditButtonRenderer());
        editCol.setCellEditor(new EditButtonEditor(table, this));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 20, 20),
                BorderFactory.createTitledBorder("")
        ));
        tableCard.add(scroll, BorderLayout.CENTER);


        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);

        body.add(new QuickStoryFilters(table), BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);

        load();
    }


    private void load() {
        // Clear existing rows if reloaded
        model.setRowCount(0);

        List<UserStoryModel> stories = UserStoryDataAccess.getUserStories();

        for (UserStoryModel story : stories) {

            model.addRow(new Object[]{
                    false,                                  // Select checkbox
                    story.getId(),                          // ID
                    story.getTitle(),                       // Title
                    story.getDescription(),                 // Description
                    story.getUserAcceptanceTest(),          // UAT
                    story.getPriority(),                   // Priority
                    story.getBusinessValue(),              // BV
                    story.getEffortLevel(),                // Effort
                    story.getDependenciesTitle(),          // Dependencies (titles)
                    story.getTags(),                       // Tags
                    story.getStatus(),                     // Status
                    story.getLinkedSessionsTitle(),        // Linked Sessions (titles)
                    story.getAssigneeId(),                 // Assignee
                    "Edit"                                  // Edit button
            });
        }
    }

    public void refreshTable() {
        load();
    }


    // Button Renderer for Edit column 
    private static class EditButtonRenderer extends JButton implements TableCellRenderer {

        public EditButtonRenderer() {
            setText("Edit");
            setFocusPainted(false);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {

            setText("Edit");

            if (isSelected) {
                setForeground(table.getSelectionForeground());
                setBackground(table.getSelectionBackground());
            } else {
                setForeground(table.getForeground());
                setBackground(UIManager.getColor("Button.background"));
            }

            return this;
        }
    }


    // Button Editor for Edit column 
    private static class EditButtonEditor extends AbstractCellEditor implements TableCellEditor {

        private final JButton button;
        private final JTable table;
        private final UserStoryListViewUI parent;
        private int currentRow = -1;

        public EditButtonEditor(JTable table, UserStoryListViewUI parent) {

            this.table = table;
            this.parent = parent;

            this.button = new JButton("Edit");
            button.setFocusPainted(false);

            button.addActionListener(e -> {
                if (currentRow >= 0) {

                    int modelRow = table.convertRowIndexToModel(currentRow);
                    int storyId = (int) table.getModel().getValueAt(modelRow, 1); // ID is column 1

                    new EditUserStoryUI(storyId, parent::refreshTable).setVisible(true);
                }

                fireEditingStopped();
            });
        }

        @Override
        public Component getTableCellEditorComponent(
                JTable table, Object value, boolean isSelected, int row, int column) {

            currentRow = row;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return "Edit";
        }
    }


    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("User Story Viewer");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            frame.getContentPane().add(new UserStoryListViewUI());

            frame.setSize(1400, 700);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
