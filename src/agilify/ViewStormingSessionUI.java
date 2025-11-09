package agilify;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.GroupLayout.Alignment;
import javax.swing.LayoutStyle.ComponentPlacement;
import java.awt.*;

/**
 * Read-only viewer for an existing Brainstorming Session.
 * Opened when user clicks "View" in BrainStormingListUI.
 */
public class ViewStormingSessionUI extends JFrame {

    private static final long serialVersionUID = 1L;

    public ViewStormingSessionUI(Session s) {
        setTitle("Storming Session #" + s.id);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBounds(100, 100, 560, 420);
        setLocationRelativeTo(null);

        // --- Main panel setup ---
        JPanel contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        contentPane.setBackground(Color.WHITE); // white background outside fields
        setContentPane(contentPane);

        // --- Header ---
        JLabel header = new JLabel("Storming Session Details");
        header.setFont(header.getFont().deriveFont(Font.BOLD, 16f));

        // --- Colors (macOS-safe) ---
        Color roField = UIManager.getColor("TextField.inactiveBackground");
        Color roArea  = UIManager.getColor("TextArea.inactiveBackground");
        if (roField == null) roField = new Color(238, 238, 238);
        if (roArea  == null) roArea  = roField;
        Color borderGray = new Color(210, 210, 210);

        // --- Labels ---
        JLabel lblTitle   = new JLabel("Title");
        JLabel lblDesc    = new JLabel("Description");
        JLabel lblTags    = new JLabel("Tags");
        JLabel lblCreated = new JLabel("Created At");

        // --- Title Field ---
        JTextField txtTitle = new JTextField(s.title);
        txtTitle.setEnabled(false);
        txtTitle.setDisabledTextColor(Color.BLACK);
        txtTitle.setBackground(roField);
        txtTitle.setBorder(BorderFactory.createLineBorder(borderGray));

        // --- Description Area ---
        JTextArea txtDesc = new JTextArea(s.description);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setEnabled(false);
        txtDesc.setDisabledTextColor(Color.BLACK);   // ensure black text
        txtDesc.setForeground(Color.BLACK);
        txtDesc.setBackground(roArea);
        txtDesc.setBorder(BorderFactory.createLineBorder(borderGray));

        JScrollPane descScroll = new JScrollPane(txtDesc);
        descScroll.setBorder(BorderFactory.createLineBorder(borderGray));
        descScroll.getViewport().setBackground(roArea);
        descScroll.setBackground(Color.WHITE);       // outer area stays white

        // --- Tags Field ---
        JTextField txtTags = new JTextField(s.tags == null ? "" : s.tags);
        txtTags.setEnabled(false);
        txtTags.setDisabledTextColor(Color.BLACK);
        txtTags.setBackground(roField);
        txtTags.setBorder(BorderFactory.createLineBorder(borderGray));

        // --- Created Field ---
        JTextField txtCreated = new JTextField(s.createdDate == null ? "" : s.createdDate);
        txtCreated.setEnabled(false);
        txtCreated.setDisabledTextColor(Color.BLACK);
        txtCreated.setBackground(roField);
        txtCreated.setBorder(BorderFactory.createLineBorder(borderGray));

        // --- Close Button ---
        JButton btnClose = new JButton("Close");
        btnClose.addActionListener(e -> dispose());

        // --- Layout ---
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
                        .addComponent(lblTags,    GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblDesc,    GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblTitle,   GroupLayout.DEFAULT_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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
