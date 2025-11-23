package agilify;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;

public final class SprintReady {
    private final JComboBox<String> status;
    private final JComboBox<Integer> effort;
    private final JTextArea uat;
    private final JComboBox<String> priority;
    private Object last;
    private boolean internal;

    public SprintReady(JComboBox<String> status,
                       JComboBox<Integer> effort,
                       JTextArea uat,
                       JComboBox<String> priority) {
        this.status = status;
        this.effort = effort;
        this.uat = uat;
        this.priority = priority;
        this.last = status.getSelectedItem();

        status.addItemListener(e -> {
            if (e.getStateChange() != ItemEvent.SELECTED || internal) return;
            if (isSprintReady(status.getSelectedItem()) && !complete()) {
                warn(status);
                revert();
            } else {
                last = status.getSelectedItem();
            }
        });
    }

    public boolean enforceOnSave(Component parent) {
        if (isSprintReady(status.getSelectedItem()) && !complete()) {
            warn(parent);
            return false;
        }
        return true;
    }

    private boolean complete() {
        Integer eff = (Integer) effort.getSelectedItem();
        String pr = (String) priority.getSelectedItem();
        String u = uat.getText() == null ? "" : uat.getText().trim();
        return eff != null && pr != null && !pr.isBlank() && !u.isBlank();
    }

    private void revert() {
        internal = true;
        try { status.setSelectedItem(last); } finally { internal = false; }
    }

    private static boolean isSprintReady(Object o) {
        return "Sprint Ready".equalsIgnoreCase(String.valueOf(o));
    }

    private static void warn(Component parent) {
        JOptionPane.showMessageDialog(parent,
            "To mark as Sprint Ready, set:\n• Effort Level\n• Priority\n• User Acceptance Test",
            "Missing required data", JOptionPane.WARNING_MESSAGE);
    }
}