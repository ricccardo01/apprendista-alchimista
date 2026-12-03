package it.unicam.cs.mpgc.rpg130759.modello;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Un combattente controllato dal gioco, che decide da solo la mossa del suo turno.
 * Ogni tipo di nemico sceglie a modo suo: per un comportamento nuovo basta
 * scrivere una sottoclasse, senza modificare il resto del gioco.
 */
public abstract class Nemico extends Combattente {
    private final List<Azione> azioni;

    /**
     * @param nome il nome mostrato nel gioco
     * @param elemento l'elemento del nemico
     * @param vitaMassima i punti vita massimi, maggiori di zero
     * @param reagentiMassimi i reagenti massimi, non negativi
     * @param azioni le mosse del nemico; almeno una deve essere gratuita,
     *               così ha sempre qualcosa da fare anche senza reagenti
     */
    protected Nemico(String nome, Elemento elemento, int vitaMassima, int reagentiMassimi,
                     List<Azione> azioni) {
        super(nome, elemento, vitaMassima, reagentiMassimi);
        this.azioni = List.copyOf(azioni);
        if (!haAzioneGratuita()) {
            throw new IllegalArgumentException("Il nemico deve avere almeno un'azione gratuita");
        }
    }

    private boolean haAzioneGratuita() {
        for (Azione azione : azioni) {
            if (azione.getCosto() == 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Azione> getAzioni() {
        return azioni;
    }

    /**
     * Sceglie a caso una mossa tra quelle che il nemico può pagare adesso.
     * C'è sempre almeno la mossa gratuita, quindi la scelta non resta mai vuota.
     * Lo usano i nemici che non hanno una strategia propria.
     *
     * @param caso il generatore di numeri casuali del nemico
     * @return la mossa scelta
     */
    protected Azione scegliACaso(Random caso) {
        List<Azione> pagabili = new ArrayList<>();
        for (Azione azione : azioni) {
            if (haReagenti(azione.getCosto())) {
                pagabili.add(azione);
            }
        }
        return pagabili.get(caso.nextInt(pagabili.size()));
    }

    /**
     * I nemici comuni non lasciano niente; i guardiani riscrivono questo metodo.
     *
     * @return la reliquia che il nemico lascia quando viene sconfitto, se ne ha una
     */
    public Optional<Reliquia> getReliquia() {
        return Optional.empty();
    }

    /**
     * Quasi tutti i nemici non decidono in anticipo come cambieranno elemento;
     * chi lo fa riscrive questo metodo.
     *
     * @return l'elemento che il nemico prenderà al prossimo cambio, se è già deciso
     */
    public Optional<Elemento> getProssimoElemento() {
        return Optional.empty();
    }

    /**
     * Decide la mossa del turno, tra quelle che il nemico può pagare.
     *
     * @return l'azione scelta
     */
    public abstract Azione scegliAzione();
}
