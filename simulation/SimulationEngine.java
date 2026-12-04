// free signals: https://194-242-56-10.sslip.io/m/gh
package simulation;

import config.Config;
import gui.IDisplay;
import model.IAgent;
import model.IWorld;

import java.util.List;

/**
 * The core execution engine that manages the simulation's iterative lifecycle, executing phases sequentially and refreshing the UI.
 */
public class SimulationEngine implements ISimulationEngine {
    private final Config config;
    private final IWorld world;
    private final IDisplay gui;
    private final List<ISimulationStep> steps;

    public SimulationEngine(Config config, IWorld world, IDisplay gui, List<ISimulationStep> steps) {
        this.config = config;
        this.world = world;
        this.gui = gui;
        this.steps = steps;
    }

    @Override
    public void run() {
        // Main simulation loop running for the configured number of ticks
        for (int tick = 1; tick <= this.config.getTickCount(); tick++) {
            // Execute each modular simulation phase in sequence
            for (ISimulationStep step : this.steps) {
                step.execute(this.world, tick);
            }

            // Update the graphical display with the current state
            this.gui.update(tick, this.agentCount());
            
            // Regulate the simulation speed to ensure visual clarity
            try {
                Thread.sleep(this.config.getThreadSleepTime());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Calculates the current number of active agents in the world.
     */
    private int agentCount() {
        int count = 0;
        for (IAgent agent : this.world.getAgentList()) {
            if (agent != null) {
                count++;
            }
        }
        return count;
    }
}
