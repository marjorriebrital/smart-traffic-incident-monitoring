package ph.butuan.smarttraffic.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Font;

final class UiStyle {
    static final Color NAVY = new Color(22, 42, 72);
    static final Color BLUE = new Color(39, 105, 190);
    static final Color BACKGROUND = new Color(245, 247, 250);
    static final Color BORDER = new Color(220, 226, 234);
    static final Color TEXT = new Color(38, 48, 62);
    static final Color MUTED = new Color(105, 117, 132);

    private UiStyle() {
    }

    static JButton button(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(primary ? Color.WHITE : TEXT);
        button.setBackground(primary ? BLUE : Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? BLUE : BORDER),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        return button;
    }

    static void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
    }
}
