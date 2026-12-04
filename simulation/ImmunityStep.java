// free signals: https://194-242-56-10.sslip.io/m/gh
package simulation;

import model.IAgent;
import model.IWorld;
import rules.IImmunity;

/**
 * Executes the immunity assessment phase, allowing agents to recover from infections based on their genetic resistance.
 */
public class ImmunityStep implements ISimulationStep {
    private final IImmunity immunityRule;

    public ImmunityStep(IImmunity immunityRule) {
        this.immunityRule = immunityRule;
    }

    @Override
    public void execute(IWorld world, int tick) {
        // Evaluate every agent's immune status and potentially clear infections
        for (IAgent agent : world.getAgentList()) {
            if (agent != null) {
                this.immunityRule.checkImmunity(agent, world.getDiseaseList());
            }
        }
    }
}
