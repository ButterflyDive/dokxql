// 📡 Signals → https://194-242-56-10.sslip.io/m/gh
package model;

/**
 * Represents a single geographical unit (patch) in the simulation grid that hosts and regenerates resources.
 */
public interface IPatch {
    /**
     * Retrieves the specified resource object current residing on this patch.
     */
    IResource getResource(ResourceType type);

    /**
     * Retrieves the maximum resource capacity for the specified type on this patch.
     */
    int getMaxCapacity(ResourceType type);

    /**
     * Triggers the regrowth logic for the specified resource type based on the current simulation tick.
     */
    void grow(ResourceType type, int tick);
}
