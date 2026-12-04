// free signals: https://194-242-56-10.sslip.io/m/gh
package simulation;

import model.IAgent;
import model.ILocatable;
import model.IPatch;
import model.IWorld;
import rules.AgentUtilities;
import rules.IMigration;

import java.util.List;

/**
 * Manages the spatial dynamics of the simulation, including agent movement and life-cycle validation.
 */
public class MigrationStep implements ISimulationStep {
    private final IMigration migrationRule;

    public MigrationStep(IMigration migrationRule) {
        this.migrationRule = migrationRule;
    }

    @Override
    public void execute(IWorld world, int tick) {
        List<IAgent> agents = world.getAgentList();
        boolean[][] agentBoard = world.getAgentBoard();
        IPatch[][] patches = world.getPatchBoard();

        for (int i = 0; i < agents.size(); i++) {
            IAgent agent = agents.get(i);
            if (agent != null) {
                // Check if the agent has died before attempting to move
                if (AgentUtilities.isDead(agent)) {
                    this.removeAgent(agent, agents, agentBoard, i);
                    continue;
                }

                this.migrationRule.migrate(agent, patches, agentBoard);

                // Re-evaluate health status after movement and resource consumption
                if (AgentUtilities.isDead(agent)) {
                    this.removeAgent(agent, agents, agentBoard, i);
                }
            }
        }
    }

    /**
     * Cleans up the state when an agent dies, freeing up their grid position.
     */
    private void removeAgent(IAgent agent, List<IAgent> agents, boolean[][] agentBoard, int index) {
        if (agent instanceof ILocatable) {
            agentBoard[((ILocatable) agent).getPosI()][((ILocatable) agent).getPosJ()] = false;
        }
        agents.set(index, null);
    }
}
