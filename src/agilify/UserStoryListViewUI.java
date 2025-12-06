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


        add(header, BorderLayout.NORTH);
        
        User u = UserManager.getInstance().getLoggedUser();
        boolean isPO = u != null && u.getRole() != null
                && u.getRole().trim().equalsIgnoreCase("Product Owner");
        
        JButton createBtn = new JButton("+ User Story");
        createBtn.setFont(heading.getFont().deriveFont(Font.PLAIN, 16f));
        createBtn.addActionListener(e -> {
        	// Open the create form
        	new CreateUserStoryUI(this::refreshTable).setVisible(true);
        });
        
        JButton exportBtn = new JButton("Export To Jira");
        exportBtn.setFont(heading.getFont().deriveFont(Font.PLAIN, 16f));
        
        //add to UI and permission for PO only to view the create user story and export to jira options
        JPanel functionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10,0));
        functionButtons.setOpaque(false);
        functionButtons.add(createBtn);
        functionButtons.add(exportBtn);
        functionButtons.setVisible(isPO);
        
        header.add(functionButtons, BorderLayout.EAST);
        
        model = new DefaultTableModel(
                new Object[]{
                        "ID", "Title", "Description", "UserAcceptanceTest", "Priority",
                        "BusinessValue", "EffortLevel", "Dependencies", "Tags", "Status", "LinkedSessions", "Assignee", "Edit"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                // Only Edit column is editable 
                return col == 12;
            }
        };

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

        
        TableColumn idCol = colModel.getColumn(0);
        idCol.setMinWidth(0);
        idCol.setMaxWidth(0);
        idCol.setPreferredWidth(0);

        colModel.getColumn(1).setPreferredWidth(200);
        colModel.getColumn(2).setPreferredWidth(250);
        colModel.getColumn(3).setPreferredWidth(250);
        colModel.getColumn(4).setPreferredWidth(80);
        colModel.getColumn(5).setPreferredWidth(100);
        colModel.getColumn(6).setPreferredWidth(80);
        colModel.getColumn(7).setPreferredWidth(120);
        colModel.getColumn(8).setPreferredWidth(120);
        colModel.getColumn(9).setPreferredWidth(100);
        colModel.getColumn(10).setPreferredWidth(120);
        colModel.getColumn(11).setPreferredWidth(120);

        // Edit column
        TableColumn editCol = colModel.getColumn(12);
        editCol.setPreferredWidth(80);
        editCol.setCellRenderer(new EditButtonRenderer());
        editCol.setCellEditor(new EditButtonEditor(table, this));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 20, 20),
                BorderFactory.createTitledBorder("")));
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.add(tableCard, BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);

        load();
    }

    private void load() {
        // Clear existing rows if reloaded
        model.setRowCount(0);

        List<UserStoryModel> stories = UserStoryDataAccess.getUserStories();

        for (UserStoryModel story : stories) {

            String assigneeName = "";
            if (story.getAssigneeId() != null) {
                assigneeName = DBHelper.getUserNameById(story.getAssigneeId());
            }

            model.addRow(new Object[]{
                    story.getId(),
                    story.getTitle(),
                    story.getDescription(),
                    story.getUserAcceptanceTest(),
                    story.getPriority(),
                    story.getBusinessValue(),
                    story.getEffortLevel(),
                    story.getDependenciesTitle(),
                    story.getTags(),
                    story.getStatus(),
                    story.getLinkedSessionsTitle(),
                    assigneeName,
                    "Edit" // the value for the button column (not actually used)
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
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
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
    private static class EditButtonEditor extends AbstractCellEditor implements TableCellEditor, ActionListener {

        private final JButton button;
        private final JTable table;
        private final UserStoryListViewUI parent;
        private int currentRow = -1;

        public EditButtonEditor(JTable table, UserStoryListViewUI parent) {
            this.table = table;
            this.parent = parent;
            this.button = new JButton("Edit");
            button.setFocusPainted(false);
            button.addActionListener(this);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            currentRow = row;
            button.setText("Edit");
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return "Edit";
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (currentRow >= 0) {
                int modelRow = table.convertRowIndexToModel(currentRow);
                int storyId = (int) table.getModel().getValueAt(modelRow, 0); // hidden ID column

                // Open Edit screen
                new EditUserStoryUI(storyId, parent::refreshTable).setVisible(true);
            }
            fireEditingStopped();
        }
    }


    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("User Story Viewer");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            UserStoryListViewUI userStoryPanel = new UserStoryListViewUI();
            frame.getContentPane().add(userStoryPanel);

            frame.setSize(1200, 600);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}