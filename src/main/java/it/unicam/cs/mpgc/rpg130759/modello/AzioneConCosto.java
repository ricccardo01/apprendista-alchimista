package it.unicam.cs.mpgc.rpg130759.modello;

import java.util.Objects;

/**
 * La base comune delle azioni che hanno un nome e un costo scelti da fuori:
 * tiene questi due valori e li controlla una volta sola.
 * Le sottoclassi decidono soltanto cosa fa l'azione e come si descrive.
 */
public abstract class AzioneConCosto implements Azione {
    private final String nome;
    private final int costo;

    /**
     * @param nome il nome della mossa
     * @param costo i reagenti consumati, non negativi
     */
    protected AzioneConCosto(String nome, int costo) {
        this.nome = Objects.requireNonNull(nome, "Il nome è obbligatorio");
        if (costo < 0) {
            throw new IllegalArgumentException("Il costo non può essere negativo");
        }
        this.costo = costo;
    }

    @Override
    public String getNome() {
        return nome;
    }

    @Override
    public int getCosto() {
        return costo;
    }
}
