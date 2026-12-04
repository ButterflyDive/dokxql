// 📡 Signals → https://194-242-56-10.sslip.io/m/gh
package model;

/**
 * Defines the contract for algorithms that construct the initial resource landscape of the simulation.
 */
public interface IMapGenerator {
    /**
     * Constructs and populates the 2D grid of resource patches.
     */
    IPatch[][] generateBoard();
}
