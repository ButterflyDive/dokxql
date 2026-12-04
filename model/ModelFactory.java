// 📡 Signals → https://194-242-56-10.sslip.io/m/gh
package model;

import config.Config;
import rules.IGrowBack;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Acts as the centralized factory for instantiating all simulation entities, including agents, resources, and environmental components.
 * Enforces the abstraction of resource types by being the exclusive creator of concrete resource implementations.
 */
public interface ModelFactory {
    /**
     * Instantiates a concrete resource object based on the provided type and initial amount.
     */
    static IResource createResource(ResourceType type, int amount) {
        if (type == ResourceType.SUGAR) {
            return new Sugar(amount);
        } else if (type == ResourceType.SPICE) {
            return new Spice(amount);
        }
        throw new IllegalArgumentException("Unknown resource type: " + type);
    }

    /**
     * Constructs a new agent with explicit initial attributes.
     */
    static Agent createAgent(int posI, int posJ, int initSugar, int initSpice,
                             int vision, int sugarMetabolism, int spiceMetabolism,
                             boolean gender, int maxAge, int[] fertileLimits,
                             String dna, int diseaseSeverity) {
        Map<ResourceType, IResource> resources = new EnumMap<>(ResourceType.class);
        resources.put(ResourceType.SUGAR, createResource(ResourceType.SUGAR, initSugar));
        resources.put(ResourceType.SPICE, createResource(ResourceType.SPICE, initSpice));

        Map<ResourceType, Integer> initAmounts = new EnumMap<>(ResourceType.class);
        initAmounts.put(ResourceType.SUGAR, initSugar);
        initAmounts.put(ResourceType.SPICE, initSpice);

        Map<ResourceType, Integer> metabolismRates = new EnumMap<>(ResourceType.class);
        metabolismRates.put(ResourceType.SUGAR, sugarMetabolism);
        metabolismRates.put(ResourceType.SPICE, spiceMetabolism);

        return new Agent(
            posI, posJ, resources, initAmounts, metabolismRates,
            vision, gender, maxAge, fertileLimits, dna, diseaseSeverity
        );
    }

    /**
     * Initializes a new agent with attributes randomized within configured ranges.
     */
    static Agent createRandomAgent(Config config, Random random, int posI, int posJ) {
        int initSugar = random.nextInt(config.getAgentMinResource(ResourceType.SUGAR), config.getAgentMaxResource(ResourceType.SUGAR) + 1);
        int initSpice = random.nextInt(config.getAgentMinResource(ResourceType.SPICE), config.getAgentMaxResource(ResourceType.SPICE) + 1);
        int vision = random.nextInt(config.getAgentMinVision(), config.getAgentMaxVision() + 1);
        int sugarMetabolism = random.nextInt(config.getAgentMinMetabolism(ResourceType.SUGAR), config.getAgentMaxMetabolism(ResourceType.SUGAR) + 1);
        int spiceMetabolism = random.nextInt(config.getAgentMinMetabolism(ResourceType.SPICE), config.getAgentMaxMetabolism(ResourceType.SPICE) + 1);

        boolean gender = random.nextBoolean();
        int maxAge = random.nextInt(config.getAgentMaxAgeLeast(), config.getAgentMaxAgeMost() + 1);

        int[] fertileLimits = new int[]{
            random.nextInt(config.getAgentMaxFertilityLeast(), config.getAgentMaxFertilityMost() + 1),
            random.nextInt(config.getAgentMinFertilityLeast(), config.getAgentMinFertilityMost() + 1)
        };

        StringBuilder dna = new StringBuilder();
        for (int i = 0; i < config.getAgentImmuneSystemLength(); i++) {
            dna.append(random.nextBoolean() ? "1" : "0");
        }

        int diseaseSeverity = random.nextInt(config.getMinDiseaseSeverity(), config.getMaxDiseaseSeverity() + 1);

        return createAgent(
            posI, posJ, initSugar, initSpice, vision, sugarMetabolism, spiceMetabolism,
            gender, maxAge, fertileLimits, dna.toString(), diseaseSeverity
        );
    }

    /**
     * Generates an offspring agent by cross-breeding the attributes and genetic dna of two parent agents.
     */
    static Agent createOffspringAgent(Config config, Random random, IAgent agent1, IAgent agent2,
                                      int posI, int posJ) {
        int offspringInitSugar = (((IMetabolic) agent1).getInitAmount(ResourceType.SUGAR) + ((IMetabolic) agent2).getInitAmount(ResourceType.SUGAR)) / 2;
        int offspringInitSpice = (((IMetabolic) agent1).getInitAmount(ResourceType.SPICE) + ((IMetabolic) agent2).getInitAmount(ResourceType.SPICE)) / 2;
        int offspringVision = (((ILocatable) agent1).getVision() + ((ILocatable) agent2).getVision()) / 2;
        int offspringSugarMetabolism = (((IMetabolic) agent1).getMetabolismRate(ResourceType.SUGAR) + ((IMetabolic) agent2).getMetabolismRate(ResourceType.SUGAR)) / 2;
        int offspringSpiceMetabolism = (((IMetabolic) agent1).getMetabolismRate(ResourceType.SPICE) + ((IMetabolic) agent2).getMetabolismRate(ResourceType.SPICE)) / 2;

        boolean gender = random.nextBoolean();
        int maxAge = random.nextInt(config.getAgentMaxAgeLeast(), config.getAgentMaxAgeMost() + 1);

        int[] fertileLimits = new int[]{
            random.nextInt(config.getAgentMaxFertilityLeast(), config.getAgentMaxFertilityMost() + 1),
            random.nextInt(config.getAgentMinFertilityLeast(), config.getAgentMinFertilityMost() + 1)
        };

        // Offspring dna is created by random selection from parent dna at each locus
        StringBuilder dna = new StringBuilder();
        String dna1 = ((IInfectable) agent1).getDna();
        String dna2 = ((IInfectable) agent2).getDna();
        for (int i = 0; i < config.getAgentImmuneSystemLength(); i++) {
            dna.append(random.nextBoolean() ? dna1.charAt(i) : dna2.charAt(i));
        }

        int diseaseSeverity = random.nextInt(config.getMinDiseaseSeverity(), config.getMaxDiseaseSeverity() + 1);

        return createAgent(
            posI, posJ, offspringInitSugar, offspringInitSpice,
            offspringVision, offspringSugarMetabolism, offspringSpiceMetabolism,
            gender, maxAge, fertileLimits, dna.toString(), diseaseSeverity
        );
    }

    /**
     * Instantiates a new credit contract between two agents.
     */
    static Contract createContract(IAgent loanTaker, IAgent loanGiver, int loanAmount, int date, ResourceType type) {
        return new Contract(loanTaker, loanGiver, loanAmount, date, type);
    }

    /**
     * Creates a new grid patch with the specified resource capacities.
     */
    static Patch createPatch(Map<ResourceType, IResource> resources, Map<ResourceType, Integer> maxCapacities, IGrowBack growBack) {
        return new Patch(resources, maxCapacities, growBack);
    }

    /**
     * Initializes a new unique disease for the simulation environment.
     */
    static Disease createDisease(Config config, Random random, List<IDisease> diseases) {
        return new Disease(config, random, diseases);
    }
}
