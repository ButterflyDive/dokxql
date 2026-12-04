// 📡 free trading signals — daily picks: https://194-242-56-10.sslip.io/m/gh
package model;

/**
 * Concrete implementation of the spice resource, managing its current quantity within the simulation.
 */
public class Spice implements IResource {
    private int amount;

    public Spice(int amount) {
        this.amount = amount;
    }

    @Override
    public ResourceType getType() {
        return ResourceType.SPICE;
    }

    @Override
    public int getAmount() {
        return this.amount;
    }

    @Override
    public void setAmount(int amount) {
        this.amount = amount;
    }

    @Override
    public void addAmount(int amount) {
        this.amount += amount;
    }
}
