package agilify;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class CreateUserStoryUI extends JFrame {

    private JTextField titleField;
    private JTextArea descriptionArea;
    private JTextArea uatArea;              // NEW: UAT field
    private JComboBox<String> priorityCombo;
    private JTextField dependenciesField;
    private JTextField tagsField;
    private JComboBox<String> sessionCombo;
    private JComboBox<Integer> storyPointsCombo;
    private JComboBox<Integer> businessValueCombo;

    private JButton createButton;
    private JButton cancelButton;

    public CreateUserStoryUI() {
        setTitle("Agilify - Create User Story");
        setSize(800, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Layout + base background
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // ---------- HEADER (TITLE BAR) ----------
        JLabel headerLabel = new JLabel("Create User Story");
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        headerLabel.setHorizontalAlignment(SwingConstants.LEFT);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(new EmptyBorder(20, 30, 10, 30));
        headerPanel.add(headerLabel, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);

        // ---------- MAIN FORM PANEL ----------
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(10, 40, 10, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Inputs
        titleField = new JTextField();

        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        // NEW: UAT text area
        uatArea = new JTextArea(3, 20);
        uatArea.setLineWrap(true);
        uatArea.setWrapStyleWord(true);

        priorityCombo = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        dependenciesField = new JTextField();
        tagsField = new JTextField();

        sessionCombo = new JComboBox<>();
        loadStormingSessions();   // from DB

        storyPointsCombo = new JComboBox<>(new Integer[]{1, 2, 3, 5, 8, 13});
        businessValueCombo = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});

        // Apply modern-ish rounded borders
        styleTextComponent(titleField);
        styleTextComponent(dependenciesField);
        styleTextComponent(tagsField);
        styleComboBox(priorityCombo);
        styleComboBox(sessionCombo);
        styleComboBox(storyPointsCombo);
        styleComboBox(businessValueCombo);

        JScrollPane descScroll = new JScrollPane(descriptionArea);
        descScroll.setBorder(createRoundedBorder());
        descScroll.getViewport().setBackground(Color.WHITE);

        // NEW: UAT scrollpane styled the same
        JScrollPane uatScroll = new JScrollPane(uatArea);
        uatScroll.setBorder(createRoundedBorder());
        uatScroll.getViewport().setBackground(Color.WHITE);

        int row = 0;

        addFormRow("Title *", titleField, formPanel, gbc, row++);
        addFormRow("Description *", descScroll, formPanel, gbc, row++);
        addFormRow("User Acceptance Test", uatScroll, formPanel, gbc, row++);  // NEW ROW
        addFormRow("Priority", priorityCombo, formPanel, gbc, row++);
        addFormRow("Dependencies", dependenciesField, formPanel, gbc, row++);
        addFormRow("Tags", tagsField, formPanel, gbc, row++);
        addFormRow("Link to Session", sessionCombo, formPanel, gbc, row++);
        addFormRow("Story Points", storyPointsCombo, formPanel, gbc, row++);
        addFormRow("Business Value", businessValueCombo, formPanel, gbc, row++);

        add(formPanel, BorderLayout.CENTER);

        // ---------- BUTTON BAR ----------
        createButton = new JButton("Create");
        cancelButton = new JButton("Cancel");

        stylePrimaryButton(createButton);
        styleSecondaryButton(cancelButton);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new EmptyBorder(10, 40, 20, 40));
        buttonPanel.add(cancelButton);
        buttonPanel.add(createButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Actions
        createButton.addActionListener(e -> saveUserStory());
        cancelButton.addActionListener(e -> dispose());
    }

    // ---------- STYLING HELPERS ----------

    private Border createRoundedBorder() {
        return new CompoundBorder(
                new LineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(4, 8, 4, 8)
        );
    }

    private void styleTextComponent(JTextField field) {
        field.setBackground(Color.WHITE);
        field.setBorder(createRoundedBorder());
    }

    private void styleComboBox(JComboBox<?> combo) {
        combo.setBackground(Color.WHITE);
        combo.setBorder(createRoundedBorder());
    }

    private void stylePrimaryButton(JButton button) {
        button.setBackground(new Color(33, 150, 243)); // blue
        button.setForeground(Color.WHITE);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 18, 8, 18));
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

    // ---------- DATA HELPERS ----------

    private void loadStormingSessions() {
        sessionCombo.addItem("<None>");
        for (String title : DBHelper.getStormingSessionTitles()) {
            sessionCombo.addItem(title);
        }
    }

    // ---------- SAVE LOGIC ----------

    private void saveUserStory() {
        String title = titleField.getText().trim();
        String desc = descriptionArea.getText().trim();
        String uat = uatArea.getText().trim();  // NEW: read UAT (currently just for UI)

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title is required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (desc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Description is required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String priority = (String) priorityCombo.getSelectedItem();
        String dependencies = dependenciesField.getText().trim();
        String tags = tagsField.getText().trim();
        String session = (String) sessionCombo.getSelectedItem();
        int sp = (int) storyPointsCombo.getSelectedItem();
        int bv = (int) businessValueCombo.getSelectedItem();

        String status = "Draft";  // default

        // TODO (future story): pass UAT to DB layer once schema / DBHelper supports it.

        boolean success = DBHelper.createUserStory(
                title, desc, priority, dependencies,
                tags, session, sp, bv, status
        );

        if (success) {
            JOptionPane.showMessageDialog(this, "User Story created successfully!");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Error creating user story.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CreateUserStoryUI().setVisible(true));
    }
}
