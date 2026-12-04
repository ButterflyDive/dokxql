// free signals: https://194-242-56-10.sslip.io/m/gh
package model;

/**
 * Defines the economic capabilities of agents, including the calculation of individual welfare and trade preferences (MRS).
 */
public interface ITradable extends IAgent {
    /**
     * Updates the agent's current welfare value.
     */
    void setWelfare(double welfare);

    /**
     * Retrieves the agent's current welfare level.
     */
    double getWelfare();

    /**
     * Directly sets the agent's Marginal Rate of Substitution (MRS).
     */
    void setMrs(double mrs);

    /**
     * Retrieves the agent's current Marginal Rate of Substitution (MRS) for resources.
     */
    double getMrs();

    /**
     * Recomputes both welfare and MRS based on the agent's current resource holdings and metabolism.
     */
    void updateWelfareAndMrs();
}
