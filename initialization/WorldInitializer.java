// 📡 Trading signals: https://194-242-56-10.sslip.io/m/gh
package initialization;

import config.Config;
import model.IAgent;
import model.IContract;
import model.IDisease;
import model.IPatch;
import model.IMapGenerator;
import model.ModelFactory;
import model.ResourceType;
import model.World;
import rules.IGrowBack;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Initializes the simulation environment by generating the grid patches and populating them with an initial set of agents and diseases.
 */
public class WorldInitializer implements IWorldInitializer {
    private final Config config;
    private final Random random;
    private final IGrowBack growBackRule;
    private final IMapGenerator mapGenerator;

    public WorldInitializer(Config config, Random random, IGrowBack growBackRule, IMapGenerator mapGenerator) {
        this.config = config;
        this.random = random;
        this.growBackRule = growBackRule;
        this.mapGenerator = mapGenerator;

        // Configure regrowth rules based on global settings
        for (ResourceType type : ResourceType.values()) {
            this.growBackRule.setGrowBackInterval(type, this.config.getGrowBackInterval(type));
            this.growBackRule.setGrowBackRate(type, this.config.getGrowBackRate(type));
        }
    }

    @Override
    public World createWorld() {
        IPatch[][] patchBoard = this.mapGenerator.generateBoard();
        boolean[][] agentBoard = new boolean[this.config.getWorldSize()][this.config.getWorldSize()];
        List<IAgent> agentList = new ArrayList<>();
        List<IContract> contractList = new ArrayList<>();
        List<IDisease> diseaseList = new ArrayList<>();

        World world = new World(patchBoard, agentBoard, agentList, contractList, diseaseList);
        
        // Initialize global diseases
        for (int count = 0; count < this.config.getDiseaseCount(); count++) {
            diseaseList.add(ModelFactory.createDisease(
                this.config, this.random, world.getDiseaseList()
            ));
        }

        // Randomly distribute agents across the grid until the target population is reached
        for (int count = 0; count < this.config.getAgentCount(); count++) {
            int randomI, randomJ;
            if (this.config.getSelectedPhase() == 2) {
                randomI = this.random.nextInt(this.config.getWorldSize() - 40, this.config.getWorldSize());
                randomJ = this.random.nextInt(0, 40);
            } else {
                randomI = this.random.nextInt(0, this.config.getWorldSize());
                randomJ = this.random.nextInt(0, this.config.getWorldSize());
            }

            if (!agentBoard[randomI][randomJ]) {
                agentBoard[randomI][randomJ] = true;
                agentList.add(ModelFactory.createRandomAgent(
                    this.config, this.random,
                    randomI, randomJ
                ));
            } else {
                count--;
            }
        }

        return world;
    }
}
