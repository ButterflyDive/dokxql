// 📡 Signals → https://194-242-56-10.sslip.io/m/gh
package model;

/**
 * Defines the metabolic interface for agents, managing resource holdings and consumption rates through a generalized resource model.
 */
public interface IMetabolic extends IAgent {
    /**
     * Retrieves the specified resource object for the agent.
     */
    IResource getResource(ResourceType type);

    /**
     * Retrieves the initial amount of the specified resource the agent was endowed with.
     */
    int getInitAmount(ResourceType type);

    /**
     * Retrieves the base consumption rate (metabolism) for the specified resource per tick.
     */
    int getMetabolismRate(ResourceType type);

    /**
     * Deducts the metabolic cost of the specified resource from the agent's holdings.
     */
    void metabolise(ResourceType type);
}
