package it.unicam.cs.mpgc.rpg130759.persistenza;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unicam.cs.mpgc.rpg130759.modello.Alchimista;
import it.unicam.cs.mpgc.rpg130759.modello.GeneratoreNemiciPerZona;
import it.unicam.cs.mpgc.rpg130759.modello.Mercante;
import it.unicam.cs.mpgc.rpg130759.modello.Oggetto;
import it.unicam.cs.mpgc.rpg130759.modello.Partita;
import it.unicam.cs.mpgc.rpg130759.modello.Reliquia;
import it.unicam.cs.mpgc.rpg130759.modello.Ricettario;
import it.unicam.cs.mpgc.rpg130759.modello.Strumento;
import it.unicam.cs.mpgc.rpg130759.modello.Zona;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Ogni test scrive in una cartella temporanea che JUnit crea e cancella da solo,
 * così i test non toccano il vero salvataggio nella cartella dell'utente.
 */
class SalvataggioJsonTest {
    @TempDir
    Path cartella;

    private final Ricettario ricettario = new Ricettario(new Random(42));

    private Path file() {
        return cartella.resolve("salvataggio.json");
    }

    @Test
    void unaPartitaSalvataSiRicaricaUguale() {
        Alchimista alchimista = new Alchimista("Mira", 2, 40, 63, 7, List.of(
                ricettario.trova("Fiala Ardente"), ricettario.trova("Corazza di Sale")));
        Partita partita = new Partita(alchimista, new GeneratoreNemiciPerZona(42), ricettario, new Mercante(42), 6);
        SalvataggioJson salvataggio = new SalvataggioJson(file());

        salvataggio.salva(partita);
        Alchimista caricato = salvataggio.carica().orElseThrow().getAlchimista();

        assertEquals("Mira", caricato.getNome());
        assertEquals(2, caricato.getLivello());
        assertEquals(40, caricato.getEsperienza());
        assertEquals(63, caricato.getVita());
        assertEquals(7, caricato.getReagenti());
        assertEquals("Fiala Ardente", caricato.getFormule().get(0).getNome());
        assertEquals("Corazza di Sale", caricato.getFormule().get(1).getNome());
        assertEquals(2, caricato.getFormule().size());
    }

    @Test
    void laPartitaCaricataRiprendeDalloStessoPianoConLoStessoSeme() {
        Partita partita = new Partita(new Alchimista("Mira"), new GeneratoreNemiciPerZona(42), ricettario, new Mercante(42), 6);
        SalvataggioJson salvataggio = new SalvataggioJson(file());

        salvataggio.salva(partita);
        Partita caricata = salvataggio.carica().orElseThrow();

        assertEquals(6, caricata.getPiano());
        assertEquals(42, caricata.getSeme());
    }

    @Test
    void unaFormulaSconosciutaValeComeNessunSalvataggio() throws IOException {
        Files.writeString(file(), "{\"nome\": \"Mira\", \"livello\": 1, \"esperienza\": 0, \"vita\": 50, "
                + "\"reagenti\": 5, \"formule\": [\"Formula inventata\"], \"strumento\": \"Pestello di Legno\", \"reliquie\": [], \"monete\": 0, \"oggetti\": [], \"piano\": 3, \"seme\": 1}");

        assertTrue(new SalvataggioJson(file()).carica().isEmpty());
    }

    @Test
    void leReliquieSiSalvanoESiRicaricano() {
        Alchimista alchimista = new Alchimista("Mira");
        alchimista.ottieniReliquia(Reliquia.CUORE_DI_PIOMBO);
        alchimista.ottieniReliquia(Reliquia.MONOCOLO_DEL_MAESTRO);
        SalvataggioJson salvataggio = new SalvataggioJson(file());

        salvataggio.salva(new Partita(alchimista, new GeneratoreNemiciPerZona(42), ricettario, new Mercante(42), 9));
        Alchimista caricato = salvataggio.carica().orElseThrow().getAlchimista();

        assertEquals(Set.of(Reliquia.CUORE_DI_PIOMBO, Reliquia.MONOCOLO_DEL_MAESTRO), caricato.getReliquie());
    }

    @Test
    void loStrumentoInManoSiSalvaEIlMercanteRestaUguale() {
        Alchimista alchimista = new Alchimista("Mira");
        Mercante mercante = new Mercante(42);
        Strumento strumento = mercante.getStrumentiDopo(Zona.LABORATORIO).get(1);
        alchimista.impugna(strumento);
        SalvataggioJson salvataggio = new SalvataggioJson(file());

        salvataggio.salva(new Partita(alchimista, new GeneratoreNemiciPerZona(42), ricettario, mercante, 9));
        Partita caricata = salvataggio.carica().orElseThrow();

        assertEquals(strumento.getNome(), caricata.getAlchimista().getStrumento().getNome());
        assertEquals(nomi(mercante.getStrumentiDopo(Zona.LABORATORIO)), nomi(caricata.getStrumentiInVendita()));
        assertFalse(caricata.getMercante().puoComprare(caricata.getAlchimista(),
                caricata.getAlchimista().getStrumento()));
    }

