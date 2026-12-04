// 📡 Signals → https://194-242-56-10.sslip.io/m/gh
package rules;

import model.IAgent;
import model.ILocatable;
import model.IMetabolic;
import model.IPatch;
import model.ITradable;
import model.ResourceType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Executes agent movement logic, prioritizing destinations that maximize welfare while minimizing travel distance.
 */
public class Migration implements IMigration {
    private final Random random;

    public Migration(Random random) {
        this.random = random;
    }

    @Override
    public void migrate(IAgent agent, IPatch[][] patchBoard, boolean[][] agentBoard) {
        if (!(agent instanceof ILocatable) || !(agent instanceof IMetabolic) || !(agent instanceof ITradable)) {
            return;
        }
        ILocatable locatableAgent = (ILocatable) agent;
        IMetabolic metabolicAgent = (IMetabolic) agent;
        ITradable tradableAgent = (ITradable) agent;

        int currentI = locatableAgent.getPosI();
        int currentJ = locatableAgent.getPosJ();

        // Establish the baseline welfare at the current location
        double bestWelfare = AgentUtilities.calculateWelfare(
            patchBoard[currentI][currentJ].getResource(ResourceType.SUGAR).getAmount() + metabolicAgent.getResource(ResourceType.SUGAR).getAmount(),
            patchBoard[currentI][currentJ].getResource(ResourceType.SPICE).getAmount() + metabolicAgent.getResource(ResourceType.SPICE).getAmount(),
            metabolicAgent.getMetabolismRate(ResourceType.SUGAR),
            metabolicAgent.getMetabolismRate(ResourceType.SPICE)
        );
        int bestDist = 0;

        List<int[]> bestCandidates = new ArrayList<>();
        bestCandidates.add(new int[]{currentI, currentJ});

        // Evaluate vertical move candidates within vision range
        for (int i = currentI - locatableAgent.getVision(); i <= currentI + locatableAgent.getVision(); i++) {
            if (i >= 0 && i < patchBoard.length && i != currentI && !agentBoard[i][currentJ]) {
                double welfare = AgentUtilities.calculateWelfare(
                    patchBoard[i][currentJ].getResource(ResourceType.SUGAR).getAmount() + metabolicAgent.getResource(ResourceType.SUGAR).getAmount(),
                    patchBoard[i][currentJ].getResource(ResourceType.SPICE).getAmount() + metabolicAgent.getResource(ResourceType.SPICE).getAmount(),
                    metabolicAgent.getMetabolismRate(ResourceType.SUGAR),
                    metabolicAgent.getMetabolismRate(ResourceType.SPICE)
                );
                int dist = Math.abs(i - currentI);

                double diff = welfare - bestWelfare;
                if (diff > 1e-12) {
                    bestWelfare = welfare;
                    bestDist = dist;
                    bestCandidates.clear();
                    bestCandidates.add(new int[]{i, currentJ});
                } else if (Math.abs(diff) <= 1e-12) {
                    if (dist < bestDist) {
                        bestDist = dist;
                        bestCandidates.clear();
                        bestCandidates.add(new int[]{i, currentJ});
                    } else if (dist == bestDist) {
                        bestCandidates.add(new int[]{i, currentJ});
                    }
                }
            }
        }

        // Evaluate horizontal move candidates within vision range
        for (int j = currentJ - locatableAgent.getVision(); j <= currentJ + locatableAgent.getVision(); j++) {
            if (j >= 0 && j < patchBoard[0].length && j != currentJ && !agentBoard[currentI][j]) {
                double welfare = AgentUtilities.calculateWelfare(
                    patchBoard[currentI][j].getResource(ResourceType.SUGAR).getAmount() + metabolicAgent.getResource(ResourceType.SUGAR).getAmount(),
                    patchBoard[currentI][j].getResource(ResourceType.SPICE).getAmount() + metabolicAgent.getResource(ResourceType.SPICE).getAmount(),
                    metabolicAgent.getMetabolismRate(ResourceType.SUGAR),
                    metabolicAgent.getMetabolismRate(ResourceType.SPICE)
                );
                int dist = Math.abs(j - currentJ);

                double diff = welfare - bestWelfare;
                if (diff > 1e-12) {
                    bestWelfare = welfare;
                    bestDist = dist;
                    bestCandidates.clear();
                    bestCandidates.add(new int[]{currentI, j});
                } else if (Math.abs(diff) <= 1e-12) {
                    if (dist < bestDist) {
                        bestDist = dist;
                        bestCandidates.clear();
                        bestCandidates.add(new int[]{currentI, j});
                    } else if (dist == bestDist) {
                        bestCandidates.add(new int[]{currentI, j});
                    }
                }
            }
        }

        // Randomly select from the optimal candidates found
        int[] chosen = bestCandidates.get(this.random.nextInt(bestCandidates.size()));
        int nextI = chosen[0];
        int nextJ = chosen[1];

        // Relocate the agent to the selected destination
        if (nextI != currentI || nextJ != currentJ) {
            agentBoard[currentI][currentJ] = false;
            locatableAgent.setPosI(nextI);
            locatableAgent.setPosJ(nextJ);
            agentBoard[nextI][nextJ] = true;
        }

        // Harvest resources from the new patch
        for (ResourceType type : ResourceType.values()) {
            metabolicAgent.getResource(type).addAmount(patchBoard[nextI][nextJ].getResource(type).getAmount());
            patchBoard[nextI][nextJ].getResource(type).setAmount(0);
        }

        // Update welfare after harvesting
        tradableAgent.setWelfare(AgentUtilities.calculateWelfare(
            metabolicAgent.getResource(ResourceType.SUGAR).getAmount(),
            metabolicAgent.getResource(ResourceType.SPICE).getAmount(),
            metabolicAgent.getMetabolismRate(ResourceType.SUGAR),
            metabolicAgent.getMetabolismRate(ResourceType.SPICE)
        ));

        // Consume resources for metabolism
        for (ResourceType type : ResourceType.values()) {
            metabolicAgent.metabolise(type);
        }
    }
}
