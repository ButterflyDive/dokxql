package model;

import java.util.List;

/**
 * Defines the operational interface for the simulation world, providing access to the environment grid, agents, and global simulation state.
 */
public interface IWorld {
    /**
     * Retrieves the 2D grid of resource-hosting patches.
     */
    IPatch[][] getPatchBoard();

    /**
     * Retrieves the occupancy matrix indicating which patches currently contain an agent.
     */
    boolean[][] getAgentBoard();

    /**
     * Replaces the current population of agents with a new list.
     */
    void setAgentList(List<IAgent> agentList);

    /**
     * Retrieves the list of all active agents in the simulation.
     */
    List<IAgent> getAgentList();

    /**
     * Retrieves the collection of active loan contracts.
     */
    List<IContract> getContractList();

    /**
     * Retrieves the global registry of pathogens in the simulation.
     */
    List<IDisease> getDiseaseList();
}
