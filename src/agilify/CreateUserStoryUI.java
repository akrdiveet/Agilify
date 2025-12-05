package agilify;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CreateUserStoryUI extends JFrame {

    private JTextField titleField;
    private JTextArea descriptionArea;
    private JTextArea uatArea;
    private final Runnable onCreateCallback;

    private JComboBox<String> priorityCombo;

    // Multi-select lists
    private JList<StoryListItem> dependenciesList;
    private JList<StoryListItem> sessionList;

    private JTextField tagsField;
    private JComboBox<Integer> effortLevelCombo;
    private JComboBox<Integer> businessValueCombo;

    private JButton createButton;
    private JButton cancelButton;
    private JComboBox<User> assigneeCombo;
    

    public CreateUserStoryUI(Runnable onCreateCallback) {
    	this.onCreateCallback = onCreateCallback;
    	
        setTitle("Agilify - Create User Story");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        
        setSize(900, 600);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);

        
        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        root.setBackground(new Color(245, 245, 245));
        setContentPane(root);

        //  HEADER 
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(new EmptyBorder(0, 8, 12, 8));

        JLabel headerLabel = new JLabel("Create User Story");
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        headerPanel.add(headerLabel, BorderLayout.WEST);

        root.add(headerPanel, BorderLayout.NORTH);

        // MAIN CARD PANEL (white)
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(220, 220, 220)),
                new EmptyBorder(20, 30, 20, 30)
        ));

        root.add(card, BorderLayout.CENTER);

        // FORM PANEL (scrollable)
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

        // Multi-select dependencies (existing user stories)
        dependenciesList = new JList<>();
        dependenciesList.setVisibleRowCount(4);
        dependenciesList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        // Multi-select sessions
        sessionList = new JList<>();
        sessionList.setVisibleRowCount(4);
        sessionList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        tagsField = new JTextField();

        effortLevelCombo = new JComboBox<>(new Integer[]{1, 2, 3, 5, 8, 13});
        businessValueCombo = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        
        assigneeCombo = new JComboBox<>();
        assigneeCombo.addItem(null);
        

        for (User u : loadAssignableUsers()) {
            assigneeCombo.addItem(u);
        }

        assigneeCombo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel();
            label.setOpaque(true);

            if (value == null) {
                label.setText("<Unassigned>");
            } else {
                label.setText(value.getUserName());
            }

            return label;
        });

        // Style inputs
        styleTextField(titleField);
        styleTextField(tagsField);
        styleComboBox(priorityCombo);
        styleComboBox(effortLevelCombo);
        styleComboBox(businessValueCombo);

        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setBorder(createRoundedBorder());
        descScroll.getViewport().setBackground(Color.WHITE);

        JScrollPane uatScroll = new JScrollPane(uatArea);
        uatScroll.setBorder(createRoundedBorder());
        uatScroll.getViewport().setBackground(Color.WHITE);

        JScrollPane depScroll = new JScrollPane(dependenciesList);
        depScroll.setBorder(createRoundedBorder());
        depScroll.getViewport().setBackground(Color.WHITE);

        JScrollPane sessionScroll = new JScrollPane(sessionList);
        sessionScroll.setBorder(createRoundedBorder());
        sessionScroll.getViewport().setBackground(Color.WHITE);

        int row = 0;

        addFormRow("Title *", titleField, formPanel, gbc, row++);

        // Give more vertical weight to big text areas
        gbc.weighty = 0.3;
        gbc.fill = GridBagConstraints.BOTH;
        addFormRow("Description *", descScroll, formPanel, gbc, row++);
        addFormRow("User Acceptance Test", uatScroll, formPanel, gbc, row++);

        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow("Priority", priorityCombo, formPanel, gbc, row++);

        // Dependencies list
        addFormRow("Dependencies (User Stories)", depScroll, formPanel, gbc, row++);

        // Hint under Dependencies
        gbc.gridy = row++;
        gbc.gridx = 1;
        gbc.weightx = 1;
        JLabel depHint = new JLabel("Hold Ctrl (Windows/Linux) or ⌘ Command (Mac) to select multiple");
        depHint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        depHint.setForeground(new Color(120, 120, 120));
        formPanel.add(depHint, gbc);

        addFormRow("Tags", tagsField, formPanel, gbc, row++);

        // Sessions list
        addFormRow("Link to Session", sessionScroll, formPanel, gbc, row++);

        // Hint under Sessions
        gbc.gridy = row++;
        gbc.gridx = 1;
        gbc.weightx = 1;
        JLabel sessHint = new JLabel("Hold Ctrl (Windows/Linux) or ⌘ Command (Mac) to select multiple");
        sessHint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sessHint.setForeground(new Color(120, 120, 120));
        formPanel.add(sessHint, gbc);

        addFormRow("Effort Level", effortLevelCombo, formPanel, gbc, row++);
        addFormRow("Business Value", businessValueCombo, formPanel, gbc, row++);
        
        addFormRow("Assignee", assigneeCombo, formPanel, gbc, row++);

        // Wrap form in scroll pane (important for smaller screens)
        JScrollPane formScroll = new JScrollPane(formPanel);
        formScroll.setBorder(null);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);
        card.add(formScroll, BorderLayout.CENTER);

        //  BUTTON BAR 
        createButton = new JButton("Create");
        cancelButton = new JButton("Cancel");

        stylePrimaryButton(createButton);    
        styleSecondaryButton(cancelButton);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(12, 0, 0, 0));
        buttonPanel.add(cancelButton);
        buttonPanel.add(createButton);

        card.add(buttonPanel, BorderLayout.SOUTH);

        
        loadDependenciesFromExistingStories();
        loadStormingSessions();

        //  ACTIONS 
        createButton.addActionListener(e -> saveUserStory());
        cancelButton.addActionListener(e -> dispose());
    }

    

    private Border createRoundedBorder() {
        return new CompoundBorder(
                new LineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(4, 8, 4, 8)
        );
    }

    private void styleTextField(JTextField field) {
        field.setBackground(Color.WHITE);
        field.setBorder(createRoundedBorder());
    }

    private void styleComboBox(JComboBox<?> combo) {
        combo.setBackground(Color.WHITE);
        combo.setBorder(createRoundedBorder());
    }

    
    private void stylePrimaryButton(JButton button) {
        button.setBackground(Color.WHITE);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(createRoundedBorder());
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
    }

    private void styleSecondaryButton(JButton button) {
        button.setBackground(Color.WHITE);
        button.setForeground(new Color(80, 80, 80));
        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setBorder(createRoundedBorder());
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
    }

    private void addFormRow(String labelText, JComponent field,
                            JPanel panel, GridBagConstraints gbc, int row) {

        gbc.gridy = row;

        // Label
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        panel.add(label, gbc);

        // Field
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    

    // Dependencies: existing user stories (multi-select)
    private void loadDependenciesFromExistingStories() {
        DefaultListModel<StoryListItem> model = new DefaultListModel<>();
        List<UserStoryModel> stories = UserStoryDataAccess.getUserStories();
        for (UserStoryModel s : stories) {
        	model.addElement(new StoryListItem(s.getId(), s.getTitle()));
        }
        dependenciesList.setModel(model);
    }

    // Link to Session: storming sessions (multi-select)
    private void loadStormingSessions() {
        DefaultListModel<StoryListItem> model = new DefaultListModel<>();
        List<StormingSessionModel> sessions = DBHelper.getStormingSessions();

        for (StormingSessionModel s : sessions) {
            model.addElement(new StoryListItem(s.getId(), s.getTitle()));
        }
        sessionList.setModel(model);
    }

    //  SAVE LOGIC 

    private void saveUserStory() {
        String title = titleField.getText().trim();
        String desc = descriptionArea.getText().trim();
        String uat = uatArea.getText().trim(); // currently not sent to DB (future story)

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title is required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Description is required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String priority = (String) priorityCombo.getSelectedItem();

        // Build dependencies string from selected values
        List<StoryListItem> selectedItems = dependenciesList.getSelectedValuesList();

        List<Integer> selectedIds = selectedItems.stream()
                .map(item -> item.id)
                .toList();

        String dependencies = selectedIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        String tags = tagsField.getText().trim();

        // Build session string from selected sessions (comma-separated)
        List<StoryListItem> selectedSessions = sessionList.getSelectedValuesList();
        selectedIds = selectedSessions.stream()
                .map(item -> item.id)
                .toList();

        String session = selectedIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        

        int effort = (int) effortLevelCombo.getSelectedItem();
        int bv = (int) businessValueCombo.getSelectedItem();
        User selected = (User) assigneeCombo.getSelectedItem();
        Integer assigneeId = (selected == null ? null : selected.getId());

        String status = "Draft";  // default status

        // TODO: pass UAT to DB when schema + DBHelper are updated to support it.

        boolean success = DBHelper.createUserStory(
                title,
                desc,
                uat,
                priority,
                dependencies,
                tags,
                session,
                effort,
                bv,
                status,
                assigneeId
        );

        if (success) {
            JOptionPane.showMessageDialog(this, "User Story created successfully!");
            if (onCreateCallback != null) {
            	onCreateCallback.run();
            	}
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Error creating user story.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private List<User> loadAssignableUsers() {
        List<User> users = new ArrayList<>();
        try (var conn = DBInitializer.connectToDb();
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery("SELECT ID, UserName, Role FROM Users WHERE Role != 'Stakeholder'")) {

            while (rs.next()) {
                users.add(new User(
                    rs.getInt("ID"),
                    rs.getString("UserName"),
                    rs.getString("Role")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return users;
    }
    
}
