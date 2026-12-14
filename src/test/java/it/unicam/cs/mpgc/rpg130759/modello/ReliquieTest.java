package it.unicam.cs.mpgc.rpg130759.modello;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

class ReliquieTest {
    private final Alchimista alchimista = new Alchimista("Mira");
    private final Ricettario ricettario = new Ricettario(new Random(42));

    private static Nemico nemicoCheColpisce(int danno) {
        return new NemicoComune("Nemico di prova", Elemento.SALE, 1000, 10,
                List.of(new Colpo("Colpo", 0, danno, Elemento.NEUTRO)), new Random(42));
    }

    @Test
    void ilCuoreDiPiomboLasciaUnPuntoVitaUnaVoltaSola() {
        alchimista.ottieniReliquia(Reliquia.CUORE_DI_PIOMBO);

        alchimista.subisciDanno(1000);
        assertEquals(1, alchimista.getVita());
        assertFalse(alchimista.isCuoreDiPiomboPronto());

        alchimista.subisciDanno(1000);
        assertTrue(alchimista.isSconfitto());
    }

    @Test
    void senzaIlCuoreDiPiomboUnColpoMortaleSconfigge() {
        alchimista.subisciDanno(1000);

        assertTrue(alchimista.isSconfitto());
    }

    @Test
    void ilCuoreDiPiomboNonSiConsumaConUnDannoNonMortale() {
        alchimista.ottieniReliquia(Reliquia.CUORE_DI_PIOMBO);

        alchimista.subisciDanno(30);

        assertEquals(70, alchimista.getVita());
        assertTrue(alchimista.isCuoreDiPiomboPronto());
    }

    @Test
    void ilCuoreDiPiomboSiRicarica() {
        alchimista.ottieniReliquia(Reliquia.CUORE_DI_PIOMBO);
        alchimista.subisciDanno(1000);

        alchimista.ricaricaCuoreDiPiombo();

        assertTrue(alchimista.isCuoreDiPiomboPronto());
    }

    @Test
    void nelloScontroIlCuoreDiPiomboFinisceNelRegistro() {
        alchimista.ottieniReliquia(Reliquia.CUORE_DI_PIOMBO);
        Combattimento scontro = new Combattimento(alchimista, nemicoCheColpisce(500));

        scontro.turnoAlchimista(alchimista.getAzioni().get(0));

        assertEquals(1, alchimista.getVita());
        assertFalse(scontro.isFinito());
        assertTrue(scontro.getRegistro().contains("Il Cuore di Piombo tiene in piedi Mira"));
    }

    @Test
    void conIlMonocoloLElementoDelNemicoSiVedeSubito() {
        alchimista.ottieniReliquia(Reliquia.MONOCOLO_DEL_MAESTRO);

        Combattimento scontro = new Combattimento(alchimista, nemicoCheColpisce(1));

        assertTrue(scontro.isElementoNemicoRivelato());
    }

    @Test
    void soloConIlMonocoloSiVedeLaProssimaFormaDellOuroboros() {
        Ouroboros ouroboros = new Ouroboros(Elemento.ZOLFO, new Random(1));
        Combattimento senzaMonocolo = new Combattimento(alchimista, ouroboros);
        assertTrue(senzaMonocolo.getProssimoElementoNemicoVisibile().isEmpty());

        alchimista.ottieniReliquia(Reliquia.MONOCOLO_DEL_MAESTRO);
        Combattimento conMonocolo = new Combattimento(alchimista, ouroboros);

        assertEquals(ouroboros.getProssimoElemento(), conMonocolo.getProssimoElementoNemicoVisibile());
    }

    @Test
    void ancheConIlMonocoloUnNemicoCheNonCambiaFormaNonMostraNiente() {
        alchimista.ottieniReliquia(Reliquia.MONOCOLO_DEL_MAESTRO);

        Combattimento scontro = new Combattimento(alchimista, nemicoCheColpisce(1));

        assertTrue(scontro.getProssimoElementoNemicoVisibile().isEmpty());
    }

