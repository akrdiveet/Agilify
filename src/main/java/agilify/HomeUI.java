package agilify;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import javax.swing.JButton;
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
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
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
        			break;
        		default:
        			break;
        	}
        }

        JPanel toolbarWrapper = new JPanel(new BorderLayout());
        toolbarWrapper.setBorder(new EmptyBorder(10, 10, 10, 10));
        toolbarWrapper.add(toolbar, BorderLayout.CENTER);
        
        // Logout button
        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Lucida Grande", Font.PLAIN, 18));
        btnLogout.addActionListener(e -> onLogoutRequested());
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        headerPanel.add(toolbarWrapper, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);
        
        contentPane.add(headerPanel, BorderLayout.NORTH);
        
        // Create CardLayout content area
        contentArea = new JPanel(new CardLayout());
        contentPane.add(contentArea, BorderLayout.CENTER);

        // Add pages (JPanel subclasses) to the content area
        contentArea.add(createHomePage(), "HOME");
        contentArea.add(new BrainStormingListUI(), "STORMING");

        // HN: TO DO later once the pages are implemented
        // contentArea.add(new StormingPage(), "STORMING");
        contentArea.add(new UserStoryListViewUI(), "USER_STORIES");
        contentArea.add(new UserStoryListWithSearchUI(), "USER_STORIES");
        contentArea.add(new GroomingUI(), "GROOMING");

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
    
    public void onLogoutRequested() {
        UserManager.getInstance().logout();
        dispose();
        new LoginUI().setVisible(true);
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
    		new LoginUI().setVisible(true);
        });
    }
}
