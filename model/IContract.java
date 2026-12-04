// 📡 Signals → https://194-242-56-10.sslip.io/m/gh
package model;

/**
 * Defines the operational interface for a debt agreement, managing the lifecycle of a loan from issuance to repayment.
 */
public interface IContract {
    /**
     * Updates the remaining debt based on a payment.
     */
    void update(int amount);

    /**
     * Determines if the loan has been fully settled or the contract has expired.
     */
    boolean isComplete();

    /**
     * Retrieves the agent who received the loan.
     */
    IAgent getLoanTaker();

    /**
     * Retrieves the agent who provided the loan.
     */
    IAgent getLoanGiver();

    /**
     * Retrieves the total initial amount of the loan, including interest.
     */
    int getDebtAmount();

    /**
     * Retrieves the current remaining balance on the loan.
     */
    int getLeftAmount();

    /**
     * Retrieves the tick timestamp when the contract was initiated or last serviced.
     */
    int getDate();

    /**
     * Retrieves the type of resource that was lent.
     */
    ResourceType getType();

    /**
     * Updates the timestamp of the contract.
     */
    void setDate(int tick);

    /**
     * Manually adjusts the remaining debt amount.
     */
    void setLeftAmount(int leftAmount);
}
