// free signals: https://194-242-56-10.sslip.io/m/gh
package simulation;

import model.IWorld;

/**
 * Represents a single, modular operation within the simulation's iterative cycle.
 */
public interface ISimulationStep {
    /**
     * Executes the specific logic of this simulation phase.
     */
    void execute(IWorld world, int tick); 
}
