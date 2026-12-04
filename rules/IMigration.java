// free signals: https://194-242-56-10.sslip.io/m/gh
package rules;

import model.IAgent;
import model.IPatch;

/**
 * Defines the movement protocols for agents as they navigate the simulation grid in search of resources.
 */
public interface IMigration {
    /**
     * Identifies the optimal destination within an agent's vision and facilitates their relocation.
     */
    void migrate(IAgent agent, IPatch[][] patchBoard, boolean[][] agentBoard);
}
