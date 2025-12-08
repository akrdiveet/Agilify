package agilify;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class UserStoryListWithSearchUI extends JPanel {

    private JTextField titleFilter;
    private JTextField descFilter;
    private JTextField tagsFilter;
    private JComboBox<String> priorityFilter;
    private JComboBox<String> statusFilter;
    private JComboBox<String> bvFilter;
    private JComboBox<String> effortFilter;
    private JComboBox<String> sessionFilter;

    private UserStoryListViewUI tablePanel;

    public UserStoryListWithSearchUI() {

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // ----------------------------------
        // HEADER (copied from original file)
        // ----------------------------------
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        JLabel heading = new JLabel("User Stories");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        header.add(heading, BorderLayout.WEST);

        JButton createButton = new JButton("Create User Story");
        createButton.setFont(new Font("SansSerif", Font.PLAIN, 14));
        createButton.addActionListener(e ->
                new CreateUserStoryUI(() -> tablePanel.refreshTable()).setVisible(true)
        );

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setOpaque(false);
        rightPanel.add(createButton);

        header.add(rightPanel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        titleFilter = new JTextField();
        descFilter = new JTextField();
        tagsFilter = new JTextField();

        titleFilter.putClientProperty("JTextField.placeholderText", "Title...");
        descFilter.putClientProperty("JTextField.placeholderText", "Description...");
        tagsFilter.putClientProperty("JTextField.placeholderText", "Tags...");

        priorityFilter = new JComboBox<>(new String[]{"All", "High", "Medium", "Low"});
        statusFilter = new JComboBox<>(new String[]{"All", "Draft", "Sprint Ready", "In Progress", "Cancelled"});
        bvFilter = new JComboBox<>(new String[]{"All", "1", "2", "3", "4", "5"});
        effortFilter = new JComboBox<>(new String[]{"All", "1", "2", "3", "5", "8", "13"});

        sessionFilter = new JComboBox<>();
        sessionFilter.addItem("All");
        for (StormingSessionModel s : DBHelper.getStormingSessions()) {
            sessionFilter.addItem(s.getTitle() + " (ID:" + s.getId() + ")");
        }

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row; searchPanel.add(new JLabel("Search by Title"), gbc);
        gbc.gridx = 1; searchPanel.add(titleFilter, gbc);

        gbc.gridx = 2; gbc.gridy = row; searchPanel.add(new JLabel("Search by Description"), gbc);
        gbc.gridx = 3; searchPanel.add(descFilter, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; searchPanel.add(new JLabel("Priority"), gbc);
        gbc.gridx = 1; searchPanel.add(priorityFilter, gbc);

        gbc.gridx = 2; searchPanel.add(new JLabel("Status"), gbc);
        gbc.gridx = 3; searchPanel.add(statusFilter, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; searchPanel.add(new JLabel("Business Value"), gbc);
        gbc.gridx = 1; searchPanel.add(bvFilter, gbc);

        gbc.gridx = 2; searchPanel.add(new JLabel("Effort Level"), gbc);
        gbc.gridx = 3; searchPanel.add(effortFilter, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; searchPanel.add(new JLabel("Linked Sessions"), gbc);
        gbc.gridx = 1; searchPanel.add(sessionFilter, gbc);

        gbc.gridx = 2; searchPanel.add(new JLabel("Search by Tags"), gbc);
        gbc.gridx = 3; searchPanel.add(tagsFilter, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 4;
        JButton clearButton = new JButton("Clear");
        searchPanel.add(clearButton, gbc);

        add(searchPanel, BorderLayout.CENTER);

        tablePanel = new UserStoryListViewUI();
        add(tablePanel, BorderLayout.SOUTH);

        DocumentListener live = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTable(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTable(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTable(); }
        };

        titleFilter.getDocument().addDocumentListener(live);
        descFilter.getDocument().addDocumentListener(live);
        tagsFilter.getDocument().addDocumentListener(live);

        priorityFilter.addActionListener(e -> filterTable());
        statusFilter.addActionListener(e -> filterTable());
        bvFilter.addActionListener(e -> filterTable());
        effortFilter.addActionListener(e -> filterTable());
        sessionFilter.addActionListener(e -> filterTable());

        clearButton.addActionListener(e -> {
            titleFilter.setText("");
            descFilter.setText("");
            tagsFilter.setText("");
            priorityFilter.setSelectedIndex(0);
            statusFilter.setSelectedIndex(0);
            bvFilter.setSelectedIndex(0);
            effortFilter.setSelectedIndex(0);
            sessionFilter.setSelectedIndex(0);
            filterTable();
        });
    }

    private void filterTable() {

        List<UserStoryModel> stories = UserStoryDataAccess.getUserStories();

        String title = titleFilter.getText().trim().toLowerCase();
        String desc = descFilter.getText().trim().toLowerCase();
        String tags = tagsFilter.getText().trim().toLowerCase();

        String priority = priorityFilter.getSelectedItem().toString();
        String status = statusFilter.getSelectedItem().toString();
        String bv = bvFilter.getSelectedItem().toString();
        String eff = effortFilter.getSelectedItem().toString();
        String session = sessionFilter.getSelectedItem().toString();

        List<UserStoryModel> filtered = stories.stream().filter(s -> {

            if (!title.isEmpty() && !s.getTitle().toLowerCase().contains(title)) return false;
            if (!desc.isEmpty() && !s.getDescription().toLowerCase().contains(desc)) return false;

            if (!tags.isEmpty()) {
                for (String t : tags.split(",")) {
                    if (!s.getTags().toLowerCase().contains(t.trim())) return false;
                }
            }

            if (!priority.equals("All") && !s.getPriority().equalsIgnoreCase(priority)) return false;
            if (!status.equals("All") && !s.getStatus().equalsIgnoreCase(status)) return false;

            if (!bv.equals("All") && s.getBusinessValue() != Integer.parseInt(bv)) return false;
            if (!eff.equals("All") && s.getEffortLevel() != Integer.parseInt(eff)) return false;

            if (!session.equals("All")) {
                int sid = Integer.parseInt(session.substring(session.indexOf("ID:") + 3, session.indexOf(")")));
                if (s.getLinkedSessions() == null || !s.getLinkedSessions().contains("" + sid)) return false;
            }

            return true;

        }).collect(Collectors.toList());

        // Update the table
        tablePanel.model.setRowCount(0);

        for (UserStoryModel story : filtered) {
            String assignee = "";
            if (story.getAssigneeId() != null) {
                assignee = DBHelper.getUserNameById(story.getAssigneeId());
            }

            tablePanel.model.addRow(new Object[]{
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
                assignee,
                "Edit"
            });
        }
    }
}
