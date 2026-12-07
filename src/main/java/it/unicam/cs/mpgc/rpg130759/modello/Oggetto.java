package it.unicam.cs.mpgc.rpg130759.modello;

/**
 * Qualcosa che l'alchimista compra dal mercante, porta nell'inventario
 * e consuma usandolo durante uno scontro. Per aggiungere un tipo di oggetto
 * nuovo basta scrivere una classe che implementa questa interfaccia
 * e metterla in vendita nel {@link Mercante}.
 */
public interface Oggetto {
    String getNome();

    /**
     * @return una frase che spiega cosa fa l'oggetto
     */
    String getDescrizione();

    /**
     * @return quante monete costa dal mercante
     */
    int getPrezzo();

    /**
     * Applica l'effetto dell'oggetto. Toglierlo dall'inventario
     * non è compito dell'oggetto ma di chi lo usa.
     *
     * @param chi chi usa l'oggetto
     * @param bersaglio l'avversario nello scontro, per gli oggetti che lo colpiscono
     */
    void usa(Combattente chi, Combattente bersaglio);
}
