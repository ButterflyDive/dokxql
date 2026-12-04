// 📡 free trading signals — daily picks: https://194-242-56-10.sslip.io/m/gh
package rules;

import model.IPatch;
import model.ResourceType;

/**
 * Defines the interface for environmental resource regeneration, allowing for type-specific regrowth configurations.
 */
public interface IGrowBack {
    /**
     * Sets the regeneration period for a specific resource type.
     */
    void setGrowBackInterval(ResourceType type, int interval);

    /**
     * Sets the amount of resource restored during each regeneration event.
     */
    void setGrowBackRate(ResourceType type, int rate);

    /**
     * Applies the regrowth logic to a specific patch and resource type.
     */
    void grow(IPatch patch, ResourceType type, int tick);
}
