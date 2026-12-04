// 📡 Signals → https://194-242-56-10.sslip.io/m/gh
package simulation;

import model.IAgent;
import model.IReproducible;
import model.IWorld;
import rules.IReproduce;

import java.util.ArrayList;
import java.util.List;

/**
 * Orchestrates the biological reproduction phase, allowing eligible agents to produce offspring.
 */
public class ReproductionStep implements ISimulationStep {
    private final IReproduce reproductionRule;

    public ReproductionStep(IReproduce reproductionRule) {
        this.reproductionRule = reproductionRule;
    }

    @Override
    public void execute(IWorld world, int tick) {
        List<IAgent> current = world.getAgentList();
        
        // Reset the reproduction status for all agents at the start of the phase
        for (IAgent agent : current) {
            if (agent instanceof IReproducible) {
                ((IReproducible) agent).setHasReproduced(false);
            }
        }

        boolean[][] agentBoard = world.getAgentBoard();
        List<IAgent> newList = new ArrayList<>(current);

        // Process reproduction logic for every active agent
        for (IAgent agent : current) {
            if (agent != null) {
                newList = this.reproductionRule.reproduce(agent, newList, agentBoard);
            }
        }

        world.setAgentList(newList);
    }
}
