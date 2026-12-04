// free signals: https://194-242-56-10.sslip.io/m/gh
package simulation;

import model.IAgent;
import model.IWorld;
import rules.ITrade;

/**
 * Orchestrates the resource exchange phase of the simulation, allowing agents to trade with one another.
 */
public class TradeStep implements ISimulationStep {
    private final ITrade tradeRule;

    public TradeStep(ITrade tradeRule) {
        this.tradeRule = tradeRule;
    }

    @Override
    public void execute(IWorld world, int tick) {
        // Iterate through all active agents to facilitate potential trades
        for (IAgent agent : world.getAgentList()) {
            if (agent != null) {
                this.tradeRule.trade(agent, world.getAgentList(), world.getAgentBoard());
            }
        }
    }
}
