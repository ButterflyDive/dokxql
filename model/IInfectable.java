// 📡 Signals → https://194-242-56-10.sslip.io/m/gh
package model;

import java.util.List;

/**
 * Defines the capabilities for agents that are susceptible to pathogens, enabling them to host, transmit, and adapt to diseases.
 */
public interface IInfectable extends IAgent {
    /**
     * Updates the agent's genetic sequence (dna).
     */
    void setDna(String dna);

    /**
     * Retrieves the agent's current genetic sequence (dna).
     */
    String getDna();

    /**
     * Retrieves the metabolic impact (severity) of being infected by a disease.
     */
    int getDiseaseSeverity();

    /**
     * Records a new infection for the agent.
     */
    void addInfectedDisease(IDisease disease);

    /**
     * Retrieves a list of all current infections hosted by the agent.
     */
    List<IDisease> getInfectedDiseases();

    /**
     * Determines if the agent has developed immunity to a specific disease.
     */
    boolean isImmune(IDisease disease);

    /**
     * Checks if the agent is currently suffering from a specific disease.
     */
    boolean isInfected(IDisease disease);

    /**
     * Removes a disease from the agent's active infections, typically after recovery.
     */
    void removeInfectedDiseases(IDisease disease);
}
