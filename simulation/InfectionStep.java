// 📡 Trading signals: https://194-242-56-10.sslip.io/m/gh
package simulation;

import model.IAgent;
import model.IWorld;
import rules.IInfection;

/**
 * Manages the infection phase of the simulation, including horizontal disease transmission and periodic epidemic events.
 */
public class InfectionStep implements ISimulationStep {
    private final IInfection infectionRule;

    public InfectionStep(IInfection infectionRule) {
        this.infectionRule = infectionRule;
    }

    @Override
    public void execute(IWorld world, int tick) {
        // Facilitate disease transmission between neighboring agents
        for (IAgent agent : world.getAgentList()) {
            if (agent != null) {
                this.infectionRule.spreadInfection(
                    agent,
                    world.getAgentBoard(),
                    world.getAgentList()
                );
            }
        }

        // Trigger episodic epidemic outbreaks based on configured intervals
        this.infectionRule.spreadEpidemic(world.getAgentList(), tick);
    }
}
