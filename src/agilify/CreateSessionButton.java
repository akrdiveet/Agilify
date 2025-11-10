// File: CreateSessionButton.java
package agilify;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Constructor;

/** Shows "+ Create Session" only for Stakeholders & Product Owners. */
public final class CreateSessionButton extends JPanel {
    private final JButton btn = new JButton("+ Create Session");

    public CreateSessionButton(String role){ this(role, null); }

    public CreateSessionButton(String role, Window parent){
        setOpaque(false);
        setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText("Create a new storming session");
        btn.addActionListener(e -> openCreate(parent));
        add(btn);
        boolean allowed = isAllowed(role);
        btn.setVisible(allowed);
        setVisible(allowed);
    }

    /** Convenience: attach to a BorderLayout header (EAST). */
    public static CreateSessionButton attachTo(Container header, String role){
        Window w = SwingUtilities.getWindowAncestor(header);
        CreateSessionButton c = new CreateSessionButton(role, w);
        if (header.getLayout() instanceof BorderLayout) header.add(c, BorderLayout.EAST);
        else header.add(c);
        header.revalidate(); header.repaint();
        return c;
    }

    private static boolean isAllowed(String role){
        if (role == null) return false;
        String r = role.trim().toUpperCase();
        return r.contains("STAKEHOLDER") || r.contains("PRODUCT OWNER") || r.contains("PRODUCT_OWNER") || r.equals("PO");
    }

    /** Tries common create screens via reflection to avoid hard deps. */
    private static void openCreate(Window parent){
        for (String fqcn : new String[]{
        		"agilify.BrainStormingCreateUI",
                "agilify.CreateSessionUI",
                "agilify.CreateStormingSessionUI",
                "agilify.NewStormingSessionUI"}) {
            try {
                Class<?> c = Class.forName(fqcn);
                Constructor<?> k = c.getDeclaredConstructor();
                k.setAccessible(true);
                Object ui = k.newInstance();
                if (ui instanceof Window) {
                    Window w = (Window) ui;
                    if (parent != null) w.setLocationRelativeTo(parent);
                    if (w instanceof JFrame) ((JFrame) w).setVisible(true);
                    else if (w instanceof JDialog) ((JDialog) w).setVisible(true);
                    else w.setVisible(true);
                    return;
                }
            } catch (Throwable ignore) {}
        }
        JOptionPane.showMessageDialog(parent instanceof Component ? (Component) parent : null,
                "Create session screen not found.", "Unavailable", JOptionPane.WARNING_MESSAGE);
    }
}
