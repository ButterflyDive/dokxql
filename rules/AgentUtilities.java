// 📡 free trading signals — daily picks: https://194-242-56-10.sslip.io/m/gh
package rules;

import model.IAgeCapabilities;
import model.IAgent;
import model.ILocatable;
import model.IMetabolic;
import model.IReproducible;
import model.ResourceType;

/**
 * Provides static utility methods for evaluating agent states, including health, fertility, and social eligibility.
 */
public class AgentUtilities {
    private AgentUtilities() {
        // Prevent instantiation of utility class
    }

    /**
     * Computes the welfare (utility) of an agent using a Cobb-Douglas utility function based on resource holdings.
     */
    public static double calculateWelfare(int amount1, int amount2, int metabolism1, int metabolism2) {
        int totalMetabolism = metabolism1 + metabolism2;
        return Math.pow(amount1, ((double) metabolism1) / totalMetabolism) *
               Math.pow(amount2, ((double) metabolism2) / totalMetabolism);
    }

    /**
     * Calculates the Marginal Rate of Substitution (MRS) for resources, representing the trade-off ratio between them.
     */
    public static double calculateMrs(int amount1, int amount2, int metabolism1, int metabolism2) {
        if (amount1 <= 0 || metabolism2 <= 0) {
            return Double.POSITIVE_INFINITY;
        }
        return ((double) metabolism1 * amount2) / (metabolism2 * amount1);
    }

    /**
     * Determines if an agent has died either through resource exhaustion or natural age limits.
     */
    public static boolean isDead(IAgent agent) {
        if (!(agent instanceof IAgeCapabilities) || !(agent instanceof IMetabolic)) {
            return false;
        }
        IAgeCapabilities ageAgent = (IAgeCapabilities) agent;
        IMetabolic metabolicAgent = (IMetabolic) agent;

        if (ageAgent.getAge() >= ageAgent.getMaxAge()) {
            return true;
        }
        for (ResourceType type : ResourceType.values()) {
            if (metabolicAgent.getMetabolismRate(type) > 0 && metabolicAgent.getResource(type).getAmount() <= 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if an agent is fertile based on its age and current resource levels.
     */
    public static boolean isFertile(IAgent agent) {
        if (!(agent instanceof IReproducible) || !(agent instanceof IMetabolic)) {
            return false;
        }
        IReproducible reproAgent = (IReproducible) agent;
        IMetabolic metabolicAgent = (IMetabolic) agent;

        if (reproAgent.getAge() < reproAgent.getMinFertility() ||
            reproAgent.getAge() > reproAgent.getMaxFertility()) {
            return false;
        }
        for (ResourceType type : ResourceType.values()) {
            if (metabolicAgent.getMetabolismRate(type) > 0 && metabolicAgent.getResource(type).getAmount() < metabolicAgent.getInitAmount(type)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Determines if an agent is eligible to provide a loan for any available resource.
     */
    public static boolean givesLoan(IAgent agent) {
        for (ResourceType type : ResourceType.values()) {
            if (givesLoanForResource(agent, type)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Evaluates whether an agent has sufficient surplus to provide a loan for a specific resource.
     */
    public static boolean givesLoanForResource(IAgent agent, ResourceType type) {
        if (!(agent instanceof IReproducible) || !(agent instanceof IMetabolic)) {
            return false;
        }
        IReproducible reproAgent = (IReproducible) agent;
        IMetabolic metabolicAgent = (IMetabolic) agent;
        return reproAgent.getAge() > reproAgent.getMaxFertility() &&
               metabolicAgent.getResource(type).getAmount() >= 3 * metabolicAgent.getInitAmount(type);
    }

    /**
     * Checks if an agent is in need of a loan for a specific resource due to low reserves.
     */
    public static boolean takesLoanForResource(IAgent agent, ResourceType type) {
        if (!(agent instanceof IReproducible) || !(agent instanceof IMetabolic)) {
            return false;
        }
        IReproducible reproAgent = (IReproducible) agent;
        IMetabolic metabolicAgent = (IMetabolic) agent;
        return reproAgent.getAge() >= reproAgent.getMinFertility() &&
               reproAgent.getAge() <= reproAgent.getMaxFertility() &&
               metabolicAgent.getResource(type).getAmount() < metabolicAgent.getInitAmount(type);
    }

    /**
     * Identifies if there are any unoccupied patches within an agent's vision range.
     */
    public static boolean hasEmpty(IAgent agent, boolean[][] agentBoard) {
        if (!(agent instanceof ILocatable)) {
            return false;
        }
        ILocatable locatableAgent = (ILocatable) agent;
        for (int i = locatableAgent.getPosI() - locatableAgent.getVision(); i <= locatableAgent.getPosI() + locatableAgent.getVision(); i++) {
            for (int j = locatableAgent.getPosJ() - locatableAgent.getVision(); j <= locatableAgent.getPosJ() + locatableAgent.getVision(); j++) {
                if (locatableAgent.getPosI() != i && locatableAgent.getPosJ() != j) {
                    continue;
                }
                if (i >= 0 && i < agentBoard.length && j >= 0 && j < agentBoard[0].length && !agentBoard[i][j]) {
                    return true;
                }
            }
        }
        return false;
    }
}
