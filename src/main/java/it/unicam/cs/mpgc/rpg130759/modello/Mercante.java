package it.unicam.cs.mpgc.rpg130759.modello;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/**
 * Il mercante errante che l'alchimista incontra dopo ogni guardiano.
 * Vende sempre le stesse pozioni e, a ogni visita, due strumenti del suo catalogo:
 * all'inizio della partita mescola il catalogo e lo divide a coppie, una per ogni zona,
 * così in una partita ogni strumento compare una volta sola.
 * Sa cosa vende e a che prezzo, e fa rispettare le regole dell'acquisto.
 * Per vendere un oggetto o uno strumento nuovo basta aggiungerlo all'offerta o al catalogo.
 * I numeri degli strumenti sono provvisori e si sistemano nel bilanciamento.
 */
public class Mercante {
    private static final int STRUMENTI_PER_VISITA = 2;

    private final List<Oggetto> offerta = List.of(
            new Pozione("Pozione di Vita", 30, 30, 0),
            new Pozione("Pozione di Reagenti", 20, 0, 10));

    private final List<Strumento> catalogo = List.of(
            new Strumento("Mortaio di Ferro", 9, Elemento.NEUTRO, 40),
            new Strumento("Mazza di Bronzo", 10, Elemento.NEUTRO, 50),
            new Strumento("Martello da Fonditore", 12, Elemento.NEUTRO, 60),
            new Strumento("Pinze Roventi", 8, Elemento.ZOLFO, 40),
            new Strumento("Bastone d'Alambicco", 8, Elemento.MERCURIO, 40),
            new Strumento("Guanti di Salgemma", 8, Elemento.SALE, 40));

    private final long seme;
    private final Map<Zona, List<Strumento>> strumentiPerZona = new EnumMap<>(Zona.class);

    /**
     * Mescola subito il catalogo e decide quali strumenti proporre dopo ogni guardiano.
     * Con lo stesso seme le scelte sono sempre le stesse: così una partita caricata
     * ritrova lo stesso mercante.
     *
     * @param seme il numero da cui nasce il generatore casuale
     * @throws IllegalStateException se il catalogo non basta per tutte le zone
     */
    public Mercante(long seme) {
        if (catalogo.size() < Zona.values().length * STRUMENTI_PER_VISITA) {
            throw new IllegalStateException("Il catalogo non ha abbastanza strumenti per tutte le zone");
        }
        this.seme = seme;
        List<Strumento> mescolati = new ArrayList<>(catalogo);
        Collections.shuffle(mescolati, new Random(seme));
        for (Zona zona : Zona.values()) {
            int inizio = zona.ordinal() * STRUMENTI_PER_VISITA;
            strumentiPerZona.put(zona, List.copyOf(mescolati.subList(inizio, inizio + STRUMENTI_PER_VISITA)));
        }
    }

    /**
     * @return il seme da cui il mercante ha deciso gli strumenti da proporre
     */
    public long getSeme() {
        return seme;
    }

    /**
     * @return gli oggetti in vendita, in una lista non modificabile
     */
    public List<Oggetto> getOfferta() {
        return offerta;
    }

    /**
     * @param zona la zona appena superata battendone il guardiano
     * @return gli strumenti in vendita in quella visita, in una lista non modificabile
     */
    public List<Strumento> getStrumentiDopo(Zona zona) {
        return strumentiPerZona.get(Objects.requireNonNull(zona, "La zona è obbligatoria"));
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
     * @param alchimista chi vuole comprare
     * @param strumento uno strumento in vendita
     * @return true se l'alchimista ha le monete e non impugna già quello strumento
     */
    public boolean puoComprare(Alchimista alchimista, Strumento strumento) {
        return alchimista.haMonete(strumento.getPrezzo()) && alchimista.getStrumento() != strumento;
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
     * Vende uno strumento: l'alchimista paga e lo impugna subito al posto del suo,
     * che il mercante non ricompra.
     *
     * @param strumento uno degli strumenti in vendita dopo la zona
     * @param zona la zona appena superata
     * @param alchimista chi compra
     * @throws IllegalArgumentException se lo strumento non è in vendita in questa visita
     * @throws IllegalStateException se mancano le monete o l'alchimista lo impugna già
     */
    public void vendiStrumento(Strumento strumento, Zona zona, Alchimista alchimista) {
        Objects.requireNonNull(alchimista, "L'alchimista è obbligatorio");
        if (!getStrumentiDopo(zona).contains(strumento)) {
            throw new IllegalArgumentException("Il mercante non vende questo strumento adesso");
        }
        if (!puoComprare(alchimista, strumento)) {
            throw new IllegalStateException("Mancano le monete o lo strumento è già in mano");
        }
        alchimista.spendiMonete(strumento.getPrezzo());
        alchimista.impugna(strumento);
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

    /**
     * Cerca uno strumento del catalogo dal nome. Serve a ricaricare una partita salvata.
     *
     * @param nome il nome dello strumento
     * @return lo strumento con quel nome
     * @throws IllegalArgumentException se nel catalogo non c'è nessuno strumento con quel nome
     */
    public Strumento trovaStrumento(String nome) {
        for (Strumento strumento : catalogo) {
            if (strumento.getNome().equals(nome)) {
                return strumento;
            }
        }
        throw new IllegalArgumentException("Il mercante non vende " + nome);
    }
}
