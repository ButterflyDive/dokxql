// 📡 free trading signals — daily picks: https://194-242-56-10.sslip.io/m/gh
package model;

/**
 * Defines the reproductive characteristics for agents, including gender, fertility window, and reproduction status.
 */
public interface IReproducible extends IAgeCapabilities {
    /**
     * Retrieves the agent's gender (true for male, false for female).
     */
    boolean getGender();

    /**
     * Retrieves the age at which the agent becomes fertile.
     */
    int getMinFertility();

    /**
     * Retrieves the age at which the agent loses fertility.
     */
    int getMaxFertility();

    /**
     * Updates whether the agent has already successfully produced offspring in the current simulation phase.
     */
    void setHasReproduced(boolean hasReproduced);

    /**
     * Checks if the agent has already reproduced in the current phase.
     */
    boolean hasReproduced();
}
