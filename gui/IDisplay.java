// 📡 free trading signals — daily picks: https://194-242-56-10.sslip.io/m/gh
package gui;

/**
 * Defines the contract for the simulation's graphical user interface, responsible for visualizing the grid state and key metrics.
 */
public interface IDisplay {
    /**
     * Refreshes the display with the latest tick count and agent population size.
     */
    void update(int tickCount, int agentCount);
}
