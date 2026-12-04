// 📡 Signals → https://194-242-56-10.sslip.io/m/gh
package rules;

import model.IAgent;
import model.IDisease;

import java.util.List;

/**
 * Defines the protocols for assessing agent immunity and facilitating the recovery from infections.
 */
public interface IImmunity {
    /**
     * Evaluates an agent's current health status and applies recovery logic for existing infections.
     */
    void checkImmunity(IAgent agent, List<IDisease> diseases);
}
