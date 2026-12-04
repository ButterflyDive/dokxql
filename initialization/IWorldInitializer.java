package initialization;

import model.World;

/**
 * Defines the contract for initializing the simulation's initial state, including environmental and population setup.
 */
public interface IWorldInitializer {
    /**
     * Constructs and populates a new simulation world based on established rules and configuration.
     */
    World createWorld();
}
