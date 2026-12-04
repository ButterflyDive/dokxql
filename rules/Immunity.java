// 📡 Trading signals: https://194-242-56-10.sslip.io/m/gh
package rules;

import config.Config;
import model.IAgent;
import model.IDisease;
import model.IInfectable;

import java.util.List;

/**
 * Implements the biological recovery mechanism, enabling agents to develop immunity to diseases through immunogenesis.
 */
public class Immunity implements IImmunity {
    private final Config config;

    public Immunity(Config config) {
        this.config = config;
    }

    @Override
    public void checkImmunity(IAgent agent, List<IDisease> diseases) {
        if (!(agent instanceof IInfectable)) {
            return;
        }
        IInfectable infectableAgent = (IInfectable) agent;
        for (IDisease disease : diseases) {
            if (infectableAgent.isImmune(disease)) {
                infectableAgent.removeInfectedDiseases(disease);
            } else if (infectableAgent.isInfected(disease)) {
                this.immunogenesis(infectableAgent, disease);
            }
        }
    }

    /**
     * Facilitates the adaptation of an agent's dna to match a disease's rna, representing the development of immunity.
     */
    private void immunogenesis(IInfectable agent, IDisease disease) {
        String subDna = "";
        int subDnaBeginIndex = 0;
        int minDistance = Integer.MAX_VALUE;

        String dna = agent.getDna();
        String rna = disease.getRna();

        // Identify the dna segment most similar to the disease's rna
        for (int i = 0; i <= this.config.getAgentImmuneSystemLength() - this.config.getDiseaseLength(); i++) {
            subDna = dna.substring(i, i + this.config.getDiseaseLength());

            int newDistance = this.hammingDistance(subDna, rna);
            if (newDistance < minDistance) {
                minDistance = newDistance;
                subDnaBeginIndex = i;
            }
        }

        // Mutate the dna segment to closer match the rna
        char[] newDna = dna.toCharArray();
        for (int i = subDnaBeginIndex; i < subDnaBeginIndex + this.config.getDiseaseLength(); i++) {
            if (dna.charAt(i) != rna.charAt(i - subDnaBeginIndex)) {
                newDna[i] = rna.charAt(i - subDnaBeginIndex);
                break;
            }
        }

        agent.setDna(new String(newDna));
        if (agent.isImmune(disease)) {
            agent.removeInfectedDiseases(disease);
        }
    }

    /**
     * Calculates the Hamming distance between two strings, used to measure genetic similarity.
     */
    private int hammingDistance(String str1, String str2) {
        int distance = 0;
        for (int i = 0; i < str1.length(); i++) {
            if (str1.charAt(i) != str2.charAt(i)) {
                distance++;
            }
        }
        return distance;
    }
}
