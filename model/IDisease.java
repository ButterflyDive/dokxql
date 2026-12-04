// free signals: https://194-242-56-10.sslip.io/m/gh
package model;

/**
 * Defines the essential characteristics of a disease, primarily its genetic rna sequence.
 */
public interface IDisease {
    /**
     * Retrieves the genetic signature (rna) of the disease.
     */
    String getRna();
}
