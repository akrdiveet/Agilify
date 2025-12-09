package agilify.integration.jira;

import javax.swing.*;
import java.awt.*;

public class JiraCredentialsDialog extends JDialog {

    private JTextField urlField;
    private JTextField projectField;
    private JTextField emailField;
    private JTextField tokenField;

    private boolean confirmed = false;

    public JiraCredentialsDialog(JFrame parent) {
        super(parent, "Enter Jira Credentials", true);
        setLayout(new BorderLayout(10, 10));
        setSize(450, 300);
        setLocationRelativeTo(parent);

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        urlField     = new JTextField();
        projectField = new JTextField();
        emailField   = new JTextField();
        tokenField   = new JTextField();

        form.add(new JLabel("Jira Base URL:"));
        form.add(urlField);

        form.add(new JLabel("Project Key:"));
        form.add(projectField);

        form.add(new JLabel("Email (Jira Login):"));
        form.add(emailField);

        form.add(new JLabel("API Token:"));
        form.add(tokenField);

        add(form, BorderLayout.CENTER);

        JButton ok = new JButton("Export");
        JButton cancel = new JButton("Cancel");

        ok.addActionListener(e -> {
            confirmed = true;
            setVisible(false);
        });

        cancel.addActionListener(e -> {
            confirmed = false;
            setVisible(false);
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(ok);

        add(buttons, BorderLayout.SOUTH);
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public JiraConfig getConfig() {
        return new JiraConfig(
                urlField.getText().trim(),
                projectField.getText().trim(),
                emailField.getText().trim(),
                tokenField.getText().trim(),
                "customfield_10016" // story points field id
        );
    }
}
