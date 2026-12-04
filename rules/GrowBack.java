// 📡 Trading signals: https://194-242-56-10.sslip.io/m/gh
package rules;

import model.IPatch;
import model.IResource;
import model.ResourceType;

import java.util.EnumMap;
import java.util.Map;

/**
 * Implements the ecological replenishment logic for resources, restoring them at configured rates and intervals.
 */
public class GrowBack implements IGrowBack {
    private final Map<ResourceType, Integer> growBackIntervals = new EnumMap<>(ResourceType.class);
    private final Map<ResourceType, Integer> growBackRates = new EnumMap<>(ResourceType.class);

    @Override
    public void setGrowBackInterval(ResourceType type, int interval) {
        this.growBackIntervals.put(type, interval);
    }

    @Override
    public void setGrowBackRate(ResourceType type, int rate) {
        this.growBackRates.put(type, rate);
    }

    @Override
    public void grow(IPatch patch, ResourceType type, int tick) {
        int interval = this.growBackIntervals.getOrDefault(type, 1);
        int rate = this.growBackRates.getOrDefault(type, 1);
        
        // Resources regenerate only at specified tick intervals
        if (tick % interval == 0 && tick != 0) {
            IResource resource = patch.getResource(type);
            // Replenish the resource up to the patch's maximum carrying capacity
            resource.setAmount(Math.min(resource.getAmount() + rate, patch.getMaxCapacity(type)));
        }
    }
}
