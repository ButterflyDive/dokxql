package rules;

import model.IAgent;
import model.ILocatable;
import model.IMetabolic;
import model.ITradable;
import model.ResourceType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implements resource exchange between agents based on welfare maximization and Marginal Rate of Substitution (MRS).
 */
public class Trade implements ITrade {
    public Trade() {}

    @Override
    public void trade(IAgent agent, List<IAgent> agentList, boolean[][] agentBoard) {
        if (!(agent instanceof ILocatable) || !(agent instanceof IMetabolic) || !(agent instanceof ITradable)) {
            return;
        }
        ILocatable locatableAgent = (ILocatable) agent;
        ITradable tradableAgent = (ITradable) agent;

        List<IAgent> traderCases = new ArrayList<>();
        int currentI = locatableAgent.getPosI();
        int currentJ = locatableAgent.getPosJ();
        int vision = locatableAgent.getVision();

        // Identify potential trading partners within vision range
        for (int i = currentI - vision; i <= currentI + vision; i++) {
            if (i >= 0 && i < agentBoard.length && agentBoard[i][currentJ]) {
                for (int count = 0; count < agentList.size(); count++) {
                    IAgent other = agentList.get(count);
                    if (other instanceof ILocatable && other instanceof IMetabolic && other instanceof ITradable) {
                        ILocatable locOther = (ILocatable) other;
                        ITradable tradOther = (ITradable) other;
                        if (locOther.getPosI() == i
                                && locOther.getPosJ() == currentJ
                                && Math.abs(tradOther.getMrs() - tradableAgent.getMrs()) > 1e-12) {
                            traderCases.add(other);
                        }
                    }
                }
            }
        }

        for (int j = currentJ - vision; j <= currentJ + vision; j++) {
            if (j >= 0 && j < agentBoard[0].length && agentBoard[currentI][j]) {
                for (int count = 0; count < agentList.size(); count++) {
                    IAgent other = agentList.get(count);
                    if (other instanceof ILocatable && other instanceof IMetabolic && other instanceof ITradable) {
                        ILocatable locOther = (ILocatable) other;
                        ITradable tradOther = (ITradable) other;
                        if (locOther.getPosJ() == j
                                && locOther.getPosI() == currentI
                                && Math.abs(tradOther.getMrs() - tradableAgent.getMrs()) > 1e-12) {
                            traderCases.add(other);
                        }
                    }
                }
            }
        }

        if (traderCases.isEmpty()) {
            return;
        }
        Collections.shuffle(traderCases);

        // Execute trades with compatible partners
        for (IAgent trader : traderCases) {
            if (!(trader instanceof ILocatable) || !(trader instanceof IMetabolic) || !(trader instanceof ITradable)) {
                continue;
            }

            ITradable tradTrader = (ITradable) trader;

            double tradeRate = Math.sqrt(tradableAgent.getMrs() * tradTrader.getMrs());
            boolean rateAboveOrEqualOne = tradeRate > 1 || Math.abs(tradeRate - 1) < 1e-12;
            boolean agentHasHigherMrs = tradableAgent.getMrs() > tradTrader.getMrs();

            if (rateAboveOrEqualOne) {
                if (agentHasHigherMrs) {
                    this.tradeRateAboveOneAgentBuysSugar(agent, trader, tradeRate);
                } else {
                    this.tradeRateAboveOneAgentSellsSugar(agent, trader, tradeRate);
                }
            } else {
                if (agentHasHigherMrs) {
                    this.tradeRateBelowOneAgentBuysSugar(agent, trader, tradeRate);
                } else {
                    this.tradeRateBelowOneAgentSellsSugar(agent, trader, tradeRate);
                }
            }
        }
    }

