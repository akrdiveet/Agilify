package agilify;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

import agilify.integration.jira.ExportResult;
import agilify.integration.jira.JiraConfig;
import agilify.integration.jira.JiraCredentialsDialog;
import agilify.integration.jira.JiraExportService;
import agilify.integration.jira.JiraIssueMapper;

public class UserStoryListViewUI extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    // Filter bar fields
    private JTextField titleFilter;
    private JTextField descFilter;
    private JComboBox<String> priorityFilter;
    private JComboBox<String> statusFilter;
    private JComboBox<String> bvFilter;
    private JTextField tagsFilter;
    private JComboBox<String> sessionFilter;
    private JComboBox<String> effortFilter;

    public UserStoryListViewUI() {

        setLayout(new BorderLayout(0, 15));
        setBackground(Color.decode("#F5F5F5"));

        // HEADER SECTION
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

        JButton createBtn = new JButton("Create User Story");
        createBtn.setFont(heading.getFont().deriveFont(Font.PLAIN, 14f));
        createBtn.addActionListener(e -> {
            new CreateUserStoryUI(this::refreshTable).setVisible(true);
        });

        JButton exportBtn = new JButton("Export To Jira");
        exportBtn.setFont(heading.getFont().deriveFont(Font.PLAIN, 14f));
        exportBtn.addActionListener(e -> validateAndExport());

        JPanel functionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        functionButtons.setOpaque(false);
        functionButtons.add(createBtn);
        functionButtons.add(exportBtn);
        functionButtons.setVisible(isPO);

        header.add(functionButtons, BorderLayout.EAST);

        // ----------------------------
        // SEARCH BLOCK
        // ----------------------------
        JPanel searchBlock = new JPanel(new BorderLayout());
        searchBlock.setBackground(Color.WHITE);
        searchBlock.setBorder(BorderFactory.createEmptyBorder(5, 20, 0, 20));

        JLabel searchLabel = new JLabel("Search");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        searchLabel.setBorder(BorderFactory.createEmptyBorder(5, 2, 5, 2));
        searchBlock.add(searchLabel, BorderLayout.NORTH);

        JPanel separator = new JPanel();
        separator.setPreferredSize(new Dimension(1, 1));
        separator.setBackground(new Color(210, 210, 210));
        searchBlock.add(separator, BorderLayout.CENTER);

        JPanel filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        titleFilter = new JTextField();
        descFilter = new JTextField();
        tagsFilter = new JTextField();

        priorityFilter = new JComboBox<>(new String[]{"All", "High", "Medium", "Low"});
        statusFilter   = new JComboBox<>(new String[]{"All", "Draft", "Sprint Ready", "In Progress", "Cancelled"});
        bvFilter       = new JComboBox<>(new String[]{"All", "1", "2", "3", "4", "5"});
        effortFilter   = new JComboBox<>(new String[]{"All", "1", "2", "3", "5", "8", "13"});

        sessionFilter = new JComboBox<>();
        sessionFilter.addItem("All");
        for (StormingSessionModel s : DBHelper.getStormingSessions()) {
            sessionFilter.addItem(s.getTitle() + " (ID:" + s.getId() + ")");
        }

        titleFilter.putClientProperty("JTextField.placeholderText", "Title...");
        descFilter.putClientProperty("JTextField.placeholderText", "Description...");
        tagsFilter.putClientProperty("JTextField.placeholderText", "Tags...");

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row;
        filterPanel.add(new JLabel("Search by Title"), gbc);
        gbc.gridx = 1;
        filterPanel.add(titleFilter, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        filterPanel.add(new JLabel("Priority"), gbc);
        gbc.gridx = 1;
        filterPanel.add(priorityFilter, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        filterPanel.add(new JLabel("Business Value"), gbc);
        gbc.gridx = 1;
        filterPanel.add(bvFilter, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        filterPanel.add(new JLabel("Linked Sessions"), gbc);
        gbc.gridx = 1;
        filterPanel.add(sessionFilter, gbc);

        // RIGHT COLUMN
        row = 0;
        gbc.gridx = 2; gbc.gridy = row;
        filterPanel.add(new JLabel("Search by Description"), gbc);
        gbc.gridx = 3;
        filterPanel.add(descFilter, gbc);
        row++;

        gbc.gridx = 2; gbc.gridy = row;
        filterPanel.add(new JLabel("Status"), gbc);
        gbc.gridx = 3;
        filterPanel.add(statusFilter, gbc);
        row++;

        gbc.gridx = 2; gbc.gridy = row;
        filterPanel.add(new JLabel("Effort Level"), gbc);
        gbc.gridx = 3;
        filterPanel.add(effortFilter, gbc);
        row++;

        gbc.gridx = 2; gbc.gridy = row;
        filterPanel.add(new JLabel("Search by Tags"), gbc);
        gbc.gridx = 3;
        filterPanel.add(tagsFilter, gbc);

        // CLEAR BUTTON
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.CENTER;

        JButton clearBtn = new JButton("Clear");
        clearBtn.setPreferredSize(new Dimension(80, 28));
        clearBtn.setFocusPainted(false);
        clearBtn.setBackground(new Color(240, 240, 240));
        clearBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            BorderFactory.createEmptyBorder(4, 12, 4, 12)
        ));
        filterPanel.add(clearBtn, gbc);

        searchBlock.add(filterPanel, BorderLayout.SOUTH);
        add(searchBlock, BorderLayout.CENTER);

        clearBtn.addActionListener(e -> {
            titleFilter.setText("");
            descFilter.setText("");
            tagsFilter.setText("");
            priorityFilter.setSelectedIndex(0);
            statusFilter.setSelectedIndex(0);
            bvFilter.setSelectedIndex(0);
            sessionFilter.setSelectedIndex(0);
            effortFilter.setSelectedIndex(0);
            load();
        });

        // Live update listeners
        DocumentListener live = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { load(); }
            public void removeUpdate(DocumentEvent e) { load(); }
            public void changedUpdate(DocumentEvent e) { load(); }
        };
        titleFilter.getDocument().addDocumentListener(live);
        descFilter.getDocument().addDocumentListener(live);
        tagsFilter.getDocument().addDocumentListener(live);

        priorityFilter.addActionListener(e -> load());
        statusFilter.addActionListener(e -> load());
        bvFilter.addActionListener(e -> load());
        sessionFilter.addActionListener(e -> load());
        effortFilter.addActionListener(e -> load());

        // ----------------------------
        // TABLE
        // ----------------------------
        model = new DefaultTableModel(
                new Object[]{
                        "Select", "ID", "Title", "Description",
                        "UserAcceptanceTest", "Priority",
                        "BusinessValue", "EffortLevel", "Dependencies",
                        "Tags", "Status", "LinkedSessions",
                        "Assignee", "Edit"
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

        table = new JTable(model);
        table.setRowHeight(32);
        table.setGridColor(new Color(220, 220, 220));

        JTableHeader th = table.getTableHeader();
        th.setFont(th.getFont().deriveFont(Font.BOLD));
        th.setBackground(new Color(232, 232, 232));
        th.setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.SOUTH);

        load();
    }

    private void refreshTable() {
        load();
    }

    // ----------------------------
    // LOAD + FILTER
    // ----------------------------
    private void load() {

        model.setRowCount(0);

        List<UserStoryModel> stories = UserStoryDataAccess.getUserStories();

        String titleTxt = titleFilter.getText().trim().toLowerCase();
        String descTxt = descFilter.getText().trim().toLowerCase();
        String tagsTxt = tagsFilter.getText().trim().toLowerCase();

        String priorityTxt = priorityFilter.getSelectedItem().toString();
        String statusTxt = statusFilter.getSelectedItem().toString();
        String bvTxt = bvFilter.getSelectedItem().toString();
        String effTxt = effortFilter.getSelectedItem().toString();
        String sessionTxt = sessionFilter.getSelectedItem().toString();

        List<UserStoryModel> filtered = stories.stream().filter(us -> {

            if (!titleTxt.isEmpty()
                    && !us.getTitle().toLowerCase().contains(titleTxt)) return false;

            if (!descTxt.isEmpty()
                    && !us.getDescription().toLowerCase().contains(descTxt)) return false;

            if (!tagsTxt.isEmpty()) {
                String[] req = tagsTxt.split(",");
                for (String t : req) {
                    if (!us.getTags().toLowerCase().contains(t.trim()))
                        return false;
                }
            }

            if (!priorityTxt.equals("All")
                    && !us.getPriority().equalsIgnoreCase(priorityTxt)) return false;

            if (!statusTxt.equals("All")
                    && !us.getStatus().equalsIgnoreCase(statusTxt)) return false;

            if (!bvTxt.equals("All")
                    && us.getBusinessValue() != Integer.parseInt(bvTxt)) return false;

            if (!effTxt.equals("All")
                    && us.getEffortLevel() != Integer.parseInt(effTxt)) return false;

            if (!sessionTxt.equals("All")) {
                int sid = Integer.parseInt(
                        sessionTxt.substring(sessionTxt.indexOf("ID:") + 3, sessionTxt.indexOf(")"))
                );
                if (us.getLinkedSessions() == null ||
                        !us.getLinkedSessions().contains(String.valueOf(sid))) return false;
            }

            return true;

        }).toList();

        for (UserStoryModel story : filtered) {

            String assigneeName = "";
            if (story.getAssigneeId() != null) {
                assigneeName = DBHelper.getUserNameById(story.getAssigneeId());
            }

            model.addRow(new Object[]{
                    false,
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
                    "Edit"
            });
        }
    }

    // ----------------------------
    // VALIDATE EXPORT
    // ----------------------------
    private void validateAndExport() {
        List<UserStoryModel> selected = getSelectedStories();

        if (selected.isEmpty()) {
            JOptionPane.showMessageDialog(this, "At least one user story must be selected",
                    "No Selected Stories", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String errormsg = "";

        for (UserStoryModel story : selected) {
            if (!story.getStatus().equalsIgnoreCase("sprint ready")) {
                errormsg += "User Story " + story.getTitle() + " is not Sprint Ready\n";
            }
        }

        if (!errormsg.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "The User Stories below cannot be exported:\n" + errormsg,
                    "Export Validation Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        exportToJira(selected);
    }

    // ----------------------------
    // GET SELECTED ROWS
    // ----------------------------
    private List<UserStoryModel> getSelectedStories() {
        List<UserStoryModel> list = new ArrayList<>();

        for (int i = 0; i < model.getRowCount(); i++) {
            Boolean selected = (Boolean) model.getValueAt(i, 0);
            if (selected != null && selected) {
                int id = (Integer) model.getValueAt(i, 1);
                UserStoryModel us = DBHelper.getUserStoryById(id);
                if (us != null) list.add(us);
            }
        }

        return list;
    }

    // ----------------------------
    // EXPORT TO JIRA (YOUR VERSION)
    // ----------------------------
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
            JOptionPane.showMessageDialog(this, "Invalid Jira Config", "Error",
                    JOptionPane.ERROR_MESSAGE);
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

        // Show summary window
        JTextArea area = new JTextArea(summary.toString());
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Export Summary", JOptionPane.INFORMATION_MESSAGE);

        // FINAL STATUS POPUP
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
}