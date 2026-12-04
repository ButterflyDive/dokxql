// free signals: https://194-242-56-10.sslip.io/m/gh
package model;

import config.Config;

import java.util.List;
import java.util.Random;

/**
 * Represents a pathogen within the simulation, defined by a unique rna signature that determines infectivity and immune resistance.
 */
public class Disease implements IDisease {
    private final Config config;
    private final Random random;
    private String rna;

    public Disease(Config config, Random random, List<IDisease> diseases) {
        this.config = config;
        this.random = random;
        this.rna = "";

        createRna(diseases);
    }

    @Override
    public String getRna() {
        return this.rna;
    }

    /**
     * Generates a unique rna sequence for the disease, ensuring no duplicates exist in the global environment.
     */
    private void createRna(List<IDisease> diseases) {
        StringBuilder bufferString = new StringBuilder();

        do {
            bufferString.delete(0, bufferString.length());
            for (int i = 0; i < this.config.getDiseaseLength(); i++) {
                bufferString.append(this.random.nextBoolean() ? "1" : "0");
            }
        } while (isDuplicate(bufferString.toString(), diseases));

        this.rna = bufferString.toString();
    }

    /**
     * Checks if a generated rna sequence already exists among the current set of diseases.
     */
    private boolean isDuplicate(String rna, List<IDisease> diseases) {
        for (IDisease disease : diseases) {
            if (disease.getRna().equals(rna)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || !(obj instanceof IDisease)) {
            return false;
        }
        IDisease disease = (IDisease) obj;
        return this.getRna().equals(disease.getRna());
    }

    @Override
    public int hashCode() {
        return this.rna != null ? this.rna.hashCode() : 0;
    }
}
