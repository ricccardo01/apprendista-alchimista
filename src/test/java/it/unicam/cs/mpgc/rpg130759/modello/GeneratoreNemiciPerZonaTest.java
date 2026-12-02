package it.unicam.cs.mpgc.rpg130759.modello;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * Prova più semi diversi, così l'ordine mescolato cambia da una prova all'altra.
 */
class GeneratoreNemiciPerZonaTest {

    @Test
    void conLoStessoSemeINemiciSonoNelloStessoOrdine() {
        GeneratoreNemiciPerZona primo = new GeneratoreNemiciPerZona(123);
        GeneratoreNemiciPerZona secondo = new GeneratoreNemiciPerZona(123);

        for (int piano = 1; piano <= Zona.ULTIMO_PIANO; piano++) {
            assertEquals(primo.creaNemico(piano).getNome(), secondo.creaNemico(piano).getNome());
        }
        assertEquals(123, secondo.getSeme());
    }

    @Test
    void nellUltimoPianoDiOgniZonaCeIlGuardiano() {
        GeneratoreNemiciPerZona generatore = new GeneratoreNemiciPerZona(5);

        assertInstanceOf(GolemDiPiombo.class, generatore.creaNemico(4));
        assertInstanceOf(MaestroCaduto.class, generatore.creaNemico(8));
        assertInstanceOf(ChimeraDellAlambicco.class, generatore.creaNemico(12));
    }

    @Test
    void nellaCameraDelSigilloCeLOuroboros() {
        GeneratoreNemiciPerZona generatore = new GeneratoreNemiciPerZona(5);

        assertInstanceOf(Ouroboros.class, generatore.creaNemico(Zona.PIANO_DEL_SIGILLO));
    }

    /**
     * Anche se nel frattempo i nemici hanno usato il generatore casuale per scegliere
     * le mosse, i guardiani ricreati con lo stesso seme hanno lo stesso elemento:
     * dopo un caricamento il guardiano resta quello di prima.
     */
    @Test
    void conLoStessoSemeIGuardianiHannoLoStessoElemento() {
        for (long seme = 0; seme < 20; seme++) {
            GeneratoreNemiciPerZona primo = new GeneratoreNemiciPerZona(seme);
            GeneratoreNemiciPerZona secondo = new GeneratoreNemiciPerZona(seme);
            for (int turno = 0; turno < 10; turno++) {
                primo.creaNemico(1).scegliAzione();
            }
            for (int piano = 4; piano <= Zona.ULTIMO_PIANO; piano += Zona.PIANI_PER_ZONA) {
                assertEquals(primo.creaNemico(piano).getElemento(), secondo.creaNemico(piano).getElemento());
            }
            assertEquals(primo.creaNemico(Zona.PIANO_DEL_SIGILLO).getElemento(),
                    secondo.creaNemico(Zona.PIANO_DEL_SIGILLO).getElemento());
        }
    }

    @Test
    void neiPrimiTrePianiDiOgniZonaSiIncontranoTuttiITrePrincipi() {
        for (long seme = 0; seme < 20; seme++) {
            GeneratoreNemiciPerZona generatore = new GeneratoreNemiciPerZona(seme);
            for (int primoPiano = 1; primoPiano <= Zona.ULTIMO_PIANO; primoPiano += Zona.PIANI_PER_ZONA) {
                Set<Elemento> elementi = new HashSet<>();
                for (int piano = primoPiano; piano < primoPiano + 3; piano++) {
                    elementi.add(generatore.creaNemico(piano).getElemento());
                }
                assertEquals(Set.of(Elemento.ZOLFO, Elemento.MERCURIO, Elemento.SALE), elementi);
            }
        }
    }

    @Test
    void ogniVoltaCreaUnNemicoNuovoConLaVitaPiena() {
        GeneratoreNemiciPerZona generatore = new GeneratoreNemiciPerZona(1);
        Nemico primo = generatore.creaNemico(1);
        primo.subisciDanno(10);

        Nemico secondo = generatore.creaNemico(1);

        assertNotSame(primo, secondo);
        assertEquals(secondo.getVitaMassima(), secondo.getVita());
    }

    @Test
    void iNemiciComuniDellaFornaceSonoPiuForti() {
        GeneratoreNemiciPerZona generatore = new GeneratoreNemiciPerZona(7);
        for (int cantina = 1; cantina <= 3; cantina++) {
            for (int fornace = 9; fornace <= 11; fornace++) {
                assertTrue(generatore.creaNemico(fornace).getVitaMassima()
                        > generatore.creaNemico(cantina).getVitaMassima());
            }
        }
    }

    @Test
    void unPianoCheNonEsisteVieneRifiutato() {
        GeneratoreNemiciPerZona generatore = new GeneratoreNemiciPerZona(1);
        assertThrows(IllegalArgumentException.class, () -> generatore.creaNemico(0));
        assertThrows(IllegalArgumentException.class,
                () -> generatore.creaNemico(Zona.PIANO_DEL_SIGILLO + 1));
    }
}
