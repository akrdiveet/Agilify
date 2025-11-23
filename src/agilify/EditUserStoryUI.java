package agilify;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


public class EditUserStoryUI extends JFrame {

    private final int storyId;

    private JTextField titleField;
    private JTextArea descriptionArea;
    private JTextArea uatArea;
    private JComboBox<String> priorityCombo;

    private JList<StoryListItem> dependenciesList;  // MULTI-SELECT
    private JList<StoryListItem> sessionList;        // MULTI-SELECT

    private JTextField tagsField;
    private JComboBox<Integer> effortLevelCombo;
    private JComboBox<Integer> businessValueCombo;
    private JComboBox<String> statusCombo;

    private JButton saveButton;
    private JButton cancelButton;
    private final Runnable onSaveCallback;


    public EditUserStoryUI(int storyId, Runnable onSaveCallback) {
        this.storyId = storyId;
        this.onSaveCallback = onSaveCallback;


        setTitle("Agilify - Edit User Story");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        root.setBackground(new Color(245, 245, 245));
        setContentPane(root);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 8, 12, 8));

        JLabel header = new JLabel("Edit User Story");
        header.setFont(new Font("SansSerif", Font.BOLD, 22));
        headerPanel.add(header, BorderLayout.WEST);

        root.add(headerPanel, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(220, 220, 220)),
                new EmptyBorder(20, 30, 20, 30)
        ));
        root.add(card, BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        titleField = new JTextField();

        descriptionArea = new JTextArea(6, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        uatArea = new JTextArea(6, 20);
        uatArea.setLineWrap(true);
        uatArea.setWrapStyleWord(true);

        priorityCombo = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        tagsField = new JTextField();

        effortLevelCombo = new JComboBox<>(new Integer[]{1, 2, 3, 5, 8, 13});
        businessValueCombo = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        statusCombo = new JComboBox<>(new String[]{"Draft", "Sprint Ready", "In Progress", "Done"});

        // MULTI-SELECT LISTS
        dependenciesList = new JList<>();
        dependenciesList.setVisibleRowCount(4);
        dependenciesList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        sessionList = new JList<>();
        sessionList.setVisibleRowCount(4);
        sessionList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        // Style components
        styleTextField(titleField);
        styleTextField(tagsField);
        styleCombo(priorityCombo);
        styleCombo(effortLevelCombo);
        styleCombo(businessValueCombo);
        styleCombo(statusCombo);

        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setBorder(createRoundedBorder());

        JScrollPane uatScroll = new JScrollPane(uatArea);
        uatScroll.setBorder(createRoundedBorder());

        JScrollPane depScroll = new JScrollPane(dependenciesList);
        depScroll.setBorder(createRoundedBorder());

        JScrollPane sessionScroll = new JScrollPane(sessionList);
        sessionScroll.setBorder(createRoundedBorder());

        int row = 0;
        addRow("Title *", titleField, formPanel, gbc, row++);

        gbc.weighty = 0.3;
        gbc.fill = GridBagConstraints.BOTH;
        addRow("Description *", descScroll, formPanel, gbc, row++);
        addRow("User Acceptance Test", uatScroll, formPanel, gbc, row++);

        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow("Priority", priorityCombo, formPanel, gbc, row++);

        // Dependencies
        addRow("Dependencies (User Stories)", depScroll, formPanel, gbc, row++);
        addHintRow(formPanel, gbc, row++, "Hold Ctrl (Windows) / ⌘ Command (Mac) to select multiple");

        addRow("Tags", tagsField, formPanel, gbc, row++);

        // Sessions
        addRow("Link to Session", sessionScroll, formPanel, gbc, row++);
        addHintRow(formPanel, gbc, row++, "Hold Ctrl (Windows) / ⌘ Command (Mac) to select multiple");

        addRow("Effort Level", effortLevelCombo, formPanel, gbc, row++);
        addRow("Business Value", businessValueCombo, formPanel, gbc, row++);
        addRow("Status", statusCombo, formPanel, gbc, row++);

        JScrollPane formScroll = new JScrollPane(formPanel);
        formScroll.setBorder(null);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);

        card.add(formScroll, BorderLayout.CENTER);

        // BUTTONS
        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");

        stylePrimaryButton(saveButton);
        styleSecondaryButton(cancelButton);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(12, 0, 0, 0));
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        card.add(buttonPanel, BorderLayout.SOUTH);

        // Load lists + story
        loadDependenciesFromExistingStories();
        loadSessions();
        loadStory();

        saveButton.addActionListener(e -> saveStory());
        cancelButton.addActionListener(e -> dispose());
    }

    // LOAD LIST DATA

    private void loadDependenciesFromExistingStories() {
        DefaultListModel<StoryListItem> model = new DefaultListModel<>();
        for (UserStoryModel s : UserStoryDataAccess.listAll()) {
            model.addElement(new StoryListItem(s.getId(), s.getTitle()));
        }
        dependenciesList.setModel(model);
    }

    private void loadSessions() {
        DefaultListModel<StoryListItem> model = new DefaultListModel<>();
        for (StormingSessionModel s : DBHelper.getStormingSessions()) {
            model.addElement(new StoryListItem(s.getId(), s.getTitle()));
        }
        sessionList.setModel(model);
    }

    //LOAD STORY

    private void loadStory() {
        UserStoryModel s = UserStoryDataAccess.findById(storyId);

        titleField.setText(s.getTitle());
        descriptionArea.setText(s.getDescription());
        uatArea.setText(s.getUserAcceptanceTest());
        priorityCombo.setSelectedItem(s.getPriority());
        tagsField.setText(s.getTags());
        effortLevelCombo.setSelectedItem(s.getEffortLevel());
        businessValueCombo.setSelectedItem(s.getBusinessValue());
        statusCombo.setSelectedItem(s.getStatus());

        preselectList(dependenciesList, s.getDependencies());
        preselectList(sessionList, "");  // sessions not saved yet
    }

    private void preselectList(JList<StoryListItem> list, String csv) {
        if (csv == null || csv.isBlank()) return;

        String[] tokens = csv.split(",");
        ListModel<StoryListItem> model = list.getModel();

        List<Integer> ids = new ArrayList<>();
        for (String t : tokens) {
            try {
                ids.add(Integer.parseInt(t.trim()));
            } catch (Exception ignored) {}
        }

        List<Integer> indices = new ArrayList<>();

        for (int i = 0; i < model.getSize(); i++) {
            StoryListItem item = model.getElementAt(i);
            if (ids.contains(item.id)) {
                indices.add(i);
            }
        }

        list.setSelectedIndices(indices.stream().mapToInt(i -> i).toArray());
    }

    // SAVE STORY

    private void saveStory() {
        String title = titleField.getText().trim();
        String desc = descriptionArea.getText().trim();

        if (title.isEmpty() || desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title and Description required.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<Integer> depIds = dependenciesList.getSelectedValuesList()
                .stream().map(item -> item.id).toList();
        String dependencies = depIds.stream().map(String::valueOf)
                .collect(Collectors.joining(","));


        List<Integer> sessionIds = sessionList.getSelectedValuesList()
                .stream().map(item -> item.id).toList();
        String linkedSessions = sessionIds.stream().map(String::valueOf)
                .collect(Collectors.joining(","));


        // sessions NOT saved yet
        String tags = tagsField.getText();
        String uat = uatArea.getText();
        String priority = (String) priorityCombo.getSelectedItem();
        int effort = (int) effortLevelCombo.getSelectedItem();
        int bv = (int) businessValueCombo.getSelectedItem();
        String status = (String) statusCombo.getSelectedItem();

        UserStoryModel updated = new UserStoryModel(
                storyId,
                title,
                desc,
                uat,
                priority,
                bv,
                effort,
                dependencies,
                tags,
                status,
                linkedSessions
        );

        boolean ok = UserStoryDataAccess.update(updated);
        if (ok) {
            JOptionPane.showMessageDialog(this, "User story updated successfully.");
            if (onSaveCallback != null) {
                onSaveCallback.run();
            }
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to update user story.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Border createRoundedBorder() {
        return new CompoundBorder(new LineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(4, 8, 4, 8));
    }

    private void styleTextField(JTextField tf) {
        tf.setBackground(Color.WHITE);
        tf.setBorder(createRoundedBorder());
    }

    private void styleCombo(JComboBox<?> combo) {
        combo.setBackground(Color.WHITE);
        combo.setBorder(createRoundedBorder());
    }

    private void stylePrimaryButton(JButton btn) {
        btn.setBackground(Color.WHITE);
        btn.setBorder(createRoundedBorder());
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void styleSecondaryButton(JButton btn) {
        btn.setBackground(Color.WHITE);
        btn.setBorder(createRoundedBorder());
        btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void addRow(String labelText, JComponent field,
                        JPanel panel, GridBagConstraints gbc, int row) {
        gbc.gridy = row;

        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel label = new JLabel(labelText);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void addHintRow(JPanel panel, GridBagConstraints gbc, int row, String text) {
        gbc.gridy = row;
        gbc.gridx = 1;
        gbc.weightx = 1;

        JLabel hint = new JLabel(text);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(new Color(120, 120, 120));

        panel.add(hint, gbc);
    }
}