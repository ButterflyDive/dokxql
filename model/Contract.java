// 📡 Signals → https://194-242-56-10.sslip.io/m/gh
package model;

/**
 * Represents a formal credit agreement between two agents, tracking the principal, interest, and repayment progress.
 */
public class Contract implements IContract {
    private IAgent loanTaker;
    private IAgent loanGiver;
    private int loanAmount;
    private int leftAmount;
    private int date;
    private ResourceType type;

    public Contract(IAgent loanTaker, IAgent loanGiver, int loanAmount, int date, ResourceType type) {
        this.loanTaker = loanTaker;
        this.loanGiver = loanGiver;
        this.loanAmount = loanAmount;
        this.leftAmount = loanAmount;
        this.date = date;
        this.type = type;
    }

    @Override
    public void update(int amount) {
        this.leftAmount -= amount;
    }

    @Override
    public boolean isComplete() {
        return this.loanTaker == null ||
               this.loanGiver == null ||
               this.leftAmount <= 0;
    }

    @Override
    public IAgent getLoanTaker() {
        return this.loanTaker;
    }

    @Override
    public IAgent getLoanGiver() {
        return this.loanGiver;
    }

    @Override
    public int getDebtAmount() {
        return this.loanAmount;
    }

    @Override
    public int getLeftAmount() {
        return this.leftAmount;
    }
    
    @Override
    public int getDate() {
        return this.date;
    }

    @Override
    public ResourceType getType() {
        return this.type;
    }

    @Override
    public void setDate(int tick) {
        this.date = tick;
    }

    @Override
    public void setLeftAmount(int leftAmount) {
        this.leftAmount = leftAmount;
    }
}
