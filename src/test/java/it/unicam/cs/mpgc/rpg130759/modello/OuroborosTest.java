package it.unicam.cs.mpgc.rpg130759.modello;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Random;

import org.junit.jupiter.api.Test;

class OuroborosTest {
    private final Combattente attaccante = new CombattenteDiProva(Elemento.NEUTRO);

    /**
     * La forma nuova è scelta a caso, quindi il test controlla che il danno
     * corrisponda alla forma presa, qualunque sia.
     */
    @Test
    void cambiaFormaPrimaDiSubireIlColpo() {
        Ouroboros ouroboros = new Ouroboros(Elemento.ZOLFO, new Random(1));

        int danno = ouroboros.subisciColpo(10, Elemento.ZOLFO, attaccante);

        Elemento nuovaForma = ouroboros.getElemento();
        assertNotEquals(Elemento.ZOLFO, nuovaForma);
        assertEquals(Math.round(10 * Elemento.ZOLFO.moltiplicatoreContro(nuovaForma)), danno);
    }

    @Test
    void nonTieneMaiLaStessaFormaERestaSempreUnPrincipio() {
        Ouroboros ouroboros = new Ouroboros(Elemento.SALE, new Random(7));
        for (int colpo = 0; colpo < 50; colpo++) {
            Elemento formaPrima = ouroboros.getElemento();

            ouroboros.subisciColpo(1, Elemento.NEUTRO, attaccante);

            assertNotEquals(formaPrima, ouroboros.getElemento());
            assertNotEquals(Elemento.NEUTRO, ouroboros.getElemento());
        }
    }

    @Test
    void prendeLaFormaGiaDecisaEScegliePrimaQuellaDopo() {
        Ouroboros ouroboros = new Ouroboros(Elemento.MERCURIO, new Random(3));
        for (int colpo = 0; colpo < 50; colpo++) {
            Elemento annunciata = ouroboros.getProssimoElemento().orElseThrow();
            assertNotEquals(ouroboros.getElemento(), annunciata);

            ouroboros.subisciColpo(1, Elemento.NEUTRO, attaccante);

            assertEquals(annunciata, ouroboros.getElemento());
        }
    }

    @Test
    void ilVelenoNonGliFaCambiareForma() {
        Ouroboros ouroboros = new Ouroboros(Elemento.MERCURIO, new Random(1));
        ouroboros.aggiungiEffetto(new Veleno());

        ouroboros.applicaEffettiDiFineTurno();

        assertEquals(Elemento.MERCURIO, ouroboros.getElemento());
    }

    @Test
    void nonPuoEssereNeutro() {
        assertThrows(IllegalArgumentException.class, () -> new Ouroboros(Elemento.NEUTRO, new Random(1)));
    }
}
