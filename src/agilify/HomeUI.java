package agilify;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.CardLayout;

/**
 * Main application frame. Holds one toolbar and a CardLayout center area for pages.
 */
public class HomeUI extends JFrame implements MainToolbar.ToolbarListener {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    private JPanel contentArea;

    public HomeUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        contentPane = new JPanel(new BorderLayout(0,0));
        contentPane.setBorder(new EmptyBorder(5,5,5,5));
        setContentPane(contentPane);

        // Create toolbar and pass this as listener
        MainToolbar toolbar = new MainToolbar(this);
        toolbar.setBackground(Color.WHITE);
        toolbar.setOpaque(true);
        
        User loggedUser = UserManager.getInstance().getLoggedUser();
        if (loggedUser!=null) {
        	String role = loggedUser.getRole();
        	switch (role.toLowerCase()) {
        		case "stakeholder":
        			toolbar.setUserStoriesVisible(false);
        			toolbar.setGroomingVisible(false);
        		default:
        			break;
        	}
        }

        JPanel toolbarWrapper = new JPanel(new BorderLayout());
        toolbarWrapper.setBorder(new EmptyBorder(10, 10, 10, 10));
        toolbarWrapper.add(toolbar, BorderLayout.CENTER);

        contentPane.add(toolbarWrapper, BorderLayout.NORTH);

        // Create CardLayout content area
        contentArea = new JPanel(new CardLayout());
        contentPane.add(contentArea, BorderLayout.CENTER);

        // Add pages (JPanel subclasses) to the content area
        contentArea.add(createHomePage(), "HOME");
        contentArea.add(new BrainStormingListUI(), "STORMING");

        // HN: TO DO later once the pages are implemented
        // contentArea.add(new StormingPage(), "STORMING");
        contentArea.add(new UserStoryListViewUI(), "USER_STORIES");
        // contentArea.add(new GroomingPage(), "GROOMING");

        // Optionally set button visibility based on role (example)
        // String role = ; // replace with real logic
        // if (!role.equals("dev")) {
        //	toolbar.setGroomingVisible(false); // hide Grooming Board for non-admins
        // }

        // show initial page
        showPage("HOME");

        pack();
        setVisible(true);
    }

    // Toolbar callback implementation
    @Override
    public void showPage(String key) {
        CardLayout cl = (CardLayout) contentArea.getLayout();
        cl.show(contentArea, key);
    }
    
    @Override
    public void onLogoutRequested() {
        UserManager.getInstance().logout();
        dispose();
        new LoginUI();
    }

    private JPanel createHomePage() {
        JPanel p = new JPanel(new BorderLayout());
        JLabel lbl = new JLabel("Welcome to Agilify!");
        lbl.setFont(new Font("Lucida Grande", Font.BOLD | Font.ITALIC, 22));
        lbl.setHorizontalAlignment(JLabel.CENTER);
        p.add(lbl, BorderLayout.CENTER);
        return p;
    }

    // main
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            new HomeUI();
        });
    }
}
