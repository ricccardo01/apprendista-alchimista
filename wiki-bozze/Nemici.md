# Nemici

Nelle rovine vivono gli esperimenti falliti del maestro: animali trasformati e creature nate dai suoi lavori. Ogni zona ha tre nemici comuni, uno per principio, e ognuno si trova in un posto dove avrebbe senso incontrarlo.

Il nome non dice l'elemento, e all'inizio dello scontro non lo dice nemmeno la grafica. Chi gioca può intuirlo dai danni delle proprie fiale, oppure lo scopre dopo la prima mossa del nemico: da quel momento il riquadro del nemico prende il colore del suo elemento.

## Cantine (piani 1-3)

I magazzini bui e umidi sotto il laboratorio.

| Nemico | Elemento | Perché si trova qui |
|---|---|---|
| Ombra di Fuliggine | Zolfo | Nelle cantine il maestro teneva il carbone per la fornace. L'ombra è nata dalla polvere di carbone e dal fumo delle canne fumarie. |
| Verme Cieco | Mercurio | Vive nella terra umida, al buio, e ha perso gli occhi. |
| Ragno Bianco | Sale | Vive tra i barili dei cibi conservati sotto sale ed è coperto di cristalli. |

## Laboratorio (piani 5-7)

Le stanze degli esperimenti.

| Nemico | Elemento | Perché si trova qui |
|---|---|---|
| Cane a Due Teste | Zolfo | Il cane del maestro, usato per un esperimento finito male. |
| Omuncolo | Mercurio | Il piccolo uomo artificiale nato in un'ampolla. Gli scritti attribuiti a Paracelso, da cui vengono anche i tre principi, parlano dell'omuncolo. |
| Manichino di Gesso | Sale | Il modello su cui il maestro studiava il corpo umano, animato per errore. Il gesso è un sale (solfato di calcio). |

## Fornace (piani 9-11)

Le profondità, vicino alla Camera del Sigillo.

| Nemico | Elemento | Perché si trova qui |
|---|---|---|
| Divoratore di Cenere | Zolfo | Si nutre di quello che resta nella fornace. |
| Apprendista Corrotto | Mercurio | Un altro allievo del maestro, impazzito per i vapori di mercurio respirati vicino alla fornace. |
| Mummia di Sale | Sale | Il maestro conservava sotto sale i corpi degli esperimenti più vecchi, vicino alla porta sigillata. |

Nel codice sono tutti oggetti della classe `NemicoComune`: cambiano nome, elemento, vita, reagenti e mosse.

Nei primi tre piani di una zona incontro tutti e tre i nemici, ma l'ordine cambia a ogni partita. Il quarto piano di ogni zona è del guardiano.

## Guardiani (piani 4, 8 e 12)

Ogni zona finisce con un guardiano, più forte dei nemici comuni e con un comportamento tutto suo. Vincere contro un guardiano dà il doppio dell'esperienza. Anche l'elemento dei guardiani non si vede all'inizio: viene scelto a caso all'inizio della partita, quindi cambia da una partita all'altra.

| Guardiano | Zona | Vita | Reagenti | Mosse (danno) | Comportamento |
|---|---|---|---|---|---|
| Golem di Piombo | Cantine | 70 | 0 | Pugno di Piombo (16), Riposo | Attacca un turno sì e uno no, cominciando dal pugno. |
| Maestro Caduto | Laboratorio | 80 | 10 | Colpo di Bastone (10), Formula Proibita (16, costa 6) | A metà vita o meno cambia elemento e i suoi colpi fanno una volta e mezza il danno. |
| Chimera dell'Alambicco | Fornace | 95 | 10 | Artigli (12), Soffio dell'Alambicco (18, costa 6) | Dopo ogni fiala che la colpisce prende l'elemento di quella fiala. |

- **Golem di Piombo**: un vecchio golem che il maestro usava per spostare i barili più pesanti. È di piombo, il metallo più lento: per questo dopo ogni pugno deve riposare.
- **Maestro Caduto**: il maestro stesso, trasformato dai suoi esperimenti. A metà dello scontro perde il controllo e cambia natura.
- **Chimera dell'Alambicco**: una creatura nata dentro un alambicco, fatta dei resti di tutte le sostanze che ci sono passate. Assorbe quello che le lanci.

I colpi del Maestro e della Chimera hanno sempre l'elemento che il guardiano ha in quel momento. I numeri sono provvisori.

Quando vengono sconfitti, il Golem lascia il Cuore di Piombo, il Maestro il Monocolo del Maestro e la Chimera l'Ampolla della Chimera.

## Camera del Sigillo (piano 13)

Sotto la Fornace c'è la Camera del Sigillo, chiusa da una porta che si apre con le tre reliquie. Dentro c'è solo l'Ouroboros, il nemico finale: batterlo vuol dire vincere la partita.

| Nemico | Vita | Reagenti | Mosse (danno) | Comportamento |
|---|---|---|---|---|
| Ouroboros | 100 | 12 | Morso della Coda (12), Stretta delle Spire (18, costa 6) | Ogni volta che viene colpito cambia forma, a caso, appena prima che il colpo arrivi. La forma dopo è già decisa e chi ha il Monocolo del Maestro la vede. |

- **Ouroboros**: il serpente che si morde la coda, il simbolo alchemico del ciclo che ricomincia sempre. Non resta mai uguale: la forma che vedi è quella che sta per lasciare.

La forma iniziale è uno dei tre principi, scelto a caso all'inizio della partita. I numeri sono provvisori.

## Numeri e mosse

Ogni nemico ha 10 reagenti, una mossa gratuita e una mossa forte che costa 6 reagenti. Tutte e due le mosse sono del suo elemento. I numeri sono provvisori.

| Nemico | Vita | Mossa gratuita (danno) | Mossa forte (danno) |
|---|---|---|---|
| Ombra di Fuliggine | 28 | Artiglio di Fumo (6) | Nube di Fuliggine (9) |
| Verme Cieco | 34 | Morso (5) | Stretta (9) |
| Ragno Bianco | 30 | Morso (5) | Puntura (10) |
| Cane a Due Teste | 45 | Morso (8) | Doppio Morso (14) |
| Omuncolo | 40 | Graffio (7) | Vapore di Mercurio (13) |
| Manichino di Gesso | 50 | Pugno (7) | Schianto (12) |
| Divoratore di Cenere | 60 | Morso Rovente (11) | Fiammata (17) |
| Apprendista Corrotto | 55 | Fiala Rubata (10) | Mercurio Bollente (17) |
| Mummia di Sale | 65 | Colpo di Bende (10) | Sale negli Occhi (16) |
