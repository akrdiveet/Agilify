package agilify;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FilteredStoriesWindow extends JFrame {

    public FilteredStoriesWindow(String title, List<UserStoryModel> stories) {
        setTitle(title);
        setSize(900, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel heading = new JLabel(title, SwingConstants.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        heading.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(heading, BorderLayout.NORTH);

        // MATCHES your UserStoryListViewUI COLUMNS + Assignee added
        DefaultTableModel model = new DefaultTableModel(
            new Object[]{
                "ID",
                "Title",
                "Description",
                "UserAcceptanceTest",
                "Priority",
                "BusinessValue",
                "EffortLevel",
                "Dependencies",
                "Tags",
                "Status",
                "LinkedSessions",
                "Assignee"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false; // popup = read-only
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        for (UserStoryModel s : stories) {

            // Resolve Assignee
            String assignee = "Unassigned";
            if (s.getAssigneeId() != null) {
                String name = DBHelper.getUserNameById(s.getAssigneeId());
                if (name != null && !name.isBlank()) assignee = name;
            }

            model.addRow(new Object[]{
                s.getId(),
                s.getTitle(),
                s.getDescription(),
                s.getUserAcceptanceTest(),
                s.getPriority(),
                s.getBusinessValue(),
                s.getEffortLevel(),
                s.getDependenciesTitle(),
                s.getTags(),
                s.getStatus(),
                s.getLinkedSessionsTitle(),
                assignee
            });
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(scroll, BorderLayout.CENTER);

        setVisible(true);
    }
}
