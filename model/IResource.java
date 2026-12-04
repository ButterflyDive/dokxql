package model;

/**
 * Defines the generic interface for consumable resources within the simulation, abstracting specific resource types like sugar and spice.
 */
public interface IResource {
    /**
     * Retrieves the specific type classification of the resource.
     */
    ResourceType getType();

    /**
     * Retrieves the current quantity of this resource.
     */
    int getAmount();

    /**
     * Directly sets the quantity of this resource.
     */
    void setAmount(int amount);

    /**
     * Adjusts the quantity of this resource by a specified delta.
     */
    void addAmount(int amount);
}
