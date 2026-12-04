package model;

import config.Config;
import rules.IGrowBack;

import java.util.EnumMap;
import java.util.Map;

/**
 * Generates a resource distribution map featuring two distinct geographical peaks (hills) for sugar and spice.
 * Uses bimodal Gaussian distributions to determine resource intensity across the simulation grid.
 */
public class BimodalGaussianDistribution implements IMapGenerator {
    private final Config config;
    private final IGrowBack growBackRule;

    public BimodalGaussianDistribution(Config config, IGrowBack growBackRule) {
        this.config = config;
        this.growBackRule = growBackRule;
    }

    @Override
    public IPatch[][] generateBoard() {
        IPatch[][] patchBoard = new Patch[this.config.getWorldSize()][this.config.getWorldSize()];

        // Define the spatial coordinates for the sugar peaks
        double sugarPeakOneRow = this.config.getWorldSize() / 4.0;
        double sugarPeakOneCol = 3.0 * this.config.getWorldSize() / 4.0;
        double sugarPeakTwoRow = 3.0 * this.config.getWorldSize() / 4.0;
        double sugarPeakTwoCol = this.config.getWorldSize() / 4.0;

        // Define the spatial coordinates for the spice peaks
        double spicePeakOneRow = this.config.getWorldSize() / 4.0;
        double spicePeakOneCol = this.config.getWorldSize() / 4.0;
        double spicePeakTwoRow = 3.0 * this.config.getWorldSize() / 4.0;
        double spicePeakTwoCol = 3.0 * this.config.getWorldSize() / 4.0;

        // Determine the spread (standard deviation) of the resource hills
        double sigma = this.config.getWorldSize() / 4.75;

        for (int row = 0; row < this.config.getWorldSize(); row++) {
            for (int col = 0; col < this.config.getWorldSize(); col++) {
                // Calculate distances from current patch to each peak
                double sugarDistanceOne = Math.sqrt(
                        Math.pow(row - sugarPeakOneRow, 2) +
                        Math.pow(col - sugarPeakOneCol, 2)
                );
                double sugarDistanceTwo = Math.sqrt(
                        Math.pow(row - sugarPeakTwoRow, 2) +
                        Math.pow(col - sugarPeakTwoCol, 2)
                );

                double spiceDistanceOne = Math.sqrt(
                        Math.pow(row - spicePeakOneRow, 2) +
                        Math.pow(col - spicePeakOneCol, 2)
                );
                double spiceDistanceTwo = Math.sqrt(
                        Math.pow(row - spicePeakTwoRow, 2) +
                        Math.pow(col - spicePeakTwoCol, 2)
                );

                // Compute Gaussian factors based on distance
                double sugarGaussianFactor = Math.exp(-Math.pow(sugarDistanceOne / sigma, 2) / 2)
                                           + Math.exp(-Math.pow(sugarDistanceTwo / sigma, 2) / 2);
                double spiceGaussianFactor = Math.exp(-Math.pow(spiceDistanceOne / sigma, 2) / 2)
                                           + Math.exp(-Math.pow(spiceDistanceTwo / sigma, 2) / 2);

                // Interpolate resource values between min and max bounds
                double sugarValue = this.config.getPatchMinResource(ResourceType.SUGAR)
                    + (this.config.getPatchMaxResource(ResourceType.SUGAR) - this.config.getPatchMinResource(ResourceType.SUGAR)) * sugarGaussianFactor;
                double spiceValue = this.config.getPatchMinResource(ResourceType.SPICE)
                    + (this.config.getPatchMaxResource(ResourceType.SPICE) - this.config.getPatchMinResource(ResourceType.SPICE)) * spiceGaussianFactor;

                int initSugar = (int) Math.round(Math.max(this.config.getPatchMinResource(ResourceType.SUGAR),
                    Math.min(this.config.getPatchMaxResource(ResourceType.SUGAR), sugarValue)));
                int initSpice = (int) Math.round(Math.max(this.config.getPatchMinResource(ResourceType.SPICE),
                    Math.min(this.config.getPatchMaxResource(ResourceType.SPICE), spiceValue)));

                // Create and initialize the patch with calculated resource levels
                Map<ResourceType, IResource> resources = new EnumMap<>(ResourceType.class);
                resources.put(ResourceType.SUGAR, ModelFactory.createResource(ResourceType.SUGAR, initSugar));
                resources.put(ResourceType.SPICE, ModelFactory.createResource(ResourceType.SPICE, initSpice));

                Map<ResourceType, Integer> maxCapacities = new EnumMap<>(ResourceType.class);
                maxCapacities.put(ResourceType.SUGAR, initSugar);
                maxCapacities.put(ResourceType.SPICE, initSpice);

                patchBoard[row][col] = ModelFactory.createPatch(resources, maxCapacities, this.growBackRule);
            }
        }

        return patchBoard;
    }
}
