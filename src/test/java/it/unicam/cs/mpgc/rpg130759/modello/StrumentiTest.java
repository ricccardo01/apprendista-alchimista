package it.unicam.cs.mpgc.rpg130759.modello;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class StrumentiTest {
    private final Alchimista alchimista = new Alchimista("Alchimista");
    private final Mercante mercante = new Mercante(7);

    @Test
    void unoStrumentoConPrezzoNegativoVieneRifiutato() {
        assertThrows(IllegalArgumentException.class, () -> new Strumento("Strano", 5, Elemento.NEUTRO, -1));
    }

    @Test
    void laDescrizioneDelloStrumentoVieneDaiSuoiNumeri() {
        assertEquals("8 danni (Sale)", mercante.trovaStrumento("Guanti di Salgemma").getDescrizione());
    }

    @Test
    void conLoStessoSemeIlMercanteProponeGliStessiStrumenti() {
        Mercante uguale = new Mercante(7);
        for (Zona zona : Zona.values()) {
            List<String> nomi = mercante.getStrumentiDopo(zona).stream().map(Strumento::getNome).toList();
            List<String> nomiUguale = uguale.getStrumentiDopo(zona).stream().map(Strumento::getNome).toList();
            assertEquals(nomi, nomiUguale);
        }
    }

    @Test
    void inUnaPartitaOgniStrumentoCompareUnaVoltaSola() {
        List<Strumento> tutti = new ArrayList<>();
        for (Zona zona : Zona.values()) {
            assertEquals(2, mercante.getStrumentiDopo(zona).size());
            tutti.addAll(mercante.getStrumentiDopo(zona));
        }
        Set<Strumento> senzaDoppioni = new HashSet<>(tutti);
        assertEquals(tutti.size(), senzaDoppioni.size());
    }

    @Test
    void semiDiversiCambianoLOrdineDegliStrumenti() {
        Set<List<String>> primeVisite = new HashSet<>();
        for (long seme = 0; seme < 20; seme++) {
            primeVisite.add(new Mercante(seme).getStrumentiDopo(Zona.CANTINE).stream()
                    .map(Strumento::getNome).toList());
        }
        assertTrue(primeVisite.size() > 1);
    }

    @Test
    void comprareUnoStrumentoCambiaLAttaccoBase() {
        Strumento strumento = mercante.getStrumentiDopo(Zona.CANTINE).get(0);
        alchimista.aggiungiMonete(100);

        mercante.vendiStrumento(strumento, Zona.CANTINE, alchimista);

        assertSame(strumento, alchimista.getStrumento());
        assertEquals(100 - strumento.getPrezzo(), alchimista.getMonete());
        Azione attaccoBase = alchimista.getAzioni().get(0);
        assertEquals("Attacco con " + strumento.getNome(), attaccoBase.getNome());
        assertEquals(strumento.getDescrizione(), attaccoBase.getDescrizione());
    }

    @Test
    void ilNuovoStrumentoColpisceConIlSuoDannoEIlSuoElemento() {
        Strumento pinze = mercante.trovaStrumento("Pinze Roventi");
        alchimista.impugna(pinze);
        CombattenteDiProva bersaglio = new CombattenteDiProva(Elemento.MERCURIO, 50, 0);

        alchimista.usa(alchimista.getAzioni().get(0), bersaglio);

        assertEquals(50 - 8 * 2, bersaglio.getVita());
    }

    @Test
    void senzaMoneteOConLoStrumentoGiaInManoNonSiCompra() {
        Strumento strumento = mercante.getStrumentiDopo(Zona.CANTINE).get(0);
        assertFalse(mercante.puoComprare(alchimista, strumento));
        assertThrows(IllegalStateException.class,
                () -> mercante.vendiStrumento(strumento, Zona.CANTINE, alchimista));

        alchimista.aggiungiMonete(200);
        mercante.vendiStrumento(strumento, Zona.CANTINE, alchimista);
        assertFalse(mercante.puoComprare(alchimista, strumento));
        assertThrows(IllegalStateException.class,
                () -> mercante.vendiStrumento(strumento, Zona.CANTINE, alchimista));
    }

    @Test
    void unoStrumentoDiUnAltraVisitaNonSiCompra() {
        Strumento dellaFornace = mercante.getStrumentiDopo(Zona.FORNACE).get(0);
        alchimista.aggiungiMonete(200);

        assertThrows(IllegalArgumentException.class,
                () -> mercante.vendiStrumento(dellaFornace, Zona.CANTINE, alchimista));
        assertThrows(IllegalArgumentException.class, () -> mercante.trovaStrumento("Strumento inventato"));
    }
}
