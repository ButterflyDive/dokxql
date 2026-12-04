import config.*;
import gui.*;
import initialization.*;
import model.*;
import rules.*;
import simulation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Orchestrates the initialization and execution of the Sugarscape simulation.
 * Configures the environmental rules, initializes the world state, and launches the simulation engine and GUI.
 */
public class Main {
    public static void main(String[] args) {
        int selectedPhase = Menu.showMenu();
        if (selectedPhase == -1) {
            System.exit(0);
        }

        Config config = new DefaultConfig(selectedPhase);
        Random random = new Random(config.getRandomSeed());

        IGrowBack growBackRule = new GrowBack();
        IMapGenerator mapGenerator = new BimodalGaussianDistribution(config, growBackRule);

        IWorldInitializer worldInitializer = new WorldInitializer(config, random, growBackRule, mapGenerator);
        IWorld world = worldInitializer.createWorld();

        List<ISimulationStep> steps = new ArrayList<>();
        steps.add(new RegrowthStep(config));
        steps.add(new MigrationStep(new Migration(random)));

        if (selectedPhase >= 3) {
            steps.add(new AgeStep());
            steps.add(new ReproductionStep(new Reproduce(config, random)));
        }
        if (selectedPhase >= 5) {
            steps.add(new TradeStep(new Trade()));
        }
        if (selectedPhase >= 6) {
            steps.add(new LoanStep(new Loan(config)));
        }
        if (selectedPhase >= 7) {
            steps.add(new ImmunityStep(new Immunity(config)));
            steps.add(new InfectionStep(new Infection(config, random, world.getDiseaseList())));
        }

        IDisplay display = new Display(config, world);
        ISimulationEngine engine = new SimulationEngine(config, world, display, steps);
        engine.run();
    }
}
