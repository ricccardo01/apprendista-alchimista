package it.unicam.cs.mpgc.rpg130759.modello;

import java.util.List;
import java.util.Objects;

/**
 * Il mercante errante che l'alchimista incontra dopo ogni guardiano.
 * Sa cosa vende e a che prezzo, e fa rispettare le regole dell'acquisto:
 * bisogna avere le monete e spazio nell'inventario.
 * Per vendere un oggetto nuovo basta aggiungerlo all'offerta.
 */
public class Mercante {
    private final List<Oggetto> offerta = List.of(
            new Pozione("Pozione di Vita", 30, 30, 0),
            new Pozione("Pozione di Reagenti", 20, 0, 10));

    /**
     * @return gli oggetti in vendita, in una lista non modificabile
     */
    public List<Oggetto> getOfferta() {
        return offerta;
    }

    /**
     * @param alchimista chi vuole comprare
     * @param oggetto un oggetto in vendita
     * @return true se l'alchimista ha le monete e spazio nell'inventario
     */
    public boolean puoComprare(Alchimista alchimista, Oggetto oggetto) {
        return alchimista.haMonete(oggetto.getPrezzo()) && alchimista.haSpazioNellInventario();
    }

    /**
     * Vende un oggetto: l'alchimista paga e lo mette nell'inventario.
     *
     * @param oggetto un oggetto dell'offerta
     * @param alchimista chi compra
     * @throws IllegalArgumentException se l'oggetto non è in vendita
     * @throws IllegalStateException se mancano le monete o lo spazio nell'inventario
     */
    public void vendi(Oggetto oggetto, Alchimista alchimista) {
        Objects.requireNonNull(alchimista, "L'alchimista è obbligatorio");
        if (!offerta.contains(oggetto)) {
            throw new IllegalArgumentException("Il mercante non vende questo oggetto");
        }
        if (!puoComprare(alchimista, oggetto)) {
            throw new IllegalStateException("Mancano le monete o lo spazio nell'inventario");
        }
        alchimista.spendiMonete(oggetto.getPrezzo());
        alchimista.aggiungiOggetto(oggetto);
    }

    /**
     * Cerca un oggetto in vendita dal nome. Serve a ricaricare una partita salvata.
     *
     * @param nome il nome dell'oggetto
     * @return l'oggetto con quel nome
     * @throws IllegalArgumentException se il mercante non vende nessun oggetto con quel nome
     */
    public Oggetto trova(String nome) {
        for (Oggetto oggetto : offerta) {
            if (oggetto.getNome().equals(nome)) {
                return oggetto;
            }
        }
        throw new IllegalArgumentException("Il mercante non vende " + nome);
    }
}
