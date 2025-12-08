package agilify;

import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.GroupLayout;
import javax.swing.GroupLayout.Alignment;

public class LoginUI extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    private JTextField username;
    private JPasswordField password;

    private Authenticator authenticator = new DbAuthenticator();
	/**
	 * Create the frame.
	 */
    public LoginUI() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setBounds(100, 100, 450, 300);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);

        JLabel lblNewLabel = new JLabel("UserName");

        username = new JTextField();
        username.setColumns(10);

        JLabel lblNewLabel_1 = new JLabel("Password");

        password = new JPasswordField();

        JButton btnNewButton = new JButton("Login");
        btnNewButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {

                String user = username.getText();
                String pass = new String(password.getPassword());

                if (authenticator.validate(user, pass)) {

                    String userRole = authenticator.getUserRole(user);
                    Integer userId = DBHelper.getUserIdByUserName(user);

                    if (userId == null) {
                        JOptionPane.showMessageDialog(LoginUI.this,
                                "Login error: user id not found.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    User loggedUser = new User(userId, user, userRole);
                    UserManager.getInstance().login(loggedUser);
                    HomeUI home = new HomeUI();
                    home.setVisible(true);
                    dispose();
                }

                else {
                    JOptionPane.showMessageDialog(LoginUI.this,
                            "Invalid username or password.",
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        GroupLayout gl_contentPane = new GroupLayout(contentPane);
        gl_contentPane.setHorizontalGroup(
            gl_contentPane.createParallelGroup(Alignment.LEADING)
                .addGroup(gl_contentPane.createSequentialGroup()
                    .addGap(107)
                    .addGroup(gl_contentPane.createParallelGroup(Alignment.TRAILING)
                        .addComponent(lblNewLabel)
                        .addComponent(lblNewLabel_1))
                    .addGap(18)
                    .addGroup(gl_contentPane.createParallelGroup(Alignment.LEADING)
                        .addComponent(btnNewButton)
                        .addGroup(gl_contentPane.createParallelGroup(Alignment.LEADING, false)
                            .addComponent(username)
                            .addComponent(password)))
                    .addContainerGap(126, Short.MAX_VALUE))
        );
        gl_contentPane.setVerticalGroup(
            gl_contentPane.createParallelGroup(Alignment.LEADING)
                .addGroup(gl_contentPane.createSequentialGroup()
                    .addGap(11)
                    .addGroup(gl_contentPane.createParallelGroup(Alignment.BASELINE)
                        .addComponent(username, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblNewLabel))
                    .addGap(18)
                    .addGroup(gl_contentPane.createParallelGroup(Alignment.BASELINE)
                        .addComponent(password, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblNewLabel_1))
                    .addGap(18)
                    .addComponent(btnNewButton)
                    .addContainerGap(134, Short.MAX_VALUE))
        );
        contentPane.setLayout(gl_contentPane);

        setLocationRelativeTo(null);
    }
    
    public static void main(String[] args) {
    	EventQueue.invokeLater(() -> {
    		new LoginUI().setVisible(true);
    	});
    }
}