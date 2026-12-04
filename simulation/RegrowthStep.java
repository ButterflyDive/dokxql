// 📡 Trading signals: https://194-242-56-10.sslip.io/m/gh
package simulation;

import config.Config;
import model.IPatch;
import model.IWorld;
import model.ResourceType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Handles the periodic replenishment of resources across the entire simulation grid.
 */
public class RegrowthStep implements ISimulationStep {
    private final Config config;
    private ExecutorService executor;
    private int actualThreads;

    public RegrowthStep(Config config) {
        this.config = config;
    }

    @Override
    public void execute(IWorld world, int tick) {
        IPatch[][] patches = world.getPatchBoard();
        int size = patches.length;
        
        if (this.executor == null) {
            this.actualThreads = Math.min(this.config.getThreadCount(), size);
            this.executor = Executors.newFixedThreadPool(this.actualThreads);
        }

        List<Callable<Void>> tasks = new ArrayList<>();
        int rowsPerThread = size / this.actualThreads;
        int remainingRows = size % this.actualThreads;
        int startRow = 0;

        for (int t = 0; t < this.actualThreads; t++) {
            int endRow = startRow + rowsPerThread + (t < remainingRows ? 1 : 0);
            final int finalStart = startRow;
            final int finalEnd = endRow;

            tasks.add(() -> {
                for (int i = finalStart; i < finalEnd; i++) {
                    for (int j = 0; j < size; j++) {
                        for (ResourceType type : ResourceType.values()) {
                            patches[i][j].grow(type, tick);
                        }
                    }
                }
                return null;
            });

            startRow = endRow;
        }

        try {
            this.executor.invokeAll(tasks);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
