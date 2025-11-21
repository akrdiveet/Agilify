package agilify;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class EditUserStoryUI extends JFrame {

    private final int storyId;

    private JTextField titleField;
    private JTextArea descriptionArea;
    private JTextArea uatArea;
    private JComboBox<String> priorityCombo;
    private JTextField dependenciesField;
    private JTextField tagsField;
    private JComboBox<Integer> effortLevelCombo;
    private JComboBox<Integer> businessValueCombo;
    private JComboBox<String> statusCombo;

    private JButton saveButton;
    private JButton cancelButton;

    public EditUserStoryUI(int storyId) {
        this.storyId = storyId;

        setTitle("Edit User Story");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 550);
        setMinimumSize(new Dimension(820, 500));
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
        gbc.insets = new Insets(6, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        titleField = new JTextField();
        descriptionArea = new JTextArea(5, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        uatArea = new JTextArea(5, 20);
        uatArea.setLineWrap(true);
        uatArea.setWrapStyleWord(true);

        priorityCombo = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        dependenciesField = new JTextField();
        tagsField = new JTextField();
        effortLevelCombo = new JComboBox<>(new Integer[]{1, 2, 3, 5, 8, 13});
        businessValueCombo = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        statusCombo = new JComboBox<>(new String[]{"Draft", "In Progress", "Sprint Ready", "Done"});

        // style fields
        styleTextField(titleField);
        styleTextField(dependenciesField);
        styleTextField(tagsField);
        styleCombo(priorityCombo);
        styleCombo(effortLevelCombo);
        styleCombo(businessValueCombo);
        styleCombo(statusCombo);

        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setBorder(createRoundedBorder());
        descScroll.getViewport().setBackground(Color.WHITE);

        JScrollPane uatScroll = new JScrollPane(uatArea);
        uatScroll.setBorder(createRoundedBorder());
        uatScroll.getViewport().setBackground(Color.WHITE);

        int row = 0;
        addRow("Title *", titleField, formPanel, gbc, row++);

        gbc.weighty = 0.2;
        gbc.fill = GridBagConstraints.BOTH;
        addRow("Description *", descScroll, formPanel, gbc, row++);
        addRow("User Acceptance Test", uatScroll, formPanel, gbc, row++);

        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        addRow("Priority", priorityCombo, formPanel, gbc, row++);
        addRow("Dependencies", dependenciesField, formPanel, gbc, row++);
        addRow("Tags", tagsField, formPanel, gbc, row++);
        addRow("Effort Level", effortLevelCombo, formPanel, gbc, row++);
        addRow("Business Value", businessValueCombo, formPanel, gbc, row++);
        addRow("Status", statusCombo, formPanel, gbc, row++);

        JScrollPane formScroll = new JScrollPane(formPanel);
        formScroll.setBorder(null);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);
        card.add(formScroll, BorderLayout.CENTER);

        //  BUTTONS 
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new EmptyBorder(12, 0, 0, 0));

        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");

        stylePrimaryButton(saveButton);
        styleSecondaryButton(cancelButton);

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        card.add(buttonPanel, BorderLayout.SOUTH);

        // Load existing data
        loadStory();

        // Actions
        cancelButton.addActionListener(e -> dispose());
        saveButton.addActionListener(e -> saveStory());
    }

    // STYLING HELPERS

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

    private void styleCombo(JComboBox<?> combo) {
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

    private void addRow(String labelText, JComponent field,
                        JPanel panel, GridBagConstraints gbc, int row) {
        gbc.gridy = row;

        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    // LOAD & SAVE 

    private void loadStory() {
        UserStoryModel story = UserStoryDataAccess.findById(storyId);
        if (story == null) {
            JOptionPane.showMessageDialog(this, "User story not found.", "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        titleField.setText(story.getTitle());
        descriptionArea.setText(story.getDescription());
        uatArea.setText(story.getUserAcceptanceTest());
        priorityCombo.setSelectedItem(story.getPriority());
        dependenciesField.setText(story.getDependencies());
        tagsField.setText(story.getTags());
        effortLevelCombo.setSelectedItem(story.getEffortLevel());
        businessValueCombo.setSelectedItem(story.getBusinessValue());
        statusCombo.setSelectedItem(story.getStatus());
    }

    private void saveStory() {
        String title = titleField.getText().trim();
        String desc = descriptionArea.getText().trim();

        if (title.isEmpty() || desc.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Title and Description are required.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String uat = uatArea.getText().trim();
        String priority = (String) priorityCombo.getSelectedItem();
        String dependencies = dependenciesField.getText().trim();
        String tags = tagsField.getText().trim();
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
                status
        );

        boolean ok = UserStoryDataAccess.update(updated);
        if (ok) {
            JOptionPane.showMessageDialog(this, "User story updated successfully.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to update user story.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EditUserStoryUI(1).setVisible(true));
    }
}
