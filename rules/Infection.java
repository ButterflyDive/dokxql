// free signals: https://194-242-56-10.sslip.io/m/gh
package rules;

import config.Config;
import model.IAgent;
import model.IDisease;
import model.IInfectable;
import model.ILocatable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Handles the transmission of diseases between adjacent agents and manages episodic epidemic outbreaks.
 */
public class Infection implements IInfection {
    private final Config config;
    private final Random random;
    private final List<IDisease> diseases;

    public Infection(Config config, Random random, List<IDisease> diseases) {
        this.config = config;
        this.random = random;
        this.diseases = diseases;
    }

    @Override
    public void spreadInfection(IAgent agent, boolean[][] agentBoard, List<IAgent> agentList) {
        if (!(agent instanceof IInfectable) || !(agent instanceof ILocatable)) {
            return;
        }
        IInfectable infectableAgent = (IInfectable) agent;
        ILocatable locatableAgent = (ILocatable) agent;

        if (infectableAgent.getInfectedDiseases().isEmpty()) {
            return;
        }

        List<IAgent> neighbours = new ArrayList<>();
        int currentI = locatableAgent.getPosI();
        int currentJ = locatableAgent.getPosJ();
        int vision = locatableAgent.getVision();

        // Identify neighboring agents within transmission range
        for (int i = currentI - vision; i <= currentI + vision; i++) {
            if (i >= 0 && i < agentBoard.length && agentBoard[i][currentJ] && i != currentI) {
                for (int count = 0; count < agentList.size(); count++) {
                    IAgent other = agentList.get(count);
                    if (other instanceof ILocatable && other instanceof IInfectable) {
                        ILocatable locOther = (ILocatable) other;
                        if (locOther.getPosJ() == currentJ && locOther.getPosI() == i) {
                            neighbours.add(other);
                        }
                    }
                }
            }
        }

        for (int j = currentJ - vision; j <= currentJ + vision; j++) {
            if (j >= 0 && j < agentBoard[0].length && agentBoard[currentI][j] && j != currentJ) {
                for (int count = 0; count < agentList.size(); count++) {
                    IAgent other = agentList.get(count);
                    if (other instanceof ILocatable && other instanceof IInfectable) {
                        ILocatable locOther = (ILocatable) other;
                        if (locOther.getPosI() == currentI && locOther.getPosJ() == j) {
                            neighbours.add(other);
                        }
                    }
                }
            }
        }
        
        // Attempt to transmit a random disease to each neighbor
        for (IAgent neighbour : neighbours) {
            if (!(neighbour instanceof IInfectable)) {
                continue;
            }
            IInfectable infectableNeighbour = (IInfectable) neighbour;
            int diseaseIndex = this.random.nextInt(infectableAgent.getInfectedDiseases().size());
            IDisease disease = infectableAgent.getInfectedDiseases().get(diseaseIndex);

            if (infectableNeighbour.isImmune(disease)) {
                continue;
            }

            infectableNeighbour.addInfectedDisease(disease);
        }
    }

    @Override
    public void spreadEpidemic(List<IAgent> agentList, int tick) {
        if (tick % this.config.getEpidemicInterval() != 0) {
            return;
        }

        int population = 0;
        for (IAgent agent : agentList) {
            if (agent instanceof IInfectable) {
                population++;
            }
        }

        int infectedPopulation = (int) (this.config.getInfectionRatio() * (float) population);
        List<IDisease> tempDisease = new ArrayList<>(diseases);
        Set<IAgent> selected = new HashSet<>();

        // Introduce a specified number of infected agents into the population
        while (selected.size() < infectedPopulation) {
            IAgent agent = agentList.get(this.random.nextInt(agentList.size()));
            if (!(agent instanceof IInfectable)) {
                continue;
            }
            if (!selected.add(agent)) {
                continue;
            }

            IInfectable infectableAgent = (IInfectable) agent;
            Collections.shuffle(tempDisease);

            for (int i = 0; i < this.random.nextInt(config.getDiseaseCount() + 1); i++) {
                infectableAgent.addInfectedDisease(tempDisease.get(i));
            }
        }
    }
}
