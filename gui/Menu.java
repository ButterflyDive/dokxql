// 📡 Signals → https://194-242-56-10.sslip.io/m/gh
package gui;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class Menu {
    public static int showMenu() {
        String[] phases = {
            "Phase 1: Migration & Resource Growback",
            "Phase 2: Migration & Emergence (Herd Behavior)",
            "Phase 3: Demographics & Reproduction",
            "Phase 4: Two Resources (Sugar & Spice)",
            "Phase 5: Trade & Decentralized Markets",
            "Phase 6: Financial Credit & Loans",
            "Phase 7: Epidemiology & Immunology",
            "Phase 8: The Edge of Life"
        };

        JComboBox<String> phaseComboBox = new JComboBox<>(phases);
        phaseComboBox.setFont(new Font("Arial", Font.PLAIN, 12));

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(new JLabel("Select the Simulation Phase to execute:"), BorderLayout.NORTH);
        panel.add(phaseComboBox, BorderLayout.CENTER);

        Object[] options = { "Start Simulation", "Cancel" };

        SwingUtilities.invokeLater(phaseComboBox::requestFocusInWindow);

        int result = JOptionPane.showOptionDialog(
            null, panel, "Sugarscape Launcher",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE,
            null, options, options[0]
        );

        return (result == JOptionPane.OK_OPTION) ? phaseComboBox.getSelectedIndex() + 1 : -1;
    }
}
