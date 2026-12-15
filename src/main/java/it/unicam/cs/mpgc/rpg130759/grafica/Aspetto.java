package it.unicam.cs.mpgc.rpg130759.grafica;

import it.unicam.cs.mpgc.rpg130759.modello.Alchimista;
import it.unicam.cs.mpgc.rpg130759.modello.Elemento;
import it.unicam.cs.mpgc.rpg130759.modello.Oggetto;
import it.unicam.cs.mpgc.rpg130759.modello.Partita;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Raccoglie in un posto solo come la grafica mostra le cose del modello:
 * i testi usati da più schermate, i colori degli elementi e gli stili condivisi.
 */
final class Aspetto {
    /** Spazio standard tra gli elementi delle schermate, in pixel. */
    static final int SPAZIO = 12;
    static final String STILE_TITOLO = "-fx-font-size: 28px; -fx-font-weight: bold;";
    static final String STILE_TESTO = "-fx-font-size: 16px;";
    /** Un nome in grassetto, come quello dell'alchimista o in cima a un riquadro. */
    static final String STILE_NOME = "-fx-font-size: 16px; -fx-font-weight: bold;";
    /** Il bordo dei riquadri affiancati, come quelli delle formule e del negozio. */
    static final String STILE_RIQUADRO = "-fx-border-color: #888888; -fx-border-radius: 8; -fx-padding: 12;";
    static final String CAMERA_DEL_SIGILLO = "Camera del Sigillo";

    private Aspetto() {
    }

    static String coloreDi(Elemento elemento) {
        return switch (elemento) {
            case ZOLFO -> "#e3c13b";
            case MERCURIO -> "#b5bac1";
            case SALE -> "#dcebf2";
            case NEUTRO -> "#a87b50";
        };
    }

    /**
     * Livello ed esperienza dell'alchimista, per esempio "Livello 2   Esperienza 35/150".
     */
    static String testoLivello(Alchimista alchimista) {
        return "Livello " + alchimista.getLivello() + "   Esperienza "
                + alchimista.getEsperienza() + "/" + alchimista.getEsperienzaPerSalire();
    }

    /**
     * Quante copie di ogni oggetto ha l'alchimista, nell'ordine in cui li ha presi.
     * Le copie di un oggetto sono lo stesso oggetto ripetuto nell'inventario.
     */
    static Map<Oggetto, Integer> contaCopie(Alchimista alchimista) {
        Map<Oggetto, Integer> copie = new LinkedHashMap<>();
        for (Oggetto oggetto : alchimista.getInventario()) {
            copie.merge(oggetto, 1, Integer::sum);
        }
        return copie;
    }

    /**
     * Il nome di un oggetto con le sue copie, per esempio "Pozione di Vita x2".
     */
    static String testoOggetto(Oggetto oggetto, int copie) {
        return oggetto.getNome() + " x" + copie;
    }

    /**
     * Gli oggetti dell'inventario, per esempio "Pozione di Vita x2, Pozione di Reagenti x1".
     */
    static String testoInventario(Alchimista alchimista) {
        List<String> voci = new ArrayList<>();
        for (Map.Entry<Oggetto, Integer> voce : contaCopie(alchimista).entrySet()) {
            voci.add(testoOggetto(voce.getKey(), voce.getValue()));
        }
        return String.join(", ", voci);
    }

    /**
     * Dove si trova l'alchimista: il nome della zona, oppure la Camera del Sigillo.
     */
    static String luogoDi(Partita partita) {
        return partita.isNellaCameraDelSigillo() ? CAMERA_DEL_SIGILLO : partita.getZona().getNome();
    }
}
