package agilify;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
    private SprintReady sprintReady;
    private JComboBox<User> assigneeCombo;


    public EditUserStoryUI(int storyId, Runnable onSaveCallback) {
        this.storyId = storyId;
        this.onSaveCallback = onSaveCallback;
        

        setTitle("Agilify - Edit User Story");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(1000, 640));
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

        statusCombo = new JComboBox<>(new String[]{"Draft", "Sprint Ready", "In Progress", "Cancelled"});
              
        assigneeCombo = new JComboBox<>();
        styleCombo(assigneeCombo);

        assigneeCombo.addItem(null);

        for (User u : loadAssignableUsers()) {
            assigneeCombo.addItem(u);
        }

        assigneeCombo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            String text;
            if (value == null) text = "<Unassigned>";
            else text = value.getUserName();
            return new JLabel(text);
        });

        
        assigneeCombo = new JComboBox<>();
        styleCombo(assigneeCombo);

        assigneeCombo.addItem(null);

        for (User u : loadAssignableUsers()) {
            assigneeCombo.addItem(u);
        }

        assigneeCombo.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            String text;
            if (value == null) text = "<Unassigned>";
            else text = value.getUserName();
            return new JLabel(text);
        });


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
        addRow("Assignee", assigneeCombo, formPanel, gbc, row++);

        JScrollPane formScroll = new JScrollPane(formPanel);
        formScroll.setBorder(null);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);
        
        //Buttons
        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");
        stylePrimaryButton(saveButton);
        styleSecondaryButton(cancelButton);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(12, 0, 0, 0));
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(formScroll, BorderLayout.CENTER);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        //comment section
        JPanel commentsPanel = new JPanel(new BorderLayout());
        commentsPanel.setBorder(BorderFactory.createTitledBorder("Comments"));
        commentsPanel.setPreferredSize(new Dimension(400, 0));

        DefaultListModel<UserStoryCommentModel> commentListModel = new DefaultListModel<>();
        JList<UserStoryCommentModel> commentsList = new JList<>(commentListModel);
        commentsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        commentsList.setFixedCellHeight(-1); 
        commentsList.setCellRenderer(new ListCellRenderer<>() {
            private final JLabel lbl = new JLabel();

            @Override
            public Component getListCellRendererComponent(JList<? extends UserStoryCommentModel> list,
                                                          UserStoryCommentModel value,
                                                          int index,
                                                          boolean isSelected,
                                                          boolean cellHasFocus) {
            	String userName = EditUserStoryUI.safe(DBHelper.getUserNameById(value.getUserId()));
                String created = EditUserStoryUI.safe(value.getCreationDate());
                String comment = EditUserStoryUI.safe(value.getComment());
                
                String editedSuffix = "";
                try {
                    java.lang.reflect.Method m = value.getClass().getMethod("getLastUpdatedDate");
                    Object o = m.invoke(value);
                    if (o != null) {
                        String last = String.valueOf(o);
                        if (last != null && !last.isBlank() &&
                            (value.getCreationDate() == null || !last.equals(value.getCreationDate()))) {
                            editedSuffix = " <i>(edited " + EditUserStoryUI.safe(last) + ")</i>";
                        }
                    }
                } catch (Exception ignore) { /* model may not have lastUpdatedDate; that's fine */ }


                String html = "<html><b>" + userName + "</b> (" + created + ")" + editedSuffix // NEW
                        + "<br/>" + comment + "</html>";
                lbl.setText(html);
                lbl.setOpaque(true);
                if (isSelected) {
                    lbl.setBackground(list.getSelectionBackground());
                    lbl.setForeground(list.getSelectionForeground());
                } else {
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(Color.BLACK);
                }
                lbl.setBorder(new EmptyBorder(6, 8, 6, 8));
                return lbl;
            }
        });

        // Context menu
        JPopupMenu menu = new JPopupMenu();
        JMenuItem editItem = new JMenuItem("Edit");
        JMenuItem deleteItem = new JMenuItem("Delete");
        menu.add(editItem);
        menu.add(deleteItem);
        commentsList.setComponentPopupMenu(menu);

        // Also show popup on right-click 
        commentsList.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    int idx = commentsList.locationToIndex(e.getPoint());
                    if (idx >= 0) commentsList.setSelectedIndex(idx);
                }
                if (e.isPopupTrigger()) {
                    commentsList.requestFocusInWindow();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    commentsList.requestFocusInWindow();
                }
            }
        });

        Runnable reloadComments = () -> {
            commentListModel.clear();
            for (UserStoryCommentModel cm : UserStoryCommentDAO.listByStoryId(storyId)) {
                commentListModel.addElement(cm);
            }
            if (!commentListModel.isEmpty()) {
                commentsList.setSelectedIndex(0);
            }
        };
        reloadComments.run();

        // Delete comment
        deleteItem.addActionListener(e -> {
            int idx = commentsList.getSelectedIndex();
            if (idx < 0) return;
            UserStoryCommentModel cm = commentListModel.get(idx);

            User current = UserManager.getInstance().getLoggedUser();
            if (current == null) {
                JOptionPane.showMessageDialog(this, "You must be logged in to delete comments.");
                return;
            }
            if (current.getId() != cm.getUserId()) {
                JOptionPane.showMessageDialog(this, "You can delete only your own comments.");
                return;
            }
            if (JOptionPane.showConfirmDialog(this, "Delete this comment?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            	UserStoryCommentDAO.delete(cm.getId(), current.getId());
                reloadComments.run();
            }
        });

        // Edit comment
        editItem.addActionListener(e -> {
            int idx = commentsList.getSelectedIndex();
            if (idx < 0) return;
            UserStoryCommentModel cm = commentListModel.get(idx);

            User current = UserManager.getInstance().getLoggedUser();
            if (current == null) {
                JOptionPane.showMessageDialog(this, "You must be logged in to edit comments.");
                return;
            }
            if (current.getId() != cm.getUserId()) {
                JOptionPane.showMessageDialog(this, "You can edit only your own comments.");
                return;
            }
            String newText = JOptionPane.showInputDialog(this, "Edit Comment:", cm.getComment());
            if (newText == null) return; // cancelled
            newText = newText.trim();
            if (newText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Comment cannot be empty.");
                return;
            }
            if (newText.length() > 1000) {
                JOptionPane.showMessageDialog(this, "Comments are limited to 1,000 characters.");
                return;
            }

            UserStoryCommentDAO.update(cm.getId(), current.getId(), newText);
            reloadComments.run();
        });

        JScrollPane commentsScroll = new JScrollPane(commentsList);
        commentsPanel.add(commentsScroll, BorderLayout.CENTER);

        // Input field + add button
        JPanel addCommentPanel = new JPanel(new BorderLayout(8, 0));
        JTextField commentInputField = new JTextField();
        JButton addCommentButton = new JButton("Add Comment");

        addCommentButton.addActionListener(e -> {
            String text = commentInputField.getText();
            if (text != null) text = text.trim();
            if (text == null || text.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a comment.");
                return;
            }
            if (text.length() > 1000) {
                JOptionPane.showMessageDialog(this, "Comments are limited to 1,000 characters.");
                return;
            }

            User current = UserManager.getInstance().getLoggedUser();
            if (current == null) {
                JOptionPane.showMessageDialog(this, "You must be logged in to add comments.");
                return;
            }
            int userId = current.getId();

            UserStoryCommentDAO.insert(storyId, userId, text);
            commentInputField.setText("");
            reloadComments.run();
        });

        // Pressing Enter to add the comment
        commentInputField.addActionListener(e -> addCommentButton.doClick());

        addCommentPanel.add(commentInputField, BorderLayout.CENTER);
        addCommentPanel.add(addCommentButton, BorderLayout.EAST);

        commentsPanel.add(addCommentPanel, BorderLayout.SOUTH);

        card.add(leftPanel, BorderLayout.CENTER); 
        card.add(commentsPanel, BorderLayout.EAST);

        // Load lists + story
        loadDependenciesFromExistingStories();
        loadSessions();
        loadStory();
        
        sprintReady = new SprintReady(statusCombo, effortLevelCombo, uatArea, priorityCombo);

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
        preselectList(sessionList, s.getLinkedSessions());
        


        Integer assigneeId = s.getAssigneeId();

        if (assigneeId == null) {
            assigneeCombo.setSelectedIndex(0);
        } else {
            for (int i = 1; i < assigneeCombo.getItemCount(); i++) {
                User u = assigneeCombo.getItemAt(i);
                if (u != null && u.getId() == assigneeId) {
                    assigneeCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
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
        
        if (!sprintReady.enforceOnSave(this)) return;

        List<Integer> depIds = dependenciesList.getSelectedValuesList()
                .stream().map(item -> item.id).toList();
        String dependencies = depIds.stream().map(String::valueOf)
                .collect(Collectors.joining(","));

        List<Integer> sessionsIds = sessionList.getSelectedValuesList()
                .stream().map(item -> item.id).toList();
        String linkedSessions = sessionsIds.stream().map(String::valueOf)
                .collect(Collectors.joining(","));


        // sessions NOT saved yet
        String tags = tagsField.getText();
        String uat = uatArea.getText();
        String priority = (String) priorityCombo.getSelectedItem();
        int effort = (int) effortLevelCombo.getSelectedItem();
        int bv = (int) businessValueCombo.getSelectedItem();
        String status = (String) statusCombo.getSelectedItem();
        String linkedSessions = "";

        User selected = (User) assigneeCombo.getSelectedItem();
        Integer assigneeId = (selected == null ? null : selected.getId());


        UserStoryModel updated = new UserStoryModel(
                storyId,
                title,
                desc,
                uat,
                priority,
                bv,
                effort,
                linkedSessions, 
                dependencies,
                tags,
                status,
                null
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
    private static String safe(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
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
