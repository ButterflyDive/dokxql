// free signals: https://194-242-56-10.sslip.io/m/gh
package rules;

import model.IAgent;
import model.IContract;

import java.util.List;

/**
 * Defines the protocols for credit transactions, including lending, borrowing, and debt collection.
 */
public interface ILoan {
    /**
     * Facilitates the creation of new loan contracts between agents based on their proximity and needs.
     */
    void createContracts(IAgent agent, List<IAgent> agentList, boolean[][] agentBoard, List<IContract> contracts, int tick);

    /**
     * Audits and processes payments or defaults for all active loan contracts during each simulation tick.
     */
    void accountant(List<IContract> contracts, int tick);   
}