    /**
     * Executes trade when tradeRate >= 1 and the primary agent's MRS is higher.
     * Agent acquires sugar in exchange for spice.
     */
    private void tradeRateAboveOneAgentBuysSugar(IAgent agent, IAgent trader, double tradeRate) {
        IMetabolic metAgent = (IMetabolic) agent;
        IMetabolic metTrader = (IMetabolic) trader;

        int newSugarAgent = metAgent.getResource(ResourceType.SUGAR).getAmount() + 1;
        int newSpiceAgent = metAgent.getResource(ResourceType.SPICE).getAmount() - (int) tradeRate;
        int newSugarTrader = metTrader.getResource(ResourceType.SUGAR).getAmount() - 1;
        int newSpiceTrader = metTrader.getResource(ResourceType.SPICE).getAmount() + (int) tradeRate;

        if (this.hasNegativeResources(newSugarAgent, newSpiceAgent, newSugarTrader, newSpiceTrader)) {
            return;
        }

        double newWelfareAgent = AgentUtilities.calculateWelfare(newSugarAgent, newSpiceAgent, metAgent.getMetabolismRate(ResourceType.SUGAR), metAgent.getMetabolismRate(ResourceType.SPICE));
        double newWelfareTrader = AgentUtilities.calculateWelfare(newSugarTrader, newSpiceTrader, metTrader.getMetabolismRate(ResourceType.SUGAR), metTrader.getMetabolismRate(ResourceType.SPICE));
        double newMrsAgent = AgentUtilities.calculateMrs(newSugarAgent, newSpiceAgent, metAgent.getMetabolismRate(ResourceType.SUGAR), metAgent.getMetabolismRate(ResourceType.SPICE));
        double newMrsTrader = AgentUtilities.calculateMrs(newSugarTrader, newSpiceTrader, metTrader.getMetabolismRate(ResourceType.SUGAR), metTrader.getMetabolismRate(ResourceType.SPICE));

        if (((ITradable) agent).getWelfare() < newWelfareAgent && ((ITradable) trader).getWelfare() < newWelfareTrader && newMrsAgent > newMrsTrader) {
            this.applyTrade(agent, trader, newSugarAgent, newSpiceAgent, newSugarTrader, newSpiceTrader);
        }
    }

    /**
     * Executes trade when tradeRate >= 1 and the primary agent's MRS is lower.
     * Agent sells sugar in exchange for spice.
     */
    private void tradeRateAboveOneAgentSellsSugar(IAgent agent, IAgent trader, double tradeRate) {
        IMetabolic metAgent = (IMetabolic) agent;
        IMetabolic metTrader = (IMetabolic) trader;

        int newSugarAgent = metAgent.getResource(ResourceType.SUGAR).getAmount() - 1;
        int newSpiceAgent = metAgent.getResource(ResourceType.SPICE).getAmount() + (int) tradeRate;
        int newSugarTrader = metTrader.getResource(ResourceType.SUGAR).getAmount() + 1;
        int newSpiceTrader = metTrader.getResource(ResourceType.SPICE).getAmount() - (int) tradeRate;

        if (this.hasNegativeResources(newSugarAgent, newSpiceAgent, newSugarTrader, newSpiceTrader)) {
            return;
        }

        double newWelfareAgent = AgentUtilities.calculateWelfare(newSugarAgent, newSpiceAgent, metAgent.getMetabolismRate(ResourceType.SUGAR), metAgent.getMetabolismRate(ResourceType.SPICE));
        double newWelfareTrader = AgentUtilities.calculateWelfare(newSugarTrader, newSpiceTrader, metTrader.getMetabolismRate(ResourceType.SUGAR), metTrader.getMetabolismRate(ResourceType.SPICE));
        double newMrsAgent = AgentUtilities.calculateMrs(newSugarAgent, newSpiceAgent, metAgent.getMetabolismRate(ResourceType.SUGAR), metAgent.getMetabolismRate(ResourceType.SPICE));
        double newMrsTrader = AgentUtilities.calculateMrs(newSugarTrader, newSpiceTrader, metTrader.getMetabolismRate(ResourceType.SUGAR), metTrader.getMetabolismRate(ResourceType.SPICE));

        if (((ITradable) agent).getWelfare() < newWelfareAgent && ((ITradable) trader).getWelfare() < newWelfareTrader && newMrsAgent < newMrsTrader) {
            this.applyTrade(agent, trader, newSugarAgent, newSpiceAgent, newSugarTrader, newSpiceTrader);
        }
    }

