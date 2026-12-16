package it.unicam.cs.mpgc.rpg130759.persistenza;

import it.unicam.cs.mpgc.rpg130759.modello.Alchimista;
import it.unicam.cs.mpgc.rpg130759.modello.Azione;
import it.unicam.cs.mpgc.rpg130759.modello.GeneratoreNemiciPerZona;
import it.unicam.cs.mpgc.rpg130759.modello.Mercante;
import it.unicam.cs.mpgc.rpg130759.modello.Oggetto;
import it.unicam.cs.mpgc.rpg130759.modello.Partita;
import it.unicam.cs.mpgc.rpg130759.modello.Reliquia;
import it.unicam.cs.mpgc.rpg130759.modello.Ricettario;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * La copia semplice di una partita, con i soli dati che finiscono nel file.
 * Il seme basta a ricreare i nemici nello stesso ordine; delle formule,
 * dello strumento, delle reliquie e degli oggetti si salva solo il nome, da cui si possono ricreare.
 * Lo stesso seme ricrea anche gli strumenti che il mercante propone.
 *
 * @param nome il nome dell'alchimista
 * @param livello il livello dell'alchimista
 * @param esperienza i punti esperienza verso il livello successivo
 * @param vita i punti vita dell'alchimista
 * @param reagenti i reagenti dell'alchimista
 * @param formule i nomi delle formule conosciute
 * @param strumento il nome dello strumento impugnato
 * @param reliquie i nomi delle reliquie ottenute
 * @param monete le monete dell'alchimista
 * @param oggetti i nomi degli oggetti nell'inventario, uno per ogni copia
 * @param piano il piano raggiunto
 * @param seme il seme della partita, per i nemici e per il mercante
 */
record DatiPartita(String nome, int livello, int esperienza, int vita, int reagenti,
                   List<String> formule, String strumento, List<String> reliquie, int monete, List<String> oggetti,
                   int piano, long seme) {

    /**
     * Copia i dati da salvare di una partita.
     *
     * @param partita la partita da copiare
     * @return i dati della partita
     */
    static DatiPartita da(Partita partita) {
        Alchimista alchimista = partita.getAlchimista();
        List<String> nomiFormule = new ArrayList<>();
        for (Azione formula : alchimista.getFormule()) {
            nomiFormule.add(formula.getNome());
        }
        List<String> nomiReliquie = new ArrayList<>();
        for (Reliquia reliquia : alchimista.getReliquie()) {
            nomiReliquie.add(reliquia.getNome());
        }
        List<String> nomiOggetti = new ArrayList<>();
        for (Oggetto oggetto : alchimista.getInventario()) {
            nomiOggetti.add(oggetto.getNome());
        }
        return new DatiPartita(alchimista.getNome(), alchimista.getLivello(), alchimista.getEsperienza(),
                alchimista.getVita(), alchimista.getReagenti(), nomiFormule,
                alchimista.getStrumento().getNome(), nomiReliquie,
                alchimista.getMonete(), nomiOggetti, partita.getPiano(), partita.getSeme());
    }

    /**
     * Ricrea la partita da questi dati.
     *
     * @return la partita, con lo scontro del piano appena iniziato
     * @throws IllegalArgumentException se i dati non descrivono una partita valida
     */
    Partita creaPartita() {
        if (nome == null || formule == null || strumento == null || reliquie == null || oggetti == null) {
            throw new IllegalArgumentException(
                    "Nel salvataggio mancano il nome, le formule, lo strumento, le reliquie o gli oggetti");
        }
        if (oggetti.size() > Alchimista.MASSIMO_OGGETTI) {
            throw new IllegalArgumentException("Nel salvataggio ci sono troppi oggetti");
        }
        Ricettario ricettario = new Ricettario(new Random());
        List<Azione> formuleConosciute = new ArrayList<>();
        for (String nomeFormula : formule) {
            formuleConosciute.add(ricettario.trova(nomeFormula));
        }
        Alchimista alchimista = new Alchimista(nome, livello, esperienza, vita, reagenti, formuleConosciute);
        for (String nomeReliquia : reliquie) {
            alchimista.ottieniReliquia(Reliquia.trova(nomeReliquia));
        }
        alchimista.aggiungiMonete(monete);
        Mercante mercante = new Mercante(seme);
        if (!strumento.equals(alchimista.getStrumento().getNome())) {
            alchimista.impugna(mercante.trovaStrumento(strumento));
        }
        for (String nomeOggetto : oggetti) {
            alchimista.aggiungiOggetto(mercante.trovaOggetto(nomeOggetto));
        }
        return new Partita(alchimista, new GeneratoreNemiciPerZona(seme), ricettario, mercante, piano);
    }
}
