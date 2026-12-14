package it.unicam.cs.mpgc.rpg130759.modello;

import java.util.Objects;

/**
 * L'attrezzo che l'alchimista impugna: decide danno ed elemento dell'attacco base.
 * Gli strumenti migliori si comprano dal mercante.
 */
public class Strumento {
    private final String nome;
    private final int danno;
    private final Elemento elemento;
    private final int prezzo;

    /**
     * @param nome il nome mostrato nel gioco
     * @param danno il danno dell'attacco base, maggiore di zero
     * @param elemento l'elemento dei colpi, NEUTRO se lo strumento non ne ha uno
     * @param prezzo quante monete costa dal mercante, zero o più
     */
    public Strumento(String nome, int danno, Elemento elemento, int prezzo) {
        this.nome = Objects.requireNonNull(nome, "Il nome è obbligatorio");
        this.elemento = Objects.requireNonNull(elemento, "L'elemento è obbligatorio");
        if (danno <= 0) {
            throw new IllegalArgumentException("Il danno deve essere positivo");
        }
        if (prezzo < 0) {
            throw new IllegalArgumentException("Il prezzo non può essere negativo");
        }
        this.danno = danno;
        this.prezzo = prezzo;
    }

    public String getNome() {
        return nome;
    }

    public int getDanno() {
        return danno;
    }

    public Elemento getElemento() {
        return elemento;
    }

    public int getPrezzo() {
        return prezzo;
    }

    /**
     * @return il danno e l'elemento dei colpi, per esempio "9 danni (Neutro)"
     */
    public String getDescrizione() {
        return danno + " danni (" + elemento.getNome() + ")";
    }
}
