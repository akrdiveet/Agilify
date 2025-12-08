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
    private JTextField sessionFilter;

    private JComboBox<String> priorityFilter;
    private JComboBox<String> statusFilter;
    private JComboBox<String> bvFilter;
    private JComboBox<String> effortFilter;

    private UserStoryListViewUI tablePanel;

    public UserStoryListWithSearchUI() {

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // ---------------- HEADER ----------------
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        JLabel heading = new JLabel("User Stories");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        header.add(heading, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // ---------------- SEARCH PANEL ----------------
        JPanel searchWrapper = new JPanel();
        searchWrapper.setLayout(new BoxLayout(searchWrapper, BoxLayout.Y_AXIS));
        searchWrapper.setBackground(Color.WHITE);
        searchWrapper.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel searchTitle = new JLabel("Search");
        searchTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        searchWrapper.add(searchTitle);

        JPanel separator = new JPanel();
        separator.setBackground(new Color(210, 210, 210));
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        searchWrapper.add(separator);

        JPanel filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        titleFilter = new JTextField();
        descFilter = new JTextField();
        tagsFilter = new JTextField();
        sessionFilter = new JTextField();

        priorityFilter = new JComboBox<>(new String[]{"All", "High", "Medium", "Low"});
        statusFilter = new JComboBox<>(new String[]{"All", "Draft", "Sprint Ready", "In Progress", "Cancelled"});
        bvFilter = new JComboBox<>(new String[]{"All", "1", "2", "3", "4", "5"});
        effortFilter = new JComboBox<>(new String[]{"All", "1", "2", "3", "5", "8", "13"});

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row;
        filterPanel.add(new JLabel("Search by Title"), gbc);
        gbc.gridx = 1;
        filterPanel.add(titleFilter, gbc);

        gbc.gridx = 2;
        filterPanel.add(new JLabel("Search by Description"), gbc);
        gbc.gridx = 3;
        filterPanel.add(descFilter, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        filterPanel.add(new JLabel("Priority"), gbc);
        gbc.gridx = 1;
        filterPanel.add(priorityFilter, gbc);

        gbc.gridx = 2;
        filterPanel.add(new JLabel("Status"), gbc);
        gbc.gridx = 3;
        filterPanel.add(statusFilter, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        filterPanel.add(new JLabel("Business Value"), gbc);
        gbc.gridx = 1;
        filterPanel.add(bvFilter, gbc);

        gbc.gridx = 2;
        filterPanel.add(new JLabel("Effort Level"), gbc);
        gbc.gridx = 3;
        filterPanel.add(effortFilter, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        filterPanel.add(new JLabel("Linked Sessions"), gbc);
        gbc.gridx = 1;
        filterPanel.add(sessionFilter, gbc);

        gbc.gridx = 2;
        filterPanel.add(new JLabel("Search by Tags"), gbc);
        gbc.gridx = 3;
        filterPanel.add(tagsFilter, gbc);
        row++;

        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 4;
        JButton clearBtn = new JButton("Clear");
        filterPanel.add(clearBtn, gbc);

        searchWrapper.add(filterPanel);

        // ---------------- TABLE ----------------
        tablePanel = new UserStoryListViewUI();

        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(Color.WHITE);
        page.add(searchWrapper);
        page.add(Box.createVerticalStrut(10));
        page.add(tablePanel);

        JScrollPane scrollPane = new JScrollPane(page);
        add(scrollPane, BorderLayout.CENTER);

        // ---------------- LISTENERS ----------------
        DocumentListener live = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filterTable(); }
            @Override public void removeUpdate(DocumentEvent e) { filterTable(); }
            @Override public void changedUpdate(DocumentEvent e) { filterTable(); }
        };

        titleFilter.getDocument().addDocumentListener(live);
        descFilter.getDocument().addDocumentListener(live);
        tagsFilter.getDocument().addDocumentListener(live);
        sessionFilter.getDocument().addDocumentListener(live);

        priorityFilter.addActionListener(e -> filterTable());
        statusFilter.addActionListener(e -> filterTable());
        bvFilter.addActionListener(e -> filterTable());
        effortFilter.addActionListener(e -> filterTable());

        clearBtn.addActionListener(e -> {
            titleFilter.setText("");
            descFilter.setText("");
            tagsFilter.setText("");
            sessionFilter.setText("");
            priorityFilter.setSelectedIndex(0);
            statusFilter.setSelectedIndex(0);
            bvFilter.setSelectedIndex(0);
            effortFilter.setSelectedIndex(0);
            filterTable();
        });

        // ✅ FORCE FIRST LOAD
        SwingUtilities.invokeLater(this::filterTable);
    }

    // ---------------- FILTER LOGIC ----------------
    private void filterTable() {

        List<UserStoryModel> stories = UserStoryDataAccess.getUserStories();

        String title = titleFilter.getText().trim().toLowerCase();
        String desc = descFilter.getText().trim().toLowerCase();
        String tags = tagsFilter.getText().trim().toLowerCase();
        String session = sessionFilter.getText().trim().toLowerCase();

        String priority = priorityFilter.getSelectedItem().toString();
        String status = statusFilter.getSelectedItem().toString();
        String bv = bvFilter.getSelectedItem().toString();
        String eff = effortFilter.getSelectedItem().toString();

        List<UserStoryModel> filtered = stories.stream().filter(s -> {

            if (!title.isEmpty() && !s.getTitle().toLowerCase().contains(title)) return false;
            if (!desc.isEmpty() && !s.getDescription().toLowerCase().contains(desc)) return false;

            if (!tags.isEmpty()) {
                if (s.getTags() == null || !s.getTags().toLowerCase().contains(tags)) return false;
            }

            if (!priority.equals("All") && !s.getPriority().equalsIgnoreCase(priority)) return false;
            if (!status.equals("All") && !s.getStatus().equalsIgnoreCase(status)) return false;
            if (!bv.equals("All") && s.getBusinessValue() != Integer.parseInt(bv)) return false;
            if (!eff.equals("All") && s.getEffortLevel() != Integer.parseInt(eff)) return false;

            if (!session.isEmpty()) {
                String titles = s.getLinkedSessionsTitle() == null ? "" : s.getLinkedSessionsTitle().toLowerCase();
                String ids = s.getLinkedSessions() == null ? "" : s.getLinkedSessions().toLowerCase();

                if (!titles.contains(session) && !ids.contains(session)) return false;
            }

            return true;

        }).collect(Collectors.toList());

        tablePanel.clearTable();

        for (UserStoryModel story : filtered) {

            String assignee = "";
            if (story.getAssigneeId() != null) {
                assignee = DBHelper.getUserNameById(story.getAssigneeId());
            }

            tablePanel.addStoryRow(new Object[]{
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
