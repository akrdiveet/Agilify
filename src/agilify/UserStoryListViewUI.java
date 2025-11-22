package agilify;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

// User Story List View Java Class
public class UserStoryListViewUI extends JPanel {
    private JTable table;
    private DefaultTableModel model;

    public UserStoryListViewUI() {
        setLayout(new BorderLayout(0, 15));
        setBackground(Color.decode("#F5F5F5"));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        JLabel heading = new JLabel("User Stories");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        header.add(heading, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);
        JButton createBtn = new JButton("Create User Story");
        createBtn.setFont(heading.getFont().deriveFont(Font.PLAIN, 16f));
        createBtn.addActionListener(e -> {
        	// Open the create form
        	new CreateUserStoryUI().setVisible(true);
        });
        header.add(createBtn, BorderLayout.EAST);
        model = new DefaultTableModel(
                new Object[]{
                        "ID", "Title", "Description", "UserAcceptanceTest", "Priority",
                        "BusinessValue", "EffortLevel", "Dependencies", "Tags", "Status", "LinkedSessions"
                }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(32);
        table.setShowGrid(true);
        table.setGridColor(new Color(220, 220, 220));
        table.setFillsViewportHeight(true);

        JTableHeader th = table.getTableHeader();
        th.setFont(th.getFont().deriveFont(Font.BOLD));
        th.setBackground(new Color(232, 232, 232));
        th.setReorderingAllowed(false);

        TableColumnModel colModel = table.getColumnModel();

        TableColumn idCol = colModel.getColumn(0);
        idCol.setMinWidth(0);
        idCol.setMaxWidth(0);
        idCol.setPreferredWidth(0);

        colModel.getColumn(1).setPreferredWidth(200);
        colModel.getColumn(2).setPreferredWidth(250);
        colModel.getColumn(3).setPreferredWidth(250);
        colModel.getColumn(4).setPreferredWidth(80);
        colModel.getColumn(5).setPreferredWidth(100);
        colModel.getColumn(6).setPreferredWidth(80);
        colModel.getColumn(7).setPreferredWidth(120);
        colModel.getColumn(8).setPreferredWidth(120);
        colModel.getColumn(9).setPreferredWidth(100);
        colModel.getColumn(10).setPreferredWidth(120);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 20, 20, 20),
                BorderFactory.createTitledBorder("")));
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.add(tableCard, BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);

        load();
    }

    private void load() {

        List<UserStoryModel> stories = DBHelper.getUserStories();

        for (UserStoryModel story : stories) {
            model.addRow(new Object[]{
                    story.getId(),
                    story.getTitle(),
                    story.getDescription(),
                    story.getUserAcceptanceTest(),
                    story.getPriority(),
                    story.getBusinessValue(),
                    story.getEffortLevel(),
                    story.getDependencies(),
                    story.getTags(),
                    story.getStatus(),
                    story.getLinkedSessions()
            });
        }
    }


// Insert Test Data into table SQL
    private static void insertTestData() {
        String sql1 = "INSERT OR IGNORE INTO UserStories (Title, Description, UserAcceptanceTest, Priority, BusinessValue, EffortLevel, Dependencies, Tags, Status,LinkedSessions) VALUES " +
                 "('UC1', 'User Story 1', 'Testing User Story 1', 'High', 5, 5, 'None', 'user', 'Draft', 'Test')," +
                 "('UC2', 'User Story 2', 'Testing User Story 2', 'Low', 3, 5, 'None', 'user', 'In Progress', 'Test')";


        try (Connection conn = DBInitializer.connectToDb();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql1);
            System.out.println("Test user stories inserted");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        insertTestData();
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("User Story Viewer");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);


            UserStoryListViewUI userStoryPanel = new UserStoryListViewUI();

            frame.getContentPane().add(userStoryPanel);

            frame.setSize(1200, 600);
            frame.setLocationRelativeTo(null);

            frame.setVisible(true);
        });
    }
}