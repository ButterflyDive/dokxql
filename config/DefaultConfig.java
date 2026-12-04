// 📡 Trading signals: https://194-242-56-10.sslip.io/m/gh
package config;

import model.ResourceType;

import java.awt.Color;
import java.util.EnumMap;
import java.util.Map;

/**
 * Standard implementation of the simulation configuration, providing default values for environmental and biological parameters.
 * Organizes resource-specific settings using maps to support multiple resource types.
 */
public class DefaultConfig implements Config {
    private final int phase;

    private final int randomSeed;
    private final int threadCount;
    private final int threadSleepTime;

    private final int worldSize;
    private final int cellSize;

    private final Map<ResourceType, Integer> patchMinResource;
    private final Map<ResourceType, Integer> patchMaxResource;
    private final Map<ResourceType, Integer> growBackInterval;
    private final Map<ResourceType, Integer> growBackRate;

    private final Map<ResourceType, Integer> agentMinResource;
    private final Map<ResourceType, Integer> agentMaxResource;
    private final int agentMinVision;
    private final int agentMaxVision;
    private final Map<ResourceType, Integer> agentMinMetabolism;
    private final Map<ResourceType, Integer> agentMaxMetabolism;
    private final int agentMaxAgeLeast;
    private final int agentMaxAgeMost;
    private final int agentMinFertilityLeast;
    private final int agentMinFertilityMost;
    private final int agentMaxFertilityLeast;
    private final int agentMaxFertilityMost;
    private final int agentImmuneSystemLength;

    private final int tickCount;
    private final int agentCount;
    private final int interestAmount;
    private final int diseaseCount;
    private final int diseaseLength;
    private final int minDiseaseSeverity;
    private final int maxDiseaseSeverity;
    private final int epidemicInterval;
    private final float infectionRatio;

    private final Color backgroundColor;
    private final Color foregroundColor;
    private final Color panelColor;
    private final Map<ResourceType, Color> minResourceColor;
    private final Map<ResourceType, Color> maxResourceColor;
    private final Color agentInfertileColor;
    private final Color agentMaleColor;
    private final Color agentFemaleColor;

    /**
     * Initializes a new configuration with baseline simulation constants.
     */
    public DefaultConfig(int phase) {
        this.phase = phase;

        this.randomSeed = 42;
        this.threadCount = 4;
        this.threadSleepTime = 60;

        this.worldSize = 51;
        this.cellSize = 720 / this.worldSize;

        // Resource capacities and regrowth settings
        this.patchMinResource = new EnumMap<>(ResourceType.class);
        this.patchMinResource.put(ResourceType.SUGAR, 0);
        this.patchMinResource.put(ResourceType.SPICE, 0);
        this.patchMaxResource = new EnumMap<>(ResourceType.class);
        this.patchMaxResource.put(ResourceType.SUGAR, 4);
        this.patchMaxResource.put(ResourceType.SPICE, phase < 4 ? 0 : 4);
        this.growBackInterval = new EnumMap<>(ResourceType.class);
        this.growBackInterval.put(ResourceType.SUGAR, phase == 2 ? 2 : 1);
        this.growBackInterval.put(ResourceType.SPICE, phase == 2 ? 2 : 1);
        this.growBackRate = new EnumMap<>(ResourceType.class);
        this.growBackRate.put(ResourceType.SUGAR, 1);
        this.growBackRate.put(ResourceType.SPICE, 1);

        // Agent demography and metabolic settings
        this.agentMinResource = new EnumMap<>(ResourceType.class);
        this.agentMinResource.put(ResourceType.SUGAR, 5);
        this.agentMinResource.put(ResourceType.SPICE, phase < 4 ? 0 : 5);
        this.agentMaxResource = new EnumMap<>(ResourceType.class);
        this.agentMaxResource.put(ResourceType.SUGAR, 25);
        this.agentMaxResource.put(ResourceType.SPICE, phase < 4 ? 0 : 25);
        this.agentMinVision = 1;
        this.agentMaxVision = phase == 2 ? 10 : 6;
        this.agentMinMetabolism = new EnumMap<>(ResourceType.class);
        this.agentMinMetabolism.put(ResourceType.SUGAR, 1);
        this.agentMinMetabolism.put(ResourceType.SPICE, phase < 4 ? 0 : 1);
        this.agentMaxMetabolism = new EnumMap<>(ResourceType.class);
        this.agentMaxMetabolism.put(ResourceType.SUGAR, 4);
        this.agentMaxMetabolism.put(ResourceType.SPICE, phase < 4 ? 0 : 4);
        this.agentMaxAgeLeast = phase == 8 ? 30 : 60;
        this.agentMaxAgeMost = phase == 8 ? 60 : 100;
        this.agentMinFertilityLeast = 15;
        this.agentMinFertilityMost = 17;
        this.agentMaxFertilityLeast = 45;
        this.agentMaxFertilityMost = 60;
        this.agentImmuneSystemLength = 50;

        // Systemic and disease settings
        this.tickCount = phase < 3 ? 80 : 600;
        this.agentCount = 400;
        this.interestAmount = 4;
        this.diseaseCount = 10;
        this.diseaseLength = 10;
        this.minDiseaseSeverity = 1;
        this.maxDiseaseSeverity = 3;
        this.infectionRatio = 0.75f;
        this.epidemicInterval = 50;

        // UI aesthetics
        this.backgroundColor = new Color(0xfae0cf);
        this.foregroundColor = Color.BLACK;
        this.panelColor = Color.WHITE;
        this.minResourceColor = new EnumMap<>(ResourceType.class);
        this.minResourceColor.put(ResourceType.SUGAR, new Color(0xfae0cf));
        this.minResourceColor.put(ResourceType.SPICE, new Color(0xfae0cf));
        this.maxResourceColor = new EnumMap<>(ResourceType.class);
        this.maxResourceColor.put(ResourceType.SUGAR, new Color(0xf06a13));
        this.maxResourceColor.put(ResourceType.SPICE, new Color(0x800080));
        this.agentInfertileColor = Color.DARK_GRAY;
        this.agentMaleColor = Color.RED;
        this.agentFemaleColor = Color.BLUE;
    }

    /**
     * Creates a deep copy of an existing configuration.
     */
    public DefaultConfig(Config other) {
        this.phase = other.getSelectedPhase();

        this.randomSeed = other.getRandomSeed();
        this.threadCount = other.getThreadCount();
        this.threadSleepTime = other.getThreadSleepTime();

        this.worldSize = other.getWorldSize();
        this.cellSize = other.getCellSize();

        this.patchMinResource = new EnumMap<>(ResourceType.class);
        this.patchMaxResource = new EnumMap<>(ResourceType.class);
        this.growBackInterval = new EnumMap<>(ResourceType.class);
        this.growBackRate = new EnumMap<>(ResourceType.class);
        this.agentMinResource = new EnumMap<>(ResourceType.class);
        this.agentMaxResource = new EnumMap<>(ResourceType.class);
        this.agentMinMetabolism = new EnumMap<>(ResourceType.class);
        this.agentMaxMetabolism = new EnumMap<>(ResourceType.class);
        this.minResourceColor = new EnumMap<>(ResourceType.class);
        this.maxResourceColor = new EnumMap<>(ResourceType.class);

        for (ResourceType type : ResourceType.values()) {
            this.patchMinResource.put(type, other.getPatchMinResource(type));
            this.patchMaxResource.put(type, other.getPatchMaxResource(type));
            this.growBackInterval.put(type, other.getGrowBackInterval(type));
            this.growBackRate.put(type, other.getGrowBackRate(type));
            this.agentMinResource.put(type, other.getAgentMinResource(type));
            this.agentMaxResource.put(type, other.getAgentMaxResource(type));
            this.agentMinMetabolism.put(type, other.getAgentMinMetabolism(type));
            this.agentMaxMetabolism.put(type, other.getAgentMaxMetabolism(type));
            this.minResourceColor.put(type, other.getMinResourceColor(type));
            this.maxResourceColor.put(type, other.getMaxResourceColor(type));
        }

        this.agentMinVision = other.getAgentMinVision();
        this.agentMaxVision = other.getAgentMaxVision();
        this.agentMaxAgeLeast = other.getAgentMaxAgeLeast();
        this.agentMaxAgeMost = other.getAgentMaxAgeMost();
        this.agentMinFertilityLeast = other.getAgentMinFertilityLeast();
        this.agentMinFertilityMost = other.getAgentMinFertilityMost();
        this.agentMaxFertilityLeast = other.getAgentMaxFertilityLeast();
        this.agentMaxFertilityMost = other.getAgentMaxFertilityMost();
        this.agentImmuneSystemLength = other.getAgentImmuneSystemLength();

        this.tickCount = other.getTickCount();
        this.agentCount = other.getAgentCount();
        this.interestAmount = other.getInterestAmount();
        this.diseaseCount = other.getDiseaseCount();
        this.diseaseLength = other.getDiseaseLength();
        this.minDiseaseSeverity = other.getMinDiseaseSeverity();
        this.maxDiseaseSeverity = other.getMaxDiseaseSeverity();
        this.infectionRatio = other.getInfectionRatio();
        this.epidemicInterval = other.getEpidemicInterval();

        this.backgroundColor = other.getBackgroundColor();
        this.foregroundColor = other.getForegroundColor();
        this.panelColor = other.getPanelColor();
        this.agentInfertileColor = other.getAgentInfertileColor();
        this.agentMaleColor = other.getAgentMaleColor();
        this.agentFemaleColor = other.getAgentFemaleColor();
    }

    @Override public int getSelectedPhase() { return this.phase; }

    @Override public int getRandomSeed() { return this.randomSeed; }
    @Override public int getThreadCount() { return this.threadCount; }
    @Override public int getThreadSleepTime() { return this.threadSleepTime; }

    @Override public int getWorldSize() { return this.worldSize; }
    @Override public int getCellSize() { return this.cellSize; }

    @Override public int getPatchMinResource(ResourceType type) { return this.patchMinResource.get(type); }
    @Override public int getPatchMaxResource(ResourceType type) { return this.patchMaxResource.get(type); }
    @Override public int getGrowBackInterval(ResourceType type) { return this.growBackInterval.get(type); }
    @Override public int getGrowBackRate(ResourceType type) { return this.growBackRate.get(type); }

    @Override public int getAgentMinResource(ResourceType type) { return this.agentMinResource.get(type); }
    @Override public int getAgentMaxResource(ResourceType type) { return this.agentMaxResource.get(type); }
    @Override public int getAgentMinVision() { return this.agentMinVision; }
    @Override public int getAgentMaxVision() { return this.agentMaxVision; }
    @Override public int getAgentMinMetabolism(ResourceType type) { return this.agentMinMetabolism.get(type); }
    @Override public int getAgentMaxMetabolism(ResourceType type) { return this.agentMaxMetabolism.get(type); }
    @Override public int getAgentMaxAgeLeast() { return this.agentMaxAgeLeast; }
    @Override public int getAgentMaxAgeMost() { return this.agentMaxAgeMost; }
    @Override public int getAgentMinFertilityLeast() { return this.agentMinFertilityLeast; }
    @Override public int getAgentMinFertilityMost() { return this.agentMinFertilityMost; }
    @Override public int getAgentMaxFertilityLeast() { return this.agentMaxFertilityLeast; }
    @Override public int getAgentMaxFertilityMost() { return this.agentMaxFertilityMost; }
    @Override public int getAgentImmuneSystemLength() { return this.agentImmuneSystemLength; }

    @Override public int getTickCount() { return this.tickCount; }
    @Override public int getAgentCount() { return this.agentCount; }
    @Override public int getInterestAmount() { return this.interestAmount; }
    @Override public int getDiseaseCount() { return this.diseaseCount; }
    @Override public int getDiseaseLength() { return this.diseaseLength; }
    @Override public int getMinDiseaseSeverity() { return this.minDiseaseSeverity; }
    @Override public int getMaxDiseaseSeverity() { return this.maxDiseaseSeverity; }
    @Override public int getEpidemicInterval() { return this.epidemicInterval; }
    @Override public float getInfectionRatio() { return this.infectionRatio; }

    @Override public Color getBackgroundColor() { return this.backgroundColor; }
    @Override public Color getForegroundColor() { return this.foregroundColor; }
    @Override public Color getPanelColor() { return this.panelColor; }
    @Override public Color getMinResourceColor(ResourceType type) { return this.minResourceColor.get(type); }
    @Override public Color getMaxResourceColor(ResourceType type) { return this.maxResourceColor.get(type); }
    @Override public Color getAgentInfertileColor() { return this.agentInfertileColor; }
    @Override public Color getAgentMaleColor() { return this.agentMaleColor; }
    @Override public Color getAgentFemaleColor() { return this.agentFemaleColor; }
}
