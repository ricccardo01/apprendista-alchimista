package it.unicam.cs.mpgc.rpg130759.modello;

import java.util.Objects;

/**
 * Il colpo dato con lo strumento impugnato. Non costa reagenti.
 * Quando l'alchimista cambia strumento riceve un attacco base nuovo.
 */
public class AttaccoBase implements Azione {
    private final Strumento strumento;

    /**
     * @param strumento lo strumento con cui si colpisce
     */
    public AttaccoBase(Strumento strumento) {
        this.strumento = Objects.requireNonNull(strumento, "Lo strumento è obbligatorio");
    }

    @Override
    public String getNome() {
        return "Attacco con " + strumento.getNome();
    }

    @Override
    public int getCosto() {
        return 0;
    }

    @Override
    public String getDescrizione() {
        return strumento.getDescrizione();
    }

    @Override
    public void esegui(Combattente chi, Combattente bersaglio) {
        bersaglio.subisciColpo(chi.potenziaDanno(strumento.getDanno()), strumento.getElemento(), chi);
    }
}
