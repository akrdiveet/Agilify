package agilify;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JToolBar;
import javax.swing.JPanel;
import java.awt.Color;
import javax.swing.border.EmptyBorder;

/**
 * Reusable toolbar component. Calls ToolbarListener.showPage(key) when a button is clicked.
 */
public class MainToolbar extends JToolBar {

    private static final long serialVersionUID = 1L;

    // Buttons are fields so HomeUI can hide/show them if needed
    public final JButton btnStorming;
    public final JButton btnUserStories;
    public final JButton btnGrooming;
    public final JButton btnHome;


    public interface ToolbarListener {
        void showPage(String key);
        void onLogoutRequested();
    }

    public MainToolbar(ToolbarListener listener) {
        super();
        setFloatable(false);
        setBackground(Color.WHITE);
        setOpaque(true);

        // wrapper panel to add outer padding (keeps toolbar tidy)
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(new EmptyBorder(10, 10, 10, 10));
        wrapper.setOpaque(false);
        wrapper.add(this, BorderLayout.CENTER);

        // create buttons
        
        btnHome = new JButton("Home");
        btnHome.setFont(new Font("Lucida Grande", Font.PLAIN, 20));
        btnHome.addActionListener(e -> listener.showPage("HOME"));
        add(btnHome);

        addSeparator(new Dimension(20, 0));
        
        btnStorming = new JButton("Storming Sessions");
        btnStorming.setFont(new Font("Lucida Grande", Font.PLAIN, 20));
        btnStorming.addActionListener(e -> listener.showPage("STORMING"));
        add(btnStorming);

        addSeparator(new Dimension(20, 0));

        btnUserStories = new JButton("User Stories");
        btnUserStories.setFont(new Font("Lucida Grande", Font.PLAIN, 20));
        btnUserStories.addActionListener(e -> listener.showPage("USER_STORIES"));
        add(btnUserStories);

        addSeparator(new Dimension(20, 0));

        btnGrooming = new JButton("Grooming Board");
        btnGrooming.setFont(new Font("Lucida Grande", Font.PLAIN, 20));
        btnGrooming.addActionListener(e -> listener.showPage("GROOMING"));
        add(btnGrooming);
        
        addSeparator(new Dimension(20, 0));
        
        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Lucida Grande", Font.PLAIN, 20));
        btnLogout.addActionListener(e -> listener.onLogoutRequested());
        add(btnLogout);

    }

    //Methods for visibility based on roles
    public void setStormingVisible(boolean visible) {
        btnStorming.setVisible(visible);
    }

    public void setUserStoriesVisible(boolean visible) {
        btnUserStories.setVisible(visible);
    }

    public void setGroomingVisible(boolean visible) {
        btnGrooming.setVisible(visible);
    }
}