    private static List<String> nomi(List<Strumento> strumenti) {
        return strumenti.stream().map(Strumento::getNome).toList();
    }

    @Test
    void unoStrumentoSconosciutoOMancanteValeComeNessunSalvataggio() throws IOException {
        SalvataggioJson salvataggio = new SalvataggioJson(file());
        String fine = "\"reliquie\": [], \"monete\": 0, \"oggetti\": [], \"piano\": 3, \"seme\": 1}";
        String inizio = "{\"nome\": \"Mira\", \"livello\": 1, \"esperienza\": 0, \"vita\": 50, "
                + "\"reagenti\": 5, \"formule\": [], ";

        Files.writeString(file(), inizio + "\"strumento\": \"Strumento inventato\", " + fine);
        assertTrue(salvataggio.carica().isEmpty());

        Files.writeString(file(), inizio + fine);
        assertTrue(salvataggio.carica().isEmpty());
    }

    @Test
    void unaPartitaNellaCameraDelSigilloSiRicaricaConTutteLeReliquie() {
        Alchimista alchimista = new Alchimista("Mira");
        for (Reliquia reliquia : Reliquia.values()) {
            alchimista.ottieniReliquia(reliquia);
        }
        SalvataggioJson salvataggio = new SalvataggioJson(file());

        salvataggio.salva(new Partita(alchimista, new GeneratoreNemiciPerZona(42), ricettario, new Mercante(42),
                Zona.PIANO_DEL_SIGILLO));
        Partita caricata = salvataggio.carica().orElseThrow();

        assertTrue(caricata.isNellaCameraDelSigillo());
        assertEquals(Set.of(Reliquia.values()), caricata.getAlchimista().getReliquie());
    }

    @Test
    void unaReliquiaSconosciutaValeComeNessunSalvataggio() throws IOException {
        Files.writeString(file(), "{\"nome\": \"Mira\", \"livello\": 1, \"esperienza\": 0, \"vita\": 50, "
                + "\"reagenti\": 5, \"formule\": [], \"strumento\": \"Pestello di Legno\", \"reliquie\": [\"Reliquia inventata\"], \"monete\": 0, \"oggetti\": [], \"piano\": 3, \"seme\": 1}");

        assertTrue(new SalvataggioJson(file()).carica().isEmpty());
    }

    @Test
    void unSalvataggioSenzaReliquieValeComeNessunSalvataggio() throws IOException {
        Files.writeString(file(), "{\"nome\": \"Mira\", \"livello\": 1, \"esperienza\": 0, \"vita\": 50, "
                + "\"reagenti\": 5, \"formule\": [], \"strumento\": \"Pestello di Legno\", \"oggetti\": [], \"piano\": 3, \"seme\": 1}");

        assertTrue(new SalvataggioJson(file()).carica().isEmpty());
    }

    @Test
    void unSalvataggioDellaVersioneVecchiaValeComeNessunSalvataggio() throws IOException {
        Files.writeString(file(), "{\"nome\": \"Mira\", \"vita\": 50, \"reagenti\": 5, \"piano\": 3, \"seme\": 1}");

        assertTrue(new SalvataggioJson(file()).carica().isEmpty());
    }

    @Test
    void moneteEOggettiSiSalvanoESiRicaricano() {
        Alchimista alchimista = new Alchimista("Mira");
        alchimista.aggiungiMonete(35);
        Partita partita = new Partita(alchimista, new GeneratoreNemiciPerZona(42), ricettario, new Mercante(42), 5);
        Oggetto vita = partita.getMercante().trovaOggetto("Pozione di Vita");
        Oggetto reagenti = partita.getMercante().trovaOggetto("Pozione di Reagenti");
        alchimista.aggiungiOggetto(vita);
        alchimista.aggiungiOggetto(vita);
        alchimista.aggiungiOggetto(reagenti);
        SalvataggioJson salvataggio = new SalvataggioJson(file());

        salvataggio.salva(partita);
        Alchimista caricato = salvataggio.carica().orElseThrow().getAlchimista();

        assertEquals(35, caricato.getMonete());
        assertEquals(List.of("Pozione di Vita", "Pozione di Vita", "Pozione di Reagenti"),
                caricato.getInventario().stream().map(Oggetto::getNome).toList());
    }

