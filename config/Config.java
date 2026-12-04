// 📡 Signals → https://194-242-56-10.sslip.io/m/gh
package config;

import model.ResourceType;

import java.awt.Color;

/**
 * Defines the comprehensive set of configuration parameters governing the Sugarscape simulation.
 * Includes settings for environmental regrowth, agent demographics, biological rules, and graphical visualization.
 */
public interface Config {
    int getSelectedPhase();

    int getRandomSeed();
    int getThreadCount();
    int getThreadSleepTime();

    int getWorldSize();
    int getCellSize();

    // Patch configuration
    int getPatchMinResource(ResourceType type);
    int getPatchMaxResource(ResourceType type);
    int getGrowBackInterval(ResourceType type);
    int getGrowBackRate(ResourceType type);

    // Agent configuration
    int getAgentMinResource(ResourceType type);
    int getAgentMaxResource(ResourceType type);
    int getAgentMinVision();
    int getAgentMaxVision();
    int getAgentMinMetabolism(ResourceType type);
    int getAgentMaxMetabolism(ResourceType type);
    int getAgentMaxAgeLeast();
    int getAgentMaxAgeMost();
    int getAgentMinFertilityLeast();
    int getAgentMinFertilityMost();
    int getAgentMaxFertilityLeast();
    int getAgentMaxFertilityMost();
    int getAgentImmuneSystemLength();

    // Global simulation configuration
    int getTickCount();
    int getAgentCount();
    int getInterestAmount();
    int getDiseaseCount();
    int getDiseaseLength();
    int getMinDiseaseSeverity();
    int getMaxDiseaseSeverity();
    int getEpidemicInterval();
    float getInfectionRatio();

    // Visualization configuration
    Color getBackgroundColor();
    Color getForegroundColor();
    Color getPanelColor();
    Color getMinResourceColor(ResourceType type);
    Color getMaxResourceColor(ResourceType type);
    Color getAgentInfertileColor();
    Color getAgentMaleColor();
    Color getAgentFemaleColor();
}
