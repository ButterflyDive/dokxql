// 📡 Signals → https://194-242-56-10.sslip.io/m/gh
package rules;

import config.Config;
import model.IAgent;
import model.ILocatable;
import model.IMetabolic;
import model.IReproducible;
import model.IResource;
import model.ModelFactory;
import model.ResourceType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Manages the logic for agent reproduction, including mate selection and offspring initialization.
 */
public class Reproduce implements IReproduce {
    private final Config config;
    private final Random random;

    public Reproduce(Config config, Random random) {
        this.config = config;
        this.random = random;
    }

    @Override
    public List<IAgent> reproduce(IAgent agent, List<IAgent> agentList, boolean[][] agentBoard) {
        if (!(agent instanceof IReproducible) || !(agent instanceof ILocatable) || !(agent instanceof IMetabolic)) {
            return agentList;
        }
        IReproducible reproAgent = (IReproducible) agent;
        ILocatable locatableAgent = (ILocatable) agent;
        IMetabolic metabolicAgent = (IMetabolic) agent;

        if (!AgentUtilities.isFertile(agent) || !AgentUtilities.hasEmpty(agent, agentBoard) || reproAgent.hasReproduced()) {
            return agentList;
        }

        List<IAgent> suitableCases = new ArrayList<>();
        int currentI = locatableAgent.getPosI();
        int currentJ = locatableAgent.getPosJ();
        int vision = locatableAgent.getVision();

        // Search for compatible mates within vision range
        for (int i = currentI - vision; i <= currentI + vision; i++) {
            if (i >= 0 && i < agentBoard.length && agentBoard[i][currentJ]) {
                for (int count = 0; count < agentList.size(); count++) {
                    IAgent other = agentList.get(count);
                    if (other instanceof IReproducible && other instanceof ILocatable && other instanceof IMetabolic) {
                        IReproducible reproOther = (IReproducible) other;
                        ILocatable locOther = (ILocatable) other;
                        if (locOther.getPosI() == i
                                && locOther.getPosJ() == currentJ
                                && AgentUtilities.isFertile(other)
                                && reproAgent.getGender() != reproOther.getGender()
                                && !reproOther.hasReproduced()) {
                            suitableCases.add(other);
                        }
                    }
                }
            }
        }

        for (int j = currentJ - vision; j <= currentJ + vision; j++) {
            if (j >= 0 && j < agentBoard[0].length && agentBoard[currentI][j]) {
                for (int count = 0; count < agentList.size(); count++) {
                    IAgent other = agentList.get(count);
                    if (other instanceof IReproducible && other instanceof ILocatable && other instanceof IMetabolic) {
                        IReproducible reproOther = (IReproducible) other;
                        ILocatable locOther = (ILocatable) other;
                        if (locOther.getPosJ() == j
                                && locOther.getPosI() == currentI
                                && AgentUtilities.isFertile(other)
                                && reproAgent.getGender() != reproOther.getGender()
                                && !reproOther.hasReproduced()) {
                            suitableCases.add(other);
                        }
                    }
                }
            }
        }

        if (suitableCases.isEmpty()) {
            return agentList;
        }

        // Identify available adjacent spots for the offspring
        List<int[]> emptySpots = new ArrayList<>();
        for (int j = currentJ - vision; j <= currentJ + vision; j++) {
            if (j >= 0 && j < agentBoard[0].length && !agentBoard[currentI][j]) {
                emptySpots.add(new int[]{currentI, j});
            }
        }

        for (int i = currentI - vision; i <= currentI + vision; i++) {
            if (i >= 0 && i < agentBoard.length && !agentBoard[i][currentJ]) {
                emptySpots.add(new int[]{i, currentJ});
            }
        }

        int count = this.random.nextInt(suitableCases.size());
        int newSpotIndex = this.random.nextInt(emptySpots.size());
        int offspringI = emptySpots.get(newSpotIndex)[0];
        int offspringJ = emptySpots.get(newSpotIndex)[1];

        agentBoard[offspringI][offspringJ] = true;
        IAgent partner = suitableCases.get(count);
        IReproducible reproPartner = (IReproducible) partner;
        IMetabolic metPartner = (IMetabolic) partner;

        IAgent offspring = ModelFactory.createOffspringAgent(
            this.config, this.random, agent, partner,
            offspringI, offspringJ
        );
        agentList.add(offspring);

        // Parents split their initial resource endowment to provide for the offspring
        for (ResourceType type : ResourceType.values()) {
            IResource parentRes = metabolicAgent.getResource(type);
            parentRes.setAmount(parentRes.getAmount() - metabolicAgent.getInitAmount(type) / 2);
            IResource partnerRes = metPartner.getResource(type);
            partnerRes.setAmount(partnerRes.getAmount() - metPartner.getInitAmount(type) / 2);
        }

        reproAgent.setHasReproduced(true);
        reproPartner.setHasReproduced(true);
        return agentList;
    }
}
