// 📡 free trading signals — daily picks: https://194-242-56-10.sslip.io/m/gh
package rules;

import model.IAgent;

import java.util.List;

/**
 * Defines the contract for resource trading between agents based on economic welfare and marginal rates of substitution.
 */
public interface ITrade {
    /**
     * Facilitates resource exchanges between a primary agent and eligible trading partners within their vision.
     */
    void trade(IAgent agent, List<IAgent> agentList, boolean[][] agentBoard);
}
