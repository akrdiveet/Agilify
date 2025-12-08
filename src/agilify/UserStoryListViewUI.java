package agilify;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import agilify.integration.jira.ExportResult;
import agilify.integration.jira.JiraConfig;
import agilify.integration.jira.JiraCredentialsDialog;
import agilify.integration.jira.JiraExportService;
import agilify.integration.jira.JiraIssueMapper;

// User Story List View 
public class UserStoryListViewUI extends JPanel {
    private JTable table;
    DefaultTableModel model;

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
        exportBtn.addActionListener(e -> validateAndExport());

        
        //add to UI and permission for PO only to view the create user story and export to jira options
        JPanel functionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10,0));
        functionButtons.setOpaque(false);
        functionButtons.add(createBtn);
        functionButtons.add(exportBtn);
        functionButtons.setVisible(isPO);
        
        header.add(functionButtons, BorderLayout.EAST);
        
        model = new DefaultTableModel(
                new Object[]{
                        "Select", "ID", "Title", "Description", "UserAcceptanceTest", "Priority",
                        "BusinessValue", "EffortLevel", "Dependencies", "Tags", "Status", "LinkedSessions","Assignee", "Edit"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                // Only checkbox and Edit column is editable 
            	return col == 0 || col == 13;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class; // Checkbox column
                return super.getColumnClass(columnIndex);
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

        
        TableColumn idCol = colModel.getColumn(1);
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
        TableColumn editCol = colModel.getColumn(13);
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
    
    private void validateAndExport() {
        List<UserStoryModel> selected = getSelectedStories();
        
        if(selected.isEmpty())
        {
        	JOptionPane.showMessageDialog(this, "At least one user story must be selected", "No Selected Stories", JOptionPane.WARNING_MESSAGE);
        	return;
        }
        
        String errormsg ="";
        
        for (UserStoryModel story: selected)
        {
        	if (!story.getStatus().equalsIgnoreCase("sprint ready")) {
        		errormsg += "User Story " + story.getTitle() + " is not Sprint Ready\n";
        	}
        }
        
        if (errormsg.length() > 0) {
            JOptionPane.showMessageDialog(this,
                    "The User Stories below cannot be exported:\n" + errormsg,
                    "Export Validation Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        exportToJira(selected);
    }
    
    private void exportToJira(List<UserStoryModel> stories) {
    	int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to export " + stories.size() + " User Story(ies) to Jira?",
                "Confirm Export",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
    	
    	if (confirmation != JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(
                    this,
                    "Export cancelled.",
                    "Cancelled",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
    	
    	JiraCredentialsDialog dlg = new JiraCredentialsDialog(null);
    	dlg.setVisible(true);

    	if (!dlg.isConfirmed()) return;

    	JiraConfig cfg = dlg.getConfig();

    	if (!cfg.isValid()) {
    	    JOptionPane.showMessageDialog(this, "Invalid Jira Config", "Error", JOptionPane.ERROR_MESSAGE);
    	    return;
    	}

    	JiraExportService service = new JiraExportService(cfg);
    	StringBuilder summary = new StringBuilder();

    	// Count successes and failures
    	int successCount = 0;
    	int failCount = 0;

    	for (UserStoryModel story : stories) {
    	    String json = JiraIssueMapper.toIssueJson(story, cfg);
    	    ExportResult result = service.exportSprintReadySingle(story, json);

    	    if (result.success) successCount++;
    	    else failCount++;

    	    summary.append("Story: ").append(story.getTitle())
    	            .append(" → ").append(result.success ? "SUCCESS" : "FAILED")
    	            .append(result.jiraKey != null ? " | Key: " + result.jiraKey : "")
    	            .append("\n");
    	}

    	// Show summary window (unchanged)
    	JTextArea area = new JTextArea(summary.toString());
    	area.setEditable(false);
    	JOptionPane.showMessageDialog(this, new JScrollPane(area),
    	        "Export Summary", JOptionPane.INFORMATION_MESSAGE);

    	// FINAL STATUS POPUP (new and correct)
    	if (failCount == 0) {
    	    JOptionPane.showMessageDialog(this,
    	            "All " + successCount + " User Stories exported successfully!",
    	            "Export Successful",
    	            JOptionPane.INFORMATION_MESSAGE);
    	}
    	else if (successCount == 0) {
    	    JOptionPane.showMessageDialog(this,
    	            "Export failed for ALL selected User Stories.",
    	            "Export Failed",
    	            JOptionPane.ERROR_MESSAGE);
    	}
    	else {
    	    JOptionPane.showMessageDialog(this,
    	            successCount + " succeeded, " + failCount + " failed.",
    	            "Partial Success",
    	            JOptionPane.WARNING_MESSAGE);
    	
    	}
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
            		false, //checkbox unchecked by default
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

    private List<UserStoryModel> getSelectedStories() {
        List<UserStoryModel> selected = new ArrayList<>();

        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean checked = (Boolean) model.getValueAt(i, 0);

            if (checked != null && checked) {
                int id = (int) model.getValueAt(i, 1);
                UserStoryModel story = UserStoryDataAccess.findById(id);
                selected.add(story);
            }
        }
        return selected;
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
                int storyId = (int) table.getModel().getValueAt(modelRow, 1); // hidden ID column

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

    public void clearTable() {
        model.setRowCount(0);
    }

    public void addStoryRow(Object[] rowData) {
        model.addRow(rowData);
    }
}