    @Test
    void unOggettoSconosciutoOTroppiOggettiValgonoComeNessunSalvataggio() throws IOException {
        SalvataggioJson salvataggio = new SalvataggioJson(file());
        String inizio = "{\"nome\": \"Mira\", \"livello\": 1, \"esperienza\": 0, \"vita\": 50, "
                + "\"reagenti\": 5, \"formule\": [], \"strumento\": \"Pestello di Legno\", \"reliquie\": [], \"monete\": 0, ";

        Files.writeString(file(), inizio + "\"oggetti\": [\"Pozione inventata\"], \"piano\": 3, \"seme\": 1}");
        assertTrue(salvataggio.carica().isEmpty());

        Files.writeString(file(), inizio + "\"oggetti\": [\"Pozione di Vita\", \"Pozione di Vita\", "
                + "\"Pozione di Vita\", \"Pozione di Vita\"], \"piano\": 3, \"seme\": 1}");
        assertTrue(salvataggio.carica().isEmpty());
    }

    @Test
    void unSalvataggioSenzaOggettiValeComeNessunSalvataggio() throws IOException {
        Files.writeString(file(), "{\"nome\": \"Mira\", \"livello\": 1, \"esperienza\": 0, \"vita\": 50, "
                + "\"reagenti\": 5, \"formule\": [], \"strumento\": \"Pestello di Legno\", \"reliquie\": [], \"piano\": 3, \"seme\": 1}");

        assertTrue(new SalvataggioJson(file()).carica().isEmpty());
    }

    @Test
    void dopoIlCaricamentoINemiciDellaZonaSonoGliStessi() {
        Partita partita = new Partita(new Alchimista("Mira"), new GeneratoreNemiciPerZona(42), ricettario, new Mercante(42), 2);
        SalvataggioJson salvataggio = new SalvataggioJson(file());

        salvataggio.salva(partita);
        Partita caricata = salvataggio.carica().orElseThrow();

        assertEquals(partita.getCombattimento().getNemico().getNome(),
                caricata.getCombattimento().getNemico().getNome());
    }

    @Test
    void ilNuovoSalvataggioSostituisceQuelloVecchio() {
        SalvataggioJson salvataggio = new SalvataggioJson(file());
        salvataggio.salva(new Partita(new Alchimista("Mira"), new GeneratoreNemiciPerZona(1), ricettario, new Mercante(1), 3));

        salvataggio.salva(new Partita(new Alchimista("Mira"), new GeneratoreNemiciPerZona(1), ricettario, new Mercante(1), 4));

        assertEquals(4, salvataggio.carica().orElseThrow().getPiano());
    }

    @Test
    void senzaFileNonCeNessunSalvataggio() {
        assertTrue(new SalvataggioJson(file()).carica().isEmpty());
    }

    @Test
    void creaLaCartellaDelSalvataggioSeManca() {
        Path fileInSottocartella = cartella.resolve("nuova").resolve("salvataggio.json");

        new SalvataggioJson(fileInSottocartella).salva(
                new Partita(new Alchimista("Mira"), new GeneratoreNemiciPerZona(1), ricettario, new Mercante(1)));

        assertTrue(Files.exists(fileInSottocartella));
    }

    @Test
    void unFileRovinatoValeComeNessunSalvataggio() throws IOException {
        Files.writeString(file(), "questo non è JSON {");

        assertTrue(new SalvataggioJson(file()).carica().isEmpty());
    }

    @Test
    void unFileConDatiImpossibiliValeComeNessunSalvataggio() throws IOException {
        Files.writeString(file(), "{\"nome\": \"Mira\", \"livello\": 1, \"esperienza\": 0, \"vita\": 500, "
                + "\"reagenti\": 5, \"formule\": [], \"strumento\": \"Pestello di Legno\", \"reliquie\": [], \"monete\": 0, \"oggetti\": [], \"piano\": 3, \"seme\": 1}");

        assertTrue(new SalvataggioJson(file()).carica().isEmpty());
    }

    @Test
    void unFileVuotoOSenzaNomeValeComeNessunSalvataggio() throws IOException {
        SalvataggioJson salvataggio = new SalvataggioJson(file());

        Files.writeString(file(), "");
        assertTrue(salvataggio.carica().isEmpty());

        Files.writeString(file(), "{\"vita\": 50, \"reagenti\": 5, \"piano\": 3, \"seme\": 1}");
        assertTrue(salvataggio.carica().isEmpty());
    }

    @Test
    void dopoLaCancellazioneNonCeNessunSalvataggio() {
        SalvataggioJson salvataggio = new SalvataggioJson(file());
        salvataggio.salva(new Partita(new Alchimista("Mira"), new GeneratoreNemiciPerZona(1), ricettario, new Mercante(1)));

        salvataggio.cancella();

        assertTrue(salvataggio.carica().isEmpty());
        assertFalse(Files.exists(file()));
    }

    @Test
    void cancellareSenzaSalvataggioNonDaErrore() {
        assertDoesNotThrow(() -> new SalvataggioJson(file()).cancella());
    }
}
