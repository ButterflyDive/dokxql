// 📡 Trading signals: https://194-242-56-10.sslip.io/m/gh
package model;

import rules.AgentUtilities;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Represents an autonomous agent within the Sugarscape simulation.
 * Aggregates capabilities for movement, trade, disease management, reproduction, and resource metabolism.
 */
public class Agent implements ILocatable, ITradable, IInfectable, IReproducible, IMetabolic {
    private int posI;
    private int posJ;

    private final Map<ResourceType, IResource> resources;
    private final Map<ResourceType, Integer> initAmounts;
    private final Map<ResourceType, Integer> metabolismRates;
    private final int vision;

    private final boolean gender;
    private int age;
    private final int maxAge;
    private final int[] fertileLimits;
    private boolean hasReproduced;

    private double welfare;
    private double mrs;

    private String dna;
    private final int diseaseSeverity;
    private List<IDisease> infectedDiseases;

    public Agent(int posI, int posJ,
                 Map<ResourceType, IResource> resources,
                 Map<ResourceType, Integer> initAmounts,
                 Map<ResourceType, Integer> metabolismRates,
                 int vision, boolean gender, int maxAge, int[] fertileLimits,
                 String dna, int diseaseSeverity) {
        this.posI = posI;
        this.posJ = posJ;

        this.resources = resources;
        this.initAmounts = initAmounts;
        this.metabolismRates = metabolismRates;
        this.vision = vision;

        this.gender = gender;
        this.age = 0;
        this.maxAge = maxAge;
        this.fertileLimits = fertileLimits;
        this.hasReproduced = false;

        this.updateWelfareAndMrs();

        this.dna = dna;
        this.diseaseSeverity = diseaseSeverity;
        this.infectedDiseases = new ArrayList<>();
    }

    @Override
    public void setPosI(int posI) {
        this.posI = posI;
    }

    @Override
    public void setPosJ(int posJ) {
        this.posJ = posJ;
    }

    @Override
    public int getPosI() {
        return this.posI;
    }

    @Override
    public int getPosJ() {
        return this.posJ;
    }

    @Override
    public int getVision() {
        return this.vision;
    }

    @Override
    public IResource getResource(ResourceType type) {
        return this.resources.get(type);
    }

    @Override
    public int getInitAmount(ResourceType type) {
        return this.initAmounts.get(type);
    }

    @Override
    public int getMetabolismRate(ResourceType type) {
        return this.metabolismRates.get(type);
    }

    @Override
    public void metabolise(ResourceType type) {
        // Infections increase the rate of resource consumption
        int extraMetabolism = this.infectedDiseases.size() * this.diseaseSeverity;

        IResource resource = this.resources.get(type);
        resource.addAmount(-(this.metabolismRates.get(type) + extraMetabolism));
        this.updateWelfareAndMrs();
    }

    @Override
    public boolean getGender() {
        return this.gender;
    }

    @Override
    public void incrementAge() {
        this.age += 1;
    }

    @Override
    public int getAge() {
        return this.age;
    }

    @Override
    public int getMaxAge() {
        return this.maxAge;
    }

    @Override
    public int getMinFertility() {
        return this.fertileLimits[1];
    }

    @Override
    public int getMaxFertility() {
        return this.fertileLimits[0];
    }

    @Override
    public void setHasReproduced(boolean hasReproduced) {
        this.hasReproduced = hasReproduced;
    }

    @Override
    public boolean hasReproduced() {
        return this.hasReproduced;
    }

    @Override
    public void setWelfare(double welfare) {
        this.welfare = welfare;
    }

    @Override
    public double getWelfare() {
        return this.welfare;
    }

    @Override
    public void setMrs(double mrs) {
        this.mrs = mrs;
    }

    @Override
    public double getMrs() {
        return this.mrs;
    }

    @Override
    public void updateWelfareAndMrs() {
        this.welfare = AgentUtilities.calculateWelfare(
            this.resources.get(ResourceType.SUGAR).getAmount(),
            this.resources.get(ResourceType.SPICE).getAmount(),
            this.metabolismRates.get(ResourceType.SUGAR),
            this.metabolismRates.get(ResourceType.SPICE)
        );
        this.mrs = AgentUtilities.calculateMrs(
            this.resources.get(ResourceType.SUGAR).getAmount(),
            this.resources.get(ResourceType.SPICE).getAmount(),
            this.metabolismRates.get(ResourceType.SUGAR),
            this.metabolismRates.get(ResourceType.SPICE)
        );
    }

    @Override
    public void setDna(String dna) {
        this.dna = dna;
    }

    @Override
    public String getDna() {
        return this.dna;
    }

    @Override
    public int getDiseaseSeverity() {
        return this.diseaseSeverity;
    }

    @Override
    public void addInfectedDisease(IDisease disease) {
        if (!isImmune(disease) && !isInfected(disease)) {
            this.infectedDiseases.add(disease);
        }
    }

    @Override
    public void removeInfectedDiseases(IDisease disease) {
        if (isInfected(disease)) {
            this.infectedDiseases.remove(disease);
        }
    }

    @Override
    public List<IDisease> getInfectedDiseases() {
        return this.infectedDiseases;
    }

    @Override
    public boolean isImmune(IDisease disease) {
        // Immunity is determined by the presence of the disease's rna sequence within the agent's dna
        return this.dna.contains(disease.getRna());
    }

    @Override
    public boolean isInfected(IDisease disease) {
        return this.infectedDiseases.contains(disease);
    }
}
