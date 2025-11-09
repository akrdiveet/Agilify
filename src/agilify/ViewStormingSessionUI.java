package agilify;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.GroupLayout.Alignment;
import javax.swing.LayoutStyle.ComponentPlacement;
import java.awt.*;

/**
 * Read-only viewer for an existing Brainstorming Session
 * Used when user clicks View button in BrainStormingListUI.
 */
public class ViewStormingSessionUI extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

    public ViewStormingSessionUI(Session s) {
        setTitle("Storming Session #" + s.id);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 560, 420);
        setLocationRelativeTo(null);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(contentPane);

        JLabel header = new JLabel("Storming Session Details");
        header.setFont(header.getFont().deriveFont(Font.BOLD, 16f));

        JLabel lblTitle = new JLabel("Title");
        JTextField txtTitle = new JTextField(s.title);
        txtTitle.setEditable(false);

        JLabel lblDesc = new JLabel("Description");
        JTextArea txtDesc = new JTextArea(s.description);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setEditable(false);
        JScrollPane descScroll = new JScrollPane(txtDesc);

        JLabel lblTags = new JLabel("Tags");
        JTextField txtTags = new JTextField(s.tags == null ? "" : s.tags);
        txtTags.setEditable(false);

        JLabel lblCreated = new JLabel("Created At");
        JTextField txtCreated = new JTextField(s.createdDate == null ? "" : s.createdDate);
        txtCreated.setEditable(false);

        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(e -> dispose());

        GroupLayout gl = new GroupLayout(contentPane);
        gl.setAutoCreateGaps(true);
        gl.setAutoCreateContainerGaps(true);

        gl.setHorizontalGroup(
            gl.createParallelGroup(Alignment.LEADING)
              .addGroup(gl.createSequentialGroup()
                   .addComponent(header)
                   .addPreferredGap(ComponentPlacement.RELATED, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                   .addComponent(btnClose, GroupLayout.PREFERRED_SIZE, 90, GroupLayout.PREFERRED_SIZE))
              .addGroup(gl.createSequentialGroup()
                   .addGroup(gl.createParallelGroup(Alignment.TRAILING, false)
                        .addComponent(lblCreated, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblTags, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblDesc, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblTitle, GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                   .addPreferredGap(ComponentPlacement.UNRELATED)
                   .addGroup(gl.createParallelGroup(Alignment.LEADING)
                        .addComponent(txtTitle)
                        .addComponent(descScroll)
                        .addComponent(txtTags)
                        .addComponent(txtCreated)))
        );

        gl.setVerticalGroup(
            gl.createSequentialGroup()
              .addGroup(gl.createParallelGroup(Alignment.BASELINE)
                   .addComponent(header)
                   .addComponent(btnClose))
              .addGap(8)
              .addGroup(gl.createParallelGroup(Alignment.BASELINE)
                   .addComponent(lblTitle)
                   .addComponent(txtTitle, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
              .addPreferredGap(ComponentPlacement.UNRELATED)
              .addGroup(gl.createParallelGroup(Alignment.LEADING)
                   .addComponent(lblDesc)
                   .addComponent(descScroll, GroupLayout.PREFERRED_SIZE, 180, GroupLayout.PREFERRED_SIZE))
              .addPreferredGap(ComponentPlacement.UNRELATED)
              .addGroup(gl.createParallelGroup(Alignment.BASELINE)
                   .addComponent(lblTags)
                   .addComponent(txtTags, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
              .addPreferredGap(ComponentPlacement.UNRELATED)
              .addGroup(gl.createParallelGroup(Alignment.BASELINE)
                   .addComponent(lblCreated)
                   .addComponent(txtCreated, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE))
        );

        contentPane.setLayout(gl);
    }
}
