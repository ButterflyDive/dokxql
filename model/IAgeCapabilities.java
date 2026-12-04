// free signals: https://194-242-56-10.sslip.io/m/gh
package model;

/**
 * Defines the lifecycle tracking capabilities for agents, enabling age incrementation and lifespan monitoring.
 */
public interface IAgeCapabilities extends IAgent {
    /**
     * Increments the agent's current age by one simulation tick.
     */
    void incrementAge();

    /**
     * Retrieves the agent's current age.
     */
    int getAge();

    /**
     * Retrieves the maximum age the agent can reach before dying of natural causes.
     */
    int getMaxAge();
}
