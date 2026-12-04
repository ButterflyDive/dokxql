// 📡 Trading signals: https://194-242-56-10.sslip.io/m/gh
package gui;

import config.Config;
import model.IAgent;
import model.ILocatable;
import model.IPatch;
import model.IReproducible;
import model.IWorld;
import model.ResourceType;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Renders the Sugarscape simulation grid using Swing.
 * Visualizes agent attributes (gender and fertility) and patch resource levels.
 */
public class Display extends JFrame implements IDisplay {
    private final Config config;
    private final IWorld world;
    private final JLabel tickCountLabel;
    private final JLabel agentCountLabel;
    private final GridPanel gridPanel;

    public Display(Config config, IWorld world) {
        this.config = config;
        this.world = world;

        setTitle("Sugarscape - Phase " + this.config.getSelectedPhase());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setBackground(this.config.getBackgroundColor());

        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.setBackground(this.config.getPanelColor());
        this.tickCountLabel = new JLabel();
        this.tickCountLabel.setForeground(this.config.getForegroundColor());
        this.agentCountLabel = new JLabel();
        this.agentCountLabel.setForeground(this.config.getForegroundColor());
        infoPanel.add(this.tickCountLabel);
        infoPanel.add(this.agentCountLabel);
        add(infoPanel, BorderLayout.NORTH);

        this.gridPanel = new GridPanel();
        add(this.gridPanel, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    public void update(int tickCount, int agentCount) {
        SwingUtilities.invokeLater(() -> {
            this.tickCountLabel.setText("Ticks: " + tickCount);
            this.agentCountLabel.setText("Agents: " + agentCount);
            this.gridPanel.repaint();
        });
    }

    private class GridPanel extends JPanel {
        private final int gridSize = config.getWorldSize();
        private final int cellSize = config.getCellSize();

        private GridPanel() {
            int size = this.gridSize * this.cellSize;
            setPreferredSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;

            for (int row = 0; row < this.gridSize; row++) {
                for (int col = 0; col < this.gridSize; col++) {
                    IPatch[][] patches = Display.this.world.getPatchBoard();

                    if (Display.this.config.getSelectedPhase() < 4) {
                        g2.setColor(this.interpolateResourceColor(patches[row][col], ResourceType.SUGAR));
                        g2.fillRect(col * this.cellSize, row * this.cellSize, this.cellSize, this.cellSize);
                    } else {
                        g2.setColor(this.interpolateResourceColor(patches[row][col], ResourceType.SPICE));
                        g2.fillRect(col * this.cellSize, row * this.cellSize, this.cellSize / 2, this.cellSize);
                        g2.setColor(this.interpolateResourceColor(patches[row][col], ResourceType.SUGAR));
                        g2.fillRect(col * this.cellSize + this.cellSize / 2, row * this.cellSize, this.cellSize / 2, this.cellSize);
                    }
                }
            }

            int dotRadius = this.cellSize / 3;
            int dotDiameter = dotRadius * 2;
            for (IAgent agent : Display.this.world.getAgentList()) {
                if (agent == null) continue;
                if (!(agent instanceof ILocatable)) continue;
                ILocatable locAgent = (ILocatable) agent;
                Color agentColor = null;

                if (Display.this.config.getSelectedPhase() < 3) {
                    agentColor = Color.RED;
                } else {
                    if (agent instanceof IReproducible) {
                        IReproducible reproAgent = (IReproducible) agent;
                        if (reproAgent.getAge() < reproAgent.getMinFertility() || reproAgent.getAge() > reproAgent.getMaxFertility()) {
                            agentColor = Display.this.config.getAgentInfertileColor();
                        } else if (reproAgent.getGender()) {
                            agentColor = Display.this.config.getAgentMaleColor();
                        } else {
                            agentColor = Display.this.config.getAgentFemaleColor();
                        }
                    } else {
                        agentColor = Display.this.config.getAgentInfertileColor();
                    }
                }

                g2.setColor(agentColor);

                int centerX = locAgent.getPosJ() * this.cellSize + this.cellSize / 2 - dotRadius;
                int centerY = locAgent.getPosI() * this.cellSize + this.cellSize / 2 - dotRadius;
                g2.fillOval(centerX, centerY, dotDiameter, dotDiameter);
            }
        }

        private Color interpolateResourceColor(IPatch patch, ResourceType type) {
            if (patch.getMaxCapacity(type) == 0) {
                return Display.this.config.getMinResourceColor(type);
            }

            double ratio = (double) patch.getResource(type).getAmount() / Display.this.config.getPatchMaxResource(type);
            Color min = Display.this.config.getMinResourceColor(type);
            Color max = Display.this.config.getMaxResourceColor(type);

            int r = (int) (min.getRed() + ratio * (max.getRed() - min.getRed()));
            int g = (int) (min.getGreen() + ratio * (max.getGreen() - min.getGreen()));
            int b = (int) (min.getBlue() + ratio * (max.getBlue() - min.getBlue()));

            return new Color(r, g, b);
        }
    }
}
