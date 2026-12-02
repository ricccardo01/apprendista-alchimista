package it.unicam.cs.mpgc.rpg130759.modello;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Random;

import org.junit.jupiter.api.Test;

class GuardianiTest {
    /** Chi lancia i colpi nei test: senza poteri, quindi con il moltiplicatore normale. */
    private final Combattente attaccante = new CombattenteDiProva(Elemento.NEUTRO);

    @Test
    void ilGolemAttaccaUnTurnoSiEUnoNo() {
        GolemDiPiombo golem = new GolemDiPiombo(Elemento.SALE);

        assertEquals("Pugno di Piombo", golem.scegliAzione().getNome());
        assertEquals("Riposo", golem.scegliAzione().getNome());
        assertEquals("Pugno di Piombo", golem.scegliAzione().getNome());
    }

    @Test
    void ilRiposoNonFaNiente() {
        GolemDiPiombo golem = new GolemDiPiombo(Elemento.SALE);
        Alchimista alchimista = new Alchimista("Alchimista");

        golem.usa(new Attesa("Riposo"), alchimista);

        assertEquals(100, alchimista.getVita());
        assertEquals(70, golem.getVita());
    }

    @Test
    void ilMaestroCambiaElementoEColpisceDiPiuAMetaVita() {
        MaestroCaduto maestro = new MaestroCaduto(Elemento.ZOLFO, Elemento.SALE, new Random(1));

        maestro.subisciDanno(39);
        assertEquals(Elemento.ZOLFO, maestro.getElemento());
        assertEquals(10, maestro.potenziaDanno(10));

        maestro.subisciDanno(1);
        assertEquals(40, maestro.getVita());
        assertEquals(Elemento.SALE, maestro.getElemento());
        assertEquals(15, maestro.potenziaDanno(10));
    }

    @Test
    void ancheIlVelenoPortaIlMaestroAllaSecondaFase() {
        MaestroCaduto maestro = new MaestroCaduto(Elemento.ZOLFO, Elemento.SALE, new Random(1));
        maestro.subisciDanno(38);
        maestro.aggiungiEffetto(new Veleno());

        maestro.applicaEffettiDiFineTurno();

        assertEquals(Elemento.SALE, maestro.getElemento());
    }

    @Test
    void ilMaestroSconfittoNonCambiaElemento() {
        MaestroCaduto maestro = new MaestroCaduto(Elemento.ZOLFO, Elemento.SALE, new Random(1));

        maestro.subisciDanno(80);

        assertEquals(Elemento.ZOLFO, maestro.getElemento());
    }

    @Test
    void ilMaestroDeveCambiareElementoNellaSecondaFase() {
        assertThrows(IllegalArgumentException.class,
                () -> new MaestroCaduto(Elemento.ZOLFO, Elemento.ZOLFO, new Random(1)));
    }

    @Test
    void laChimeraPrendeLElementoDelColpoDopoAverloSubito() {
        ChimeraDellAlambicco chimera = new ChimeraDellAlambicco(Elemento.ZOLFO, new Random(1));

        int danno = chimera.subisciColpo(10, Elemento.SALE, attaccante);

        assertEquals(20, danno);
        assertEquals(Elemento.SALE, chimera.getElemento());
        assertEquals(10, chimera.subisciColpo(10, Elemento.SALE, attaccante));
    }

    @Test
    void iColpiNeutriNonCambianoLaChimera() {
        ChimeraDellAlambicco chimera = new ChimeraDellAlambicco(Elemento.MERCURIO, new Random(1));

        chimera.subisciColpo(10, Elemento.NEUTRO, attaccante);

        assertEquals(Elemento.MERCURIO, chimera.getElemento());
    }

    @Test
    void ilColpoInnatoSegueLElementoDelMomentoDiChiLoUsa() {
        ChimeraDellAlambicco chimera = new ChimeraDellAlambicco(Elemento.MERCURIO, new Random(1));
        Azione artigli = new ColpoInnato("Artigli", 0, 10);
        CombattenteDiProva bersaglio = new CombattenteDiProva(Elemento.SALE, 100, 0);

        artigli.esegui(chimera, bersaglio);
        assertEquals(80, bersaglio.getVita());

        chimera.subisciColpo(1, Elemento.ZOLFO, attaccante);
        artigli.esegui(chimera, bersaglio);
        assertEquals(75, bersaglio.getVita());
    }

    @Test
    void girandoLeFialeNelVersoGiustoLaChimeraSubisceSempreIlDoppio() {
        ChimeraDellAlambicco chimera = new ChimeraDellAlambicco(Elemento.ZOLFO, new Random(1));

        assertEquals(20, chimera.subisciColpo(10, Elemento.SALE, attaccante));
        assertEquals(20, chimera.subisciColpo(10, Elemento.MERCURIO, attaccante));
        assertEquals(20, chimera.subisciColpo(10, Elemento.ZOLFO, attaccante));
    }
}