    @Test
    void soloIGuardianiLascianoUnaReliquia() {
        assertEquals(Optional.of(Reliquia.CUORE_DI_PIOMBO), new GolemDiPiombo(Elemento.SALE).getReliquia());
        assertEquals(Optional.of(Reliquia.MONOCOLO_DEL_MAESTRO),
                new MaestroCaduto(Elemento.ZOLFO, Elemento.SALE, new Random(1)).getReliquia());
        assertEquals(Optional.of(Reliquia.AMPOLLA_DELLA_CHIMERA),
                new ChimeraDellAlambicco(Elemento.SALE, new Random(1)).getReliquia());
        assertTrue(nemicoCheColpisce(1).getReliquia().isEmpty());
    }

    @Test
    void senzaLAmpollaUnaFialaSfavorevoleFaMetaDanno() {
        CombattenteDiProva sale = new CombattenteDiProva(Elemento.SALE, 100, 0);

        new Colpo("Fiala Ardente", 0, 10, Elemento.ZOLFO).esegui(alchimista, sale);

        assertEquals(95, sale.getVita());
    }

    @Test
    void conLAmpollaUnaFialaSfavorevoleFaIlDannoPieno() {
        alchimista.ottieniReliquia(Reliquia.AMPOLLA_DELLA_CHIMERA);
        CombattenteDiProva sale = new CombattenteDiProva(Elemento.SALE, 100, 0);

        new Colpo("Fiala Ardente", 0, 10, Elemento.ZOLFO).esegui(alchimista, sale);

        assertEquals(90, sale.getVita());
    }

    @Test
    void lAmpollaNonToglieIlDoppioDanno() {
        alchimista.ottieniReliquia(Reliquia.AMPOLLA_DELLA_CHIMERA);
        CombattenteDiProva mercurio = new CombattenteDiProva(Elemento.MERCURIO, 100, 0);

        new Colpo("Fiala Ardente", 0, 10, Elemento.ZOLFO).esegui(alchimista, mercurio);

        assertEquals(80, mercurio.getVita());
    }

    @Test
    void lAmpollaNonAiutaINemici() {
        alchimista.ottieniReliquia(Reliquia.AMPOLLA_DELLA_CHIMERA);
        CombattenteDiProva sale = new CombattenteDiProva(Elemento.SALE, 100, 0);

        new Colpo("Fiala Ardente", 0, 10, Elemento.ZOLFO).esegui(new CombattenteDiProva(Elemento.ZOLFO), sale);

        assertEquals(95, sale.getVita());
    }

    @Test
    void battendoIlGuardianoLAlchimistaOttieneLaSuaReliquia() {
        Partita partita = new Partita(alchimista, new GeneratoreNemiciPerZona(42), ricettario, new Mercante(42), 4);
        partita.getCombattimento().getNemico().subisciDanno(1000);

        partita.passaAlPianoSuccessivo();

        assertEquals(Set.of(Reliquia.CUORE_DI_PIOMBO), alchimista.getReliquie());
    }

    @Test
    void battendoUnNemicoComuneNonSiOttieneNiente() {
        Partita partita = new Partita(alchimista, new GeneratoreNemiciPerZona(42), ricettario, new Mercante(42));
        partita.getCombattimento().getNemico().subisciDanno(1000);

        partita.passaAlPianoSuccessivo();

        assertTrue(alchimista.getReliquie().isEmpty());
    }

    @Test
    void scendendoDiPianoIlCuoreDiPiomboTornaPronto() {
        alchimista.ottieniReliquia(Reliquia.CUORE_DI_PIOMBO);
        Partita partita = new Partita(alchimista, new GeneratoreNemiciPerZona(42), ricettario, new Mercante(42));
        alchimista.subisciDanno(1000);
        partita.getCombattimento().getNemico().subisciDanno(1000);

        partita.passaAlPianoSuccessivo();

        assertTrue(alchimista.isCuoreDiPiomboPronto());
    }

    @Test
    void unaReliquiaSiTrovaDalSuoNome() {
        assertEquals(Reliquia.MONOCOLO_DEL_MAESTRO, Reliquia.trova("Monocolo del Maestro"));
        assertThrows(IllegalArgumentException.class, () -> Reliquia.trova("Reliquia inventata"));
    }
}
