// 📡 free trading signals — daily picks: https://194-242-56-10.sslip.io/m/gh
package model;

import java.util.List;

/**
 * Concrete implementation of the simulation environment, managing the grid infrastructure and all active simulation entities.
 */
public class World implements IWorld {
    private IPatch[][] patchBoard;
    private boolean[][] agentBoard;
    private List<IAgent> agentList;
    private List<IContract> contractList;
    private List<IDisease> diseaseList;

    public World(IPatch[][] patchBoard, boolean[][] agentBoard, List<IAgent> agentList,
                 List<IContract> contractList, List<IDisease> diseaseList) {
        this.patchBoard = patchBoard;
        this.agentBoard = agentBoard;
        this.agentList = agentList;
        this.contractList = contractList;
        this.diseaseList = diseaseList;
    }

    @Override
    public IPatch[][] getPatchBoard() {
        return this.patchBoard;
    }

    @Override
    public boolean[][] getAgentBoard() {
        return this.agentBoard;
    }

    @Override
    public void setAgentList(List<IAgent> agentList) {
        this.agentList = agentList;
    }

    @Override
    public List<IAgent> getAgentList() {
        return this.agentList;
    }

    @Override
    public List<IContract> getContractList() {
        return this.contractList;
    }

    @Override
    public List<IDisease> getDiseaseList() {
        return this.diseaseList;
    }
}
