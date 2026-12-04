package simulation;

import model.IAgeCapabilities;
import model.IAgent;
import model.IWorld;

/**
 * Handles the aging process for all agents within the simulation.
 */
public class AgeStep implements ISimulationStep {
    @Override
    public void execute(IWorld world, int tick) {
        // Increment the age of every agent that possesses age-tracking capabilities
        for (IAgent agent : world.getAgentList()) {
            if (agent instanceof IAgeCapabilities) {
                ((IAgeCapabilities) agent).incrementAge();
            }
        }
    }
}
