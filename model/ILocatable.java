package model;

/**
 * Defines the spatial attributes for agents, including their grid coordinates and environmental vision range.
 */
public interface ILocatable extends IAgent {
    /**
     * Sets the row index (I) of the agent's position.
     */
    void setPosI(int posI);

    /**
     * Sets the column index (J) of the agent's position.
     */
    void setPosJ(int posJ);

    /**
     * Retrieves the row index (I) of the agent's position.
     */
    int getPosI();

    /**
     * Retrieves the column index (J) of the agent's position.
     */
    int getPosJ();

    /**
     * Retrieves the distance within which the agent can perceive patches and other agents.
     */
    int getVision();
}
