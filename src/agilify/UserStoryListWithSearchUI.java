package agilify;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class UserStoryListWithSearchUI extends JPanel {

    // Search fields
    private JTextField titleFilter;
    private JTextField descFilter;
    private JTextField tagsFilter;
    private JTextField sessionFilter;

    private JComboBox<String> priorityFilter;
    private JComboBox<String> statusFilter;
    private JComboBox<String> bvFilter;
    private JComboBox<String> effortFilter;

    // Table panel
    private UserStoryListViewUI tablePanel;

    public UserStoryListWithSearchUI() {

        setLayout(new BorderLayout());
        setBackground(Color.decode("#F5F5F5"));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        JLabel heading = new JLabel("User Stories");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        header.add(heading, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // SEARCH PANEL
        JPanel search = new JPanel(new GridBagLayout());
        search.setBackground(Color.WHITE);
        search.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 8, 20),
                BorderFactory.createTitledBorder("Search")
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;

        titleFilter   = new JTextField(); hint(titleFilter, "Title...");
        descFilter    = new JTextField(); hint(descFilter , "Description...");
        tagsFilter    = new JTextField(); hint(tagsFilter , "Tags...");
        sessionFilter = new JTextField(); hint(sessionFilter, "Linked Sessions...");

        priorityFilter = new JComboBox<>(new String[]{"All", "High", "Medium", "Low"});
        statusFilter   = new JComboBox<>(new String[]{"All", "Draft", "Sprint Ready", "In Progress", "Cancelled"});
        bvFilter       = new JComboBox<>(new String[]{"All", "1", "2", "3", "4", "5"});
        effortFilter   = new JComboBox<>(new String[]{"All", "1", "2", "3", "5", "8", "13"});

        gc.gridx = 0; gc.gridy = 0; search.add(new JLabel("Search by Title"), gc);
        gc.gridx = 1; gc.weightx = 1; search.add(titleFilter, gc);
        gc.gridx = 2; gc.weightx = 0; search.add(new JLabel("Search by Description"), gc);
        gc.gridx = 3; gc.weightx = 1; search.add(descFilter, gc);

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0; search.add(new JLabel("Priority"), gc);
        gc.gridx = 1; gc.weightx = 1; search.add(priorityFilter, gc);
        gc.gridx = 2; gc.weightx = 0; search.add(new JLabel("Status"), gc);
        gc.gridx = 3; gc.weightx = 1; search.add(statusFilter, gc);

        gc.gridx = 0; gc.gridy = 2; gc.weightx = 0; search.add(new JLabel("Business Value"), gc);
        gc.gridx = 1; gc.weightx = 1; search.add(bvFilter, gc);
        gc.gridx = 2; gc.weightx = 0; search.add(new JLabel("Effort Level"), gc);
        gc.gridx = 3; gc.weightx = 1; search.add(effortFilter, gc);

        gc.gridx = 0; gc.gridy = 3; gc.weightx = 0; search.add(new JLabel("Linked Sessions"), gc);
        gc.gridx = 1; gc.weightx = 1; search.add(sessionFilter, gc);
        gc.gridx = 2; gc.weightx = 0; search.add(new JLabel("Search by Tags"), gc);
        gc.gridx = 3; gc.weightx = 1; search.add(tagsFilter, gc);

        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 4; gc.weightx = 0;
        JButton clearBtn = new JButton("Clear Filters");
        search.add(clearBtn, gc);

        add(search, BorderLayout.BEFORE_FIRST_LINE);

        // TABLE
        tablePanel = new UserStoryListViewUI();

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 20, 20),
                BorderFactory.createTitledBorder("")
        ));

        tableCard.add(tablePanel, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        // LISTENERS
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

        // initial load
        SwingUtilities.invokeLater(this::filterTable);
    }

    private void filterTable() {
        List<UserStoryModel> stories = UserStoryDataAccess.getUserStories();

        String title   = isRealText(titleFilter)   ? titleFilter.getText().trim().toLowerCase() : "";
        String desc    = isRealText(descFilter)    ? descFilter.getText().trim().toLowerCase() : "";
        String tags    = isRealText(tagsFilter)    ? tagsFilter.getText().trim().toLowerCase() : "";
        String session = isRealText(sessionFilter) ? sessionFilter.getText().trim().toLowerCase() : "";

        String priority = priorityFilter.getSelectedItem().toString();
        String status   = statusFilter.getSelectedItem().toString();
        String bv       = bvFilter.getSelectedItem().toString();
        String eff      = effortFilter.getSelectedItem().toString();

        List<UserStoryModel> filtered = stories.stream().filter(s -> {
            if (!title.isEmpty() && !s.getTitle().toLowerCase().contains(title)) return false;
            if (!desc.isEmpty() && !s.getDescription().toLowerCase().contains(desc)) return false;
            if (!tags.isEmpty() && (s.getTags() == null || !s.getTags().toLowerCase().contains(tags))) return false;
            if (!session.isEmpty()) {
                String titles = s.getLinkedSessionsTitle() == null ? "" : s.getLinkedSessionsTitle().toLowerCase();
                String ids = s.getLinkedSessions() == null ? "" : s.getLinkedSessions().toLowerCase();
                if (!titles.contains(session) && !ids.contains(session)) return false;
            }
            if (!priority.equals("All") && !s.getPriority().equalsIgnoreCase(priority)) return false;
            if (!status.equals("All") && !s.getStatus().equalsIgnoreCase(status)) return false;
            if (!bv.equals("All") && s.getBusinessValue() != Integer.parseInt(bv)) return false;
            if (!eff.equals("All") && s.getEffortLevel() != Integer.parseInt(eff)) return false;

            return true;
        }).collect(Collectors.toList());

        tablePanel.clearTable();
        for (UserStoryModel story : filtered) {
            String assignee = story.getAssigneeId() == null ? "" : DBHelper.getUserNameById(story.getAssigneeId());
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

    private static boolean isRealText(JTextField f) {
        String placeholder = f.getName();
        String txt = f.getText();
        return txt != null && !txt.isBlank() && (placeholder == null || !txt.equals(placeholder));
    }
}