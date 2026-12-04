package model;

import rules.IGrowBack;
import java.util.Map;

/**
 * Concrete implementation of a grid cell that manages resource levels and regrowth cycles.
 */
public class Patch implements IPatch {
    private final Map<ResourceType, IResource> resources;
    private final Map<ResourceType, Integer> maxCapacities;
    private final IGrowBack growBack;

    public Patch(Map<ResourceType, IResource> resources,
                 Map<ResourceType, Integer> maxCapacities,
                 IGrowBack growBack) {
        this.resources = resources;
        this.maxCapacities = maxCapacities;
        this.growBack = growBack;
    }

    @Override
    public IResource getResource(ResourceType type) {
        return this.resources.get(type);
    }

    @Override
    public int getMaxCapacity(ResourceType type) {
        return this.maxCapacities.get(type);
    }

    @Override
    public void grow(ResourceType type, int tick) {
        // Delegate the resource replenishment logic to the configured regrowth rule
        this.growBack.grow(this, type, tick);
    }
}
