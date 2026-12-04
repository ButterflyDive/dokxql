package rules;

import model.IAgent;

import java.util.List;

/**
 * Defines the contract for agent reproduction, covering mate selection and offspring instantiation.
 */
public interface IReproduce {
    /**
     * Facilitates the reproduction process between a parent agent and a compatible mate within their vicinity.
     */
    List<IAgent> reproduce(IAgent agent, List<IAgent> agentList, boolean[][] agentBoard);
}
