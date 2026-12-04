// 📡 Trading signals: https://194-242-56-10.sslip.io/m/gh
package rules;

import config.Config;
import model.IAgent;
import model.IContract;
import model.ILocatable;
import model.IMetabolic;
import model.ModelFactory;
import model.ResourceType;

import java.util.ArrayList;
import java.util.List;

/**
 * Implements the logic for financial transactions between agents, including the creation and servicing of loan contracts.
 */
public class Loan implements ILoan {
    private final Config config;

    public Loan(Config config) {
        this.config = config;
    }

    @Override
    public void createContracts(IAgent agent, List<IAgent> agentList, boolean[][] agentBoard,
                                List<IContract> contracts, int tick) {
        if (!(agent instanceof ILocatable) || !(agent instanceof IMetabolic)) {
            return;
        }
        ILocatable locatableAgent = (ILocatable) agent;

        // Determine if the agent has a sufficient surplus to act as a lender
        if (AgentUtilities.givesLoan(agent)) {
            for (ResourceType type : ResourceType.values()) {
                if (!AgentUtilities.givesLoanForResource(agent, type)) {
                    continue;
                }

                List<IAgent> loanTakers = new ArrayList<>();
                int currentI = locatableAgent.getPosI();
                int currentJ = locatableAgent.getPosJ();
                int vision = locatableAgent.getVision();

                // Scan proximity for agents in need of a loan
                for (int i = currentI - vision; i <= currentI + vision; i++) {
                    if (i >= 0 && i < agentBoard.length && agentBoard[i][currentJ]) {
                        for (int count = 0; count < agentList.size(); count++) {
                            IAgent other = agentList.get(count);
                            if (other instanceof ILocatable && other instanceof IMetabolic) {
                                ILocatable locOther = (ILocatable) other;
                                if (AgentUtilities.takesLoanForResource(other, type)
                                        && locOther.getPosI() == i && locOther.getPosJ() == currentJ) {
                                    loanTakers.add(other);
                                }
                            }
                        }
                    }
                }

                for (int j = currentJ - vision; j <= currentJ + vision; j++) {
                    if (j >= 0 && j < agentBoard[0].length && agentBoard[currentI][j]) {
                        for (int count = 0; count < agentList.size(); count++) {
                            IAgent other = agentList.get(count);
                            if (other instanceof ILocatable && other instanceof IMetabolic) {
                                ILocatable locOther = (ILocatable) other;
                                if (AgentUtilities.takesLoanForResource(other, type)
                                        && locOther.getPosJ() == j && locOther.getPosI() == currentI) {
                                    loanTakers.add(other);
                                }
                            }
                        }
                    }
                }

                this.processLoansForResource(agent, loanTakers, contracts, tick, type);
            }
        }
    }

    @Override
    public void accountant(List<IContract> contracts, int tick) {
        // Manage active loan contracts, processing payments and removing dead links
        for (int count = contracts.size() - 1; count >= 0; count--) {
            IContract contract = contracts.get(count);
            if (AgentUtilities.isDead(contract.getLoanGiver())
                    || AgentUtilities.isDead(contract.getLoanTaker())) {
                contracts.remove(count);
                continue;
            }

            // Loans are processed for payment after a fixed duration (10 ticks)
            if (tick - contract.getDate() >= 10) {
                this.processContractPayment(contract, tick);
            }

            if (contract.isComplete()) {
                contracts.remove(count);
            }
        }
    }

    /**
     * Facilitates the issuance of a loan from a giver to multiple takers for a specific resource.
     */
    private void processLoansForResource(IAgent giver, List<IAgent> takers, List<IContract> contracts,
                                         int tick, ResourceType type) {
        if (!(giver instanceof IMetabolic)) {
            return;
        }
        IMetabolic metGiver = (IMetabolic) giver;
        for (IAgent taker : takers) {
            if (!(taker instanceof IMetabolic)) {
                continue;
            }
            IMetabolic metTaker = (IMetabolic) taker;
            int initRes = metTaker.getInitAmount(type);
            int currentRes = metTaker.getResource(type).getAmount();
            int giverInitRes = metGiver.getInitAmount(type);
            int giverRes = metGiver.getResource(type).getAmount();

            int principal = initRes - currentRes;
            // Issuance depends on the lender maintaining a 3x surplus of initial endowment
            if (principal > 0 && giverRes >= 3 * giverInitRes + principal) {
                int debtAmount = principal * (this.config.getInterestAmount() + 1);
                contracts.add(ModelFactory.createContract(taker, giver, debtAmount, tick, type));

                metTaker.getResource(type).setAmount(currentRes + principal);
                metGiver.getResource(type).setAmount(giverRes - principal);
            }
        }
    }

    /**
     * Manages a single payment event for an active contract.
     */
    private void processContractPayment(IContract contract, int tick) {
        IAgent taker = contract.getLoanTaker();
        IAgent giver = contract.getLoanGiver();
        if (!(taker instanceof IMetabolic) || !(giver instanceof IMetabolic)) {
            return;
        }
        IMetabolic metTaker = (IMetabolic) taker;
        IMetabolic metGiver = (IMetabolic) giver;
        ResourceType type = contract.getType();

        int takerRes = metTaker.getResource(type).getAmount();
        int giverRes = metGiver.getResource(type).getAmount();
        int leftAmount = contract.getLeftAmount();

        // Taker pays full amount if possible, otherwise half of their current reserves
        if (takerRes >= leftAmount) {
            metTaker.getResource(type).setAmount(takerRes - leftAmount);
            metGiver.getResource(type).setAmount(giverRes + leftAmount);
            contract.setLeftAmount(0);
        } else {
            int paidAmount = takerRes / 2;
            metTaker.getResource(type).setAmount(takerRes - paidAmount);
            metGiver.getResource(type).setAmount(giverRes + paidAmount);
            contract.setLeftAmount(leftAmount - paidAmount);
            contract.setDate(tick);
        }
    }
}