    /**
     * Executes trade when tradeRate < 1 and the primary agent's MRS is higher.
     * Agent acquires sugar in exchange for spice.
     */
    private void tradeRateBelowOneAgentBuysSugar(IAgent agent, IAgent trader, double tradeRate) {
        IMetabolic metAgent = (IMetabolic) agent;
        IMetabolic metTrader = (IMetabolic) trader;

        int newSugarAgent = metAgent.getResource(ResourceType.SUGAR).getAmount() + (int) (1 / tradeRate);
        int newSpiceAgent = metAgent.getResource(ResourceType.SPICE).getAmount() - 1;
        int newSugarTrader = metTrader.getResource(ResourceType.SUGAR).getAmount() - (int) (1 / tradeRate);
        int newSpiceTrader = metTrader.getResource(ResourceType.SPICE).getAmount() + 1;

        if (this.hasNegativeResources(newSugarAgent, newSpiceAgent, newSugarTrader, newSpiceTrader)) {
            return;
        }

        double newWelfareAgent = AgentUtilities.calculateWelfare(newSugarAgent, newSpiceAgent, metAgent.getMetabolismRate(ResourceType.SUGAR), metAgent.getMetabolismRate(ResourceType.SPICE));
        double newWelfareTrader = AgentUtilities.calculateWelfare(newSugarTrader, newSpiceTrader, metTrader.getMetabolismRate(ResourceType.SUGAR), metTrader.getMetabolismRate(ResourceType.SPICE));
        double newMrsAgent = AgentUtilities.calculateMrs(newSugarAgent, newSpiceAgent, metAgent.getMetabolismRate(ResourceType.SUGAR), metAgent.getMetabolismRate(ResourceType.SPICE));
        double newMrsTrader = AgentUtilities.calculateMrs(newSugarTrader, newSpiceTrader, metTrader.getMetabolismRate(ResourceType.SUGAR), metTrader.getMetabolismRate(ResourceType.SPICE));

        if (((ITradable) agent).getWelfare() < newWelfareAgent && ((ITradable) trader).getWelfare() < newWelfareTrader && newMrsAgent > newMrsTrader) {
            this.applyTrade(agent, trader, newSugarAgent, newSpiceAgent, newSugarTrader, newSpiceTrader);
        }
    }

    /**
     * Executes trade when tradeRate < 1 and the primary agent's MRS is lower.
     * Agent sells sugar in exchange for spice.
     */
    private void tradeRateBelowOneAgentSellsSugar(IAgent agent, IAgent trader, double tradeRate) {
        IMetabolic metAgent = (IMetabolic) agent;
        IMetabolic metTrader = (IMetabolic) trader;

        int newSugarAgent = metAgent.getResource(ResourceType.SUGAR).getAmount() - (int) (1 / tradeRate);
        int newSpiceAgent = metAgent.getResource(ResourceType.SPICE).getAmount() + 1;
        int newSugarTrader = metTrader.getResource(ResourceType.SUGAR).getAmount() + (int) (1 / tradeRate);
        int newSpiceTrader = metTrader.getResource(ResourceType.SPICE).getAmount() - 1;

        if (this.hasNegativeResources(newSugarAgent, newSpiceAgent, newSugarTrader, newSpiceTrader)) {
            return;
        }

        double newWelfareAgent = AgentUtilities.calculateWelfare(newSugarAgent, newSpiceAgent, metAgent.getMetabolismRate(ResourceType.SUGAR), metAgent.getMetabolismRate(ResourceType.SPICE));
        double newWelfareTrader = AgentUtilities.calculateWelfare(newSugarTrader, newSpiceTrader, metTrader.getMetabolismRate(ResourceType.SUGAR), metTrader.getMetabolismRate(ResourceType.SPICE));
        double newMrsAgent = AgentUtilities.calculateMrs(newSugarAgent, newSpiceAgent, metAgent.getMetabolismRate(ResourceType.SUGAR), metAgent.getMetabolismRate(ResourceType.SPICE));
        double newMrsTrader = AgentUtilities.calculateMrs(newSugarTrader, newSpiceTrader, metTrader.getMetabolismRate(ResourceType.SUGAR), metTrader.getMetabolismRate(ResourceType.SPICE));

        if (((ITradable) agent).getWelfare() < newWelfareAgent && ((ITradable) trader).getWelfare() < newWelfareTrader && newMrsAgent < newMrsTrader) {
            this.applyTrade(agent, trader, newSugarAgent, newSpiceAgent, newSugarTrader, newSpiceTrader);
        }
    }

    /**
     * Updates the resource holdings and calculated attributes of both agents after a successful trade.
     */
    private void applyTrade(IAgent agent, IAgent trader,
                            int newSugarAgent, int newSpiceAgent,
                            int newSugarTrader, int newSpiceTrader) {
        ((IMetabolic) agent).getResource(ResourceType.SUGAR).setAmount(newSugarAgent);
        ((IMetabolic) agent).getResource(ResourceType.SPICE).setAmount(newSpiceAgent);
        ((ITradable) agent).updateWelfareAndMrs();
        ((IMetabolic) trader).getResource(ResourceType.SUGAR).setAmount(newSugarTrader);
        ((IMetabolic) trader).getResource(ResourceType.SPICE).setAmount(newSpiceTrader);
        ((ITradable) trader).updateWelfareAndMrs();
    }

    /**
     * Validates that the proposed trade does not result in negative resource balances.
     */
    private boolean hasNegativeResources(int sugarAgent, int spiceAgent,
                                         int sugarTrader, int spiceTrader) {
        return sugarAgent < 0 || spiceAgent < 0 ||
               sugarTrader < 0 || spiceTrader < 0;
    }
}
