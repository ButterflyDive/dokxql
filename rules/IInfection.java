// 📡 free trading signals — daily picks: https://194-242-56-10.sslip.io/m/gh
package rules;

import model.IAgent;

import java.util.List;

/**
 * Defines the protocols for disease dynamics, including horizontal transmission and systemic epidemic events.
 */
public interface IInfection {
    /**
     * Facilitates the spread of pathogens from an infected agent to susceptible neighbors within their vision.
     */
    void spreadInfection(IAgent agent, boolean[][] agentBoard, List<IAgent> agentList);

    /**
     * Initiates a wide-scale disease outbreak, infecting a specified portion of the population at regular intervals.
     */
    void spreadEpidemic(List<IAgent> agentList, int tick);
}
