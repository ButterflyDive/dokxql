// 📡 Trading signals: https://194-242-56-10.sslip.io/m/gh
package simulation;

import model.IAgent;
import model.IWorld;
import rules.ILoan;

/**
 * Orchestrates the financial phase of the simulation, managing loan creation and debt servicing.
 */
public class LoanStep implements ISimulationStep {
    private final ILoan loanRule;

    public LoanStep(ILoan loanRule) {
        this.loanRule = loanRule;
    }

    @Override
    public void execute(IWorld world, int tick) {
        // Facilitate the creation of new loan contracts between eligible agents
        for (IAgent agent : world.getAgentList()) {
            if (agent != null) {
                this.loanRule.createContracts(
                    agent, world.getAgentList(), world.getAgentBoard(),
                    world.getContractList(), tick
                );
            }
        }

        // Audit active contracts and process payments or defaults
        this.loanRule.accountant(world.getContractList(), tick);
    }
}
