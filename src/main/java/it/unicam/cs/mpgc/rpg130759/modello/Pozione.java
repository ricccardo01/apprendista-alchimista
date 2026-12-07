package it.unicam.cs.mpgc.rpg130759.modello;

import java.util.Objects;

/**
 * Un oggetto che restituisce a chi lo beve punti vita, reagenti o entrambi,
 * senza superare i massimi. Le pozioni cambiano solo nei numeri,
 * quindi sono tutte oggetti di questa classe.
 */
public class Pozione implements Oggetto {
    private final String nome;
    private final int prezzo;
    private final int vita;
    private final int reagenti;

    /**
     * @param nome il nome mostrato nel gioco
     * @param prezzo le monete che costa, non negative
     * @param vita i punti vita che restituisce, non negativi
     * @param reagenti i reagenti che restituisce, non negativi
     * @throws IllegalArgumentException se un numero è negativo o la pozione non restituisce niente
     */
    public Pozione(String nome, int prezzo, int vita, int reagenti) {
        this.nome = Objects.requireNonNull(nome, "Il nome è obbligatorio");
        if (prezzo < 0 || vita < 0 || reagenti < 0) {
            throw new IllegalArgumentException("Prezzo, vita e reagenti non possono essere negativi");
        }
        if (vita == 0 && reagenti == 0) {
            throw new IllegalArgumentException("La pozione deve restituire vita o reagenti");
        }
        this.prezzo = prezzo;
        this.vita = vita;
        this.reagenti = reagenti;
    }

    @Override
    public String getNome() {
        return nome;
    }

    @Override
    public int getPrezzo() {
        return prezzo;
    }

    /**
     * @return per esempio "Recupera 30 punti vita."
     */
    @Override
    public String getDescrizione() {
        if (reagenti == 0) {
            return "Recupera " + vita + " punti vita.";
        }
        if (vita == 0) {
            return "Recupera " + reagenti + " reagenti.";
        }
        return "Recupera " + vita + " punti vita e " + reagenti + " reagenti.";
    }

    /**
     * La pozione agisce solo su chi la beve: il bersaglio non viene toccato.
     */
    @Override
    public void usa(Combattente chi, Combattente bersaglio) {
        chi.cura(vita);
        chi.recuperaReagenti(reagenti);
    }
}
