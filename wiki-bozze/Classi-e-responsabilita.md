# Classi e responsabilità

Qui descrivo le classi del progetto, divise per package. Aggiorno la pagina ogni volta che aggiungo una classe.

## Package `modello`

### `Elemento` (enum)

Rappresenta i tre principi di Paracelso (Zolfo, Mercurio, Sale) più l'elemento neutro, e contiene la regola dei vantaggi:

- Zolfo prevale su Mercurio, Mercurio su Sale, Sale su Zolfo;
- chi prevale fa il doppio del danno, chi colpisce un elemento che lo batte ne fa la metà;
- Neutro fa e subisce sempre danno normale.

Le altre classi usano un solo metodo pubblico, `moltiplicatoreContro(bersaglio)`, che restituisce 2, 0,5 oppure 1. Ho tenuto privato il metodo che decide chi prevale su chi: è un dettaglio interno e posso cambiarlo senza toccare il resto del programma.

Ho messo la regola in un unico posto così il combattimento e le formule chiedono a `Elemento` quanto vale un colpo e non ripetono la logica. Per aggiungere un nuovo elemento basta aggiungere un valore all'enum e il suo caso nello switch; se dimentico il caso, il compilatore me lo segnala.

Ogni elemento ha anche il suo nome da mostrare (`getNome()`, per esempio "Zolfo"). Prima il nome stava nella grafica, ma servivano anche le descrizioni delle mosse, che sono nel modello: l'ho spostato qui perché fa parte del contenuto del gioco, come i nomi delle formule.

### `Combattente` (classe astratta)

È la base comune dell'alchimista e dei nemici: tiene nome, elemento, punti vita e reagenti. Ho scelto una classe astratta perché nel gioco non esiste un combattente generico, esistono solo personaggi concreti.

La vita cambia solo con `subisciDanno` e `cura`, i reagenti solo con `consumaReagenti` e `recuperaReagenti`. Così restano sempre tra 0 e il massimo, e le sottoclassi non ripetono i controlli. Il costruttore rifiuta nome o elemento null, una vita massima non positiva e reagenti negativi.

All'inizio avevo messo i reagenti solo nell'alchimista. Poi mi sono accorto che le azioni ricevono un `Combattente` qualsiasi: per far pagare una formula o per far recuperare reagenti con la Distillazione avrei dovuto chiedere "sei un alchimista?" con `instanceof`, e ogni nuovo tipo di combattente mi avrebbe costretto a cambiare quei controlli. Ho spostato i reagenti in `Combattente`. Ora anche un nemico può avere mosse che costano reagenti.

All'inizio l'elemento era fisso (`final`). Con i guardiani ho aggiunto `cambiaElemento`, che è `protected`: lo possono usare solo le sottoclassi, come il Maestro Caduto, la Chimera dell'Alambicco e l'Ouroboros, e non la grafica.

Due metodi collegano il combattente alle azioni:

- `subisciColpo(danno, elemento, attaccante)` applica il moltiplicatore tra l'elemento del colpo e quello del combattente, poi toglie la vita. Tengo il calcolo qui e le azioni non lo ripetono. Il moltiplicatore lo chiede a chi attacca, con `moltiplicatoreDeiColpi` (`protected`): di base è quello normale degli elementi, ma chi ha un potere sui suoi colpi lo riscrive. Lo fa l'alchimista con l'Ampolla della Chimera. All'inizio `subisciColpo` non sapeva chi attaccava. Per l'Ampolla potevo aggiungere un controllo nel combattimento ("se l'alchimista ha l'Ampolla, rifai il conto"), ma così la regola del danno sarebbe finita in due posti.
- `usa(azione, bersaglio)` paga il costo dell'azione e poi la esegue. Se i reagenti non bastano lancia un'eccezione e non succede niente, quindi la grafica chiede prima al combattimento se la mossa si può usare (`puoUsare`).

Il combattente tiene anche la lista degli effetti che ha addosso (`getEffetti()`, non modificabile da fuori). `aggiungiEffetto` sostituisce un effetto con lo stesso nome invece di sommarlo: due Veleni non fanno il doppio, il secondo fa solo ricominciare il conto dei turni. Gli effetti entrano in gioco in quattro punti, e il combattente chiede a ognuno se vuole cambiare qualcosa:

- in `subisciColpo`, dopo il moltiplicatore dell'elemento (Corazza di Sale);
- in `potenziaDanno`, che le azioni chiamano prima di colpire (Catalizzatore);
- in `applicaEffettiDiFineTurno`, che il combattimento chiama alla fine di ogni turno (Veleno);
- in `puoAgire`, che dice se un effetto blocca la mossa (Pietrificazione).

Il metodo astratto `getAzioni()` restituisce le mosse che il combattente conosce. Lo dichiaro qui ma non lo scrivo: l'alchimista e i nemici prendono le mosse da posti diversi, quindi ogni sottoclasse lo scrive a modo suo. Il combattimento potrà chiedere le mosse a qualsiasi combattente senza sapere di che tipo è. La lista che restituisco non si può modificare da fuori, così nessuno aggiunge mosse di nascosto.

### `Alchimista`

È il personaggio del giocatore. Eredita da `Combattente` vita e reagenti e aggiunge lo strumento che impugna. Comincia con il Pestello di Legno (6 danni, Neutro) e lo cambia con `impugna(strumento)` quando ne compra uno dal mercante. Ha elemento Neutro, 100 di vita e 20 reagenti. Con l'elemento Neutro subisce danno normale da tutti i principi. I numeri sono provvisori e li rivedrò nel bilanciamento.

All'inizio conosce cinque mosse: l'attacco con il pestello, la Distillazione e una formula per ogni principio (Fiala Ardente di Zolfo, Nebbia Mercuriale di Mercurio, Polvere Cristallizzante di Sale). Le tre formule costano 5 reagenti e fanno 10 di danno. Avendo un elemento per tipo, posso sfruttare il vantaggio contro qualsiasi nemico fin dal primo piano.

Le altre formule le impara salendo di livello. Ogni scontro vinto dà punti esperienza (vedi `Zona`). Per salire dal livello 1 al 2 servono 100 punti, dal 2 al 3 altri 150, dal 3 al 4 altri 200: la soglia cresce di 50 a ogni livello. I punti in più restano per il livello dopo. A ogni livello la vita massima cresce di 10 e i reagenti massimi di 3. Anche la vita e i reagenti che ha in quel momento crescono della stessa quantità, ma non c'è una cura completa: altrimenti la Distillazione e il recupero tra i piani conterebbero meno. Per alzare i massimi uso `aumentaMassimi` di `Combattente`, che è `protected`: lo possono chiamare solo le sottoclassi, non la grafica.

L'alchimista conosce al massimo 5 formule, oltre all'attacco base e alla Distillazione che ha sempre. `impara(formula)` ne aggiunge una se c'è spazio; quando è pieno, `sostituisci(vecchia, nuova)` dimentica una formula e mette la nuova al suo posto. Non si può imparare due volte la stessa formula. Ho messo un limite perché ogni scelta conti: tenere tutte le formule renderebbe inutile decidere. `getAzioni()` restituisce l'attacco base, la Distillazione e poi le formule, in una lista che non si può modificare da fuori.

Un secondo costruttore riceve tutti i dati salvati (nome, livello, esperienza, vita, reagenti e formule) e li controlla come farebbe il gioco: un salvataggio con valori impossibili non crea nessun alchimista.

L'alchimista tiene anche le reliquie dei guardiani sconfitti, in un `EnumSet` (un insieme pensato per gli enum: niente doppioni). `ottieniReliquia` ne aggiunge una, `haReliquia` dice se ce l'ha. Il potere del Cuore di Piombo sta qui, perché riguarda la vita dell'alchimista: riscrivo `subisciDanno` e, se il danno lo sconfiggerebbe e il Cuore è pronto, lo lascio con 1 punto vita e segno il Cuore come usato. Ho scelto `subisciDanno` per lo stesso motivo del Maestro Caduto: ogni modo di perdere vita passa da lì. `ricaricaCuoreDiPiombo()` lo rende di nuovo pronto; lo chiama `Partita` a ogni nuovo piano, così vale una volta per scontro.

L'alchimista ha anche le monete e un inventario di al massimo 3 oggetti (`MASSIMO_OGGETTI`). `aggiungiMonete`, `spendiMonete` e `haMonete` gestiscono le monete (spenderne più di quelle che ha lancia un'eccezione, come con i reagenti). `aggiungiOggetto` mette un oggetto nell'inventario se c'è posto, `usaOggetto(oggetto, bersaglio)` lo toglie e lo usa. Lo stesso oggetto può comparire più volte nella lista, una per ogni copia: due Pozioni di Vita sono lo stesso oggetto messo due volte, e va bene perché una pozione non cambia mai. Ho messo un limite perché senza si potrebbero accumulare pozioni per tutta la partita e arrivare all'Ouroboros con una scorta che rende lo scontro facile.

La classe è `final`, cioè non si può estendere. Il costruttore per i salvataggi usa metodi come `subisciDanno` e `impara`: se una sottoclasse li riscrivesse, verrebbero eseguiti prima che la sottoclasse abbia finito di costruirsi. Il compilatore, con tutti gli avvisi attivi, lo segnalava (avviso "this-escape"). Se un giorno servissero alchimisti diversi (per esempio le scuole alchemiche), si potrà togliere `final` e riorganizzare il costruttore.

Il nome lo sceglie chi gioca e deve avere da 1 a 10 caratteri. Il controllo è nel costruttore: un alchimista con un nome vuoto o troppo lungo non viene creato. La grafica impedisce già di scrivere più di 10 caratteri, ma la regola sta nel modello perché vale per qualsiasi interfaccia.

Un secondo costruttore ricrea l'alchimista con la vita e i reagenti di una partita salvata. Anche qui controllo i valori: con la vita a 0, oppure con più vita o più reagenti del massimo, l'alchimista non viene creato.

### `Azione` (interfaccia)

Una mossa che un combattente fa nel suo turno: ha un nome, un costo in reagenti e il metodo `esegui(chi, bersaglio)`. La uso sia per l'alchimista sia per i nemici. Per aggiungere una mossa scrivo una nuova classe che implementa `Azione` e il combattimento la userà senza modifiche.

Ogni azione ha anche una descrizione (`getDescrizione()`), che il giocatore legge quando sceglie una formula nuova o quando tiene il mouse su un pulsante dello scontro. La descrizione è costruita con i numeri veri della mossa, per esempio "10 danni (Zolfo)" oppure "4 danni (Zolfo), poi il bersaglio perde 4 punti vita a fine turno per 3 turni": quando cambierò i numeri al bilanciamento, le descrizioni si aggiorneranno da sole. Ogni classe scrive la sua, quindi la grafica non deve sapere che tipo di mossa ha davanti. Le sottoclassi di `Colpo` riusano la descrizione del colpo (`super.getDescrizione()`) e aggiungono solo la loro parte.

`esegui` non paga il costo: lo paga `Combattente.usa`. Così ogni azione si occupa solo del suo effetto e non devo ripetere il pagamento in ogni classe.

`getUsiPerScontro()` dice quante volte l'azione si può usare in uno scontro. È un metodo `default`, cioè ha già un corpo nell'interfaccia: restituisce `SENZA_LIMITE` e le azioni senza limite non devono scriverlo. Solo chi ha un limite lo riscrive, per ora la Distillazione. Così ho aggiunto il limite senza toccare le altre azioni.

### `Strumento`

L'attrezzo che l'alchimista tiene in mano: nome, danno ed elemento dell'attacco base, più il prezzo dal mercante. Uno strumento senza elemento usa Neutro, così non devo gestire valori null. `getDescrizione()` restituisce danno ed elemento ("9 danni (Neutro)"): la usano l'attacco base e il negozio, così la frase è scritta in un posto solo. Gli strumenti cambiano solo nei numeri, quindi sono oggetti della stessa classe, come le pozioni.

### `AttaccoBase`

Il colpo con lo strumento. Non costa niente e usa danno ed elemento dello strumento che riceve nel costruttore. Quando l'alchimista cambia strumento, `Alchimista.impugna` crea un attacco base nuovo: l'attacco base non cambia mai il suo strumento.

### `AzioneConCosto` (classe astratta)

Molte azioni ricevono nome e costo dal costruttore e li controllano allo stesso modo: il nome è obbligatorio e il costo non può essere negativo. All'inizio queste righe erano copiate in `Colpo`, `ColpoInnato`, `ColpoInstabile`, `Preparazione` e `Attesa`. Le ho spostate in questa classe astratta, che implementa `Azione` e tiene nome e costo con i loro getter. Le sottoclassi scrivono solo cosa fa l'azione (`esegui`) e come si descrive (`getDescrizione`). Se un giorno cambia un controllo, per esempio un costo massimo, lo cambio in un posto solo.

È una classe astratta e non un'altra interfaccia perché contiene dati (i due campi) e codice comune, come `Effetto`. Non tutte le azioni la usano: `AttaccoBase`, `Distillazione` e `Trasmutazione` hanno nome e costo fissi, scritti nella classe, e implementano `Azione` direttamente. Per il gioco non c'è differenza: il combattimento conosce solo `Azione`.

### `Colpo`

Una mossa che colpisce il bersaglio con un danno di un elemento. Le mosse che cambiano solo nei numeri (nome, costo, danno, elemento) sono oggetti diversi di questa stessa classe e non classi separate: per esempio la Fiala Ardente dell'alchimista o il morso di un nemico.

Prima la classe si chiamava `LancioFiala`. Quando ho scritto i nemici mi sono accorto che anche i loro attacchi funzionano allo stesso modo, ma chiamare "lancio di una fiala" il morso di un verme era sbagliato. Ho rinominato la classe e l'ho riusata invece di scriverne una copia.

Prima di colpire, il colpo chiede a chi lo usa `potenziaDanno(danno)`, così un Catalizzatore attivo raddoppia il danno. Lo fa anche `AttaccoBase`.

### `ColpoConEffetto`

Un `Colpo` che, oltre al danno, lascia un effetto sul bersaglio: Veleno Sulfureo (Zolfo, 4 di danno più il Veleno, costa 5) e Cristalli Pietrificanti (Sale, 5 di danno più la Pietrificazione, costa 7). È una sottoclasse di `Colpo`: fa il colpo normale con `super.esegui` e poi aggiunge l'effetto. Se il bersaglio è già sconfitto l'effetto non serve e non lo aggiungo.

Il costruttore non riceve un effetto ma un `Supplier<Effetto>`, cioè una piccola funzione che crea un effetto nuovo ogni volta che la chiamo (per esempio `() -> new Veleno()`). Mi serve perché un effetto conta i suoi turni: se usassi sempre lo stesso oggetto, il secondo lancio riceverebbe un veleno già a metà.

### `Preparazione`

Una mossa che non tocca il bersaglio: chi la usa applica un effetto a se stesso. La usano Corazza di Sale (costa 5) e Catalizzatore (costa 3). Anche questa riceve un `Supplier<Effetto>`, per lo stesso motivo.

### Formule speciali: `ColpoAssorbente`, `ColpoConRinculo`, `ColpoInstabile`

Sono le formule che non cambiano solo nei numeri ma si comportano in modo diverso, per questo hanno una classe ciascuna. Ho dato alle classi un nome generico e non quello della formula, perché un giorno potrebbe usarle anche un nemico. I numeri sono provvisori:

| Classe | Formula | Costo | Cosa fa |
|---|---|---|---|
| `ColpoAssorbente` | Sanguisuga d'Argento (Mercurio) | 6 | 8 di danno; chi la usa recupera metà della vita tolta al bersaglio, arrotondata per difetto |
| `ColpoConRinculo` | Esplosione di Zolfo (Zolfo) | 8 | 18 di danno; chi la usa perde 5 punti vita |
| `ColpoInstabile` | Mercurio Instabile (Mercurio) | 5 | danno a caso tra 2 e 20, in media 11 |

`ColpoAssorbente` e `ColpoConRinculo` sono sottoclassi di `Colpo`: fanno il colpo normale con `super.esegui` e poi aggiungono la loro parte. La Sanguisuga calcola la cura dalla vita che il bersaglio ha perso davvero, quindi contro un nemico protetto dalla Corazza recupera meno.

Il rinculo dell'Esplosione non fa mai scendere sotto 1 punto vita. Così chi la usa non può cadere nello stesso momento del nemico, e vale ancora la regola che in uno scontro non possono essere sconfitti tutti e due. Usarla con poca vita resta comunque un rischio, perché poi basta un colpo del nemico.

`ColpoInstabile` invece non è un `Colpo` (estende `AzioneConCosto`), perché in `Colpo` il danno è un numero fisso. Riceve un `Random` nel costruttore, come `NemicoComune`: nei test posso passarne uno con un seme fisso. Il danno estratto passa comunque da `potenziaDanno`, quindi il Catalizzatore lo raddoppia come tutti gli altri colpi. Il valore casuale non va salvato, perché si salva solo tra un piano e l'altro e mai durante uno scontro.

### `Effetto` (classe astratta)

Qualcosa che resta addosso a un combattente per alcuni turni. Ha un nome e i turni che gli restano. Alla fine di ogni turno `fineTurno` fa agire l'effetto e toglie un turno; quando arriva a zero l'effetto è scaduto e il combattente lo toglie.

Nel progetto iniziale `Effetto` era un'interfaccia. L'ho fatta diventare una classe astratta perché tutti gli effetti contano i turni nello stesso modo: così il conteggio è scritto una volta sola. `fineTurno` è `final`: le sottoclassi non possono cambiare il conteggio, possono solo dire cosa succede in quel momento riscrivendo `allaFineDelTurno`.

La classe ha quattro metodi che di base non fanno niente: `allaFineDelTurno`, `modificaDannoSubito`, `modificaDannoInflitto` e `impedisceDiAgire`. Ogni effetto riscrive solo quello che gli interessa. Per aggiungere un effetto nuovo scrivo una sottoclasse e non modifico né `Combattente` né `Combattimento`.

L'unico metodo astratto è `getDescrizione()`: ogni effetto deve dire cosa fa, con una frase che comincia dal verbo (per esempio "perde 4 punti vita a fine turno per 3 turni"). Così `ColpoConEffetto` la attacca dopo "poi il bersaglio" e `Preparazione` dopo "Chi la usa". Per leggerla, queste due classi creano un effetto nuovo con il loro `Supplier` e poi lo buttano: è un oggetto piccolo e succede solo quando si mostra la descrizione.

La durata conta anche il turno in cui l'effetto viene applicato, perché il primo fine turno arriva subito dopo la mossa. I numeri sono provvisori:

| Effetto | Su chi | Cosa fa |
|---|---|---|
| `Veleno` | nemico | a fine turno toglie 4 punti vita, per 3 turni (12 in tutto) |
| `CorazzaDiSale` | chi la usa | dimezza il danno dei colpi ricevuti per 3 turni, compreso quello in cui la usa |
| `Pietrificazione` | nemico | il nemico salta la sua risposta in quel turno |
| `Catalizzatore` | chi lo usa | il colpo del turno dopo fa il doppio, poi l'effetto si consuma; se in quel turno non colpisco, si perde |

Il Veleno toglie vita con `subisciDanno`, senza moltiplicatore di elemento, quindi la Corazza non lo ferma.

### `Distillazione`

Chi la usa salta l'attacco e recupera 8 reagenti e 5 punti vita. Non costa niente e non tocca il bersaglio. È una cura e non protegge dai colpi: per difendersi c'è la Corazza di Sale.

Si può usare al massimo 2 volte per scontro. Senza limite, alternando Corazza di Sale e Distillazione si recuperava più vita di quanta se ne perdeva e lo scontro non finiva mai. Dato che l'alchimista non recupera più reagenti a fine turno, la Distillazione è l'unico modo per ricaricarli durante uno scontro, a parte la Trasmutazione: va usata al momento giusto.

### `Trasmutazione`

Una formula che si impara salendo di livello. Non costa niente e trasforma 8 punti vita in 10 reagenti. Come il rinculo dell'Esplosione, non fa mai scendere sotto 1 punto vita (`Math.min(8, vita - 1)`): nessuno si sconfigge da solo, e per questo non fa nemmeno scattare il Cuore di Piombo. Non ha un limite di usi, perché si limita da sola: costa vita, che tra i piani si recupera poco, e un turno in cui non si attacca e il nemico colpisce.

### `Nemico` (classe astratta)

Un combattente che il gioco controlla da solo. Tiene la lista delle sue mosse e dichiara il metodo astratto `scegliAzione()`: ogni tipo di nemico decide a modo suo cosa fare nel turno. Il nemico comune sceglie a caso, il Golem di Piombo alterna attacco e riposo. Per un comportamento nuovo scrivo una sottoclasse e il combattimento continua a chiamare `scegliAzione()` senza modifiche.

Il costruttore rifiuta un nemico senza almeno una mossa gratuita. Se i reagenti finiscono, il nemico ha sempre qualcosa da fare e la scelta della mossa non resta mai senza opzioni. `scegliACaso(caso)` (`protected`) sceglie a caso una mossa tra quelle che il nemico può pagare in quel momento. La usano tutti i nemici che non hanno una strategia propria (nemici comuni, Maestro, Chimera), così questo codice è scritto una volta sola.

`GolemDiPiombo` è una classe `final`, cioè non si può estendere: il suo costruttore legge le mosse con `getAzioni()`, e se una sottoclasse riscrivesse quel metodo verrebbe eseguito su un oggetto non ancora finito di costruire. Il compilatore, con tutti gli avvisi attivi, lo segnalava (avviso "this-escape"). Lo stesso vale per `Alchimista` e per `Ouroboros`, il cui costruttore sceglie la prima forma successiva leggendo `getElemento()`.

### `NemicoComune`

A ogni turno sceglie a caso una mossa tra quelle che può pagare. I nove nemici comuni cambiano solo nei numeri e nelle mosse, quindi sono oggetti diversi di questa classe.

Il generatore casuale (`Random`) lo passo dal costruttore invece di crearlo dentro la classe. Nei test uso un `Random` con un seme fisso: con lo stesso seme esce sempre la stessa sequenza, quindi posso controllare il risultato.

### I guardiani: `GolemDiPiombo`, `MaestroCaduto`, `ChimeraDellAlambicco`

Nell'ultimo piano di ogni zona c'è un guardiano. A differenza dei nemici comuni, ognuno si comporta in modo diverso, quindi ognuno ha la sua sottoclasse di `Nemico`. I loro numeri sono costanti dentro la classe, perché di ogni guardiano ce n'è uno solo. L'elemento invece lo ricevono dal costruttore: lo decide il generatore dei nemici all'inizio della partita (vedi `GeneratoreNemiciPerZona`).

- **Golem di Piombo** (Cantine): tanta vita e un pugno forte, ma attacca un turno sì e uno no. `scegliAzione()` restituisce a turni alterni il Pugno di Piombo e il Riposo. Se è pietrificato, il turno saltato non conta: alla mossa dopo fa quella che toccava, perché `scegliAzione()` viene chiamato solo quando il nemico agisce. Le due mosse le passo a `super(...)` dentro la lista e subito dopo le salvo in due campi, `pugno` e `riposo`, così `scegliAzione()` non deve ricordarsi in che posizione stanno.
- **Maestro Caduto** (Laboratorio): combatte in due fasi. Quando la sua vita scende a metà o meno passa alla seconda: cambia elemento e i suoi colpi fanno una volta e mezza il danno. Le mosse restano le stesse, ma sono `ColpoInnato`: colpiscono con l'elemento che il Maestro ha in quel momento. Per accorgermi del cambio riscrivo `subisciDanno`, perché ogni modo di perdere vita passa da lì: un colpo (`subisciColpo` chiama `subisciDanno`) ma anche il Veleno. Per il danno più forte riscrivo `potenziaDanno`, lo stesso metodo che usa il Catalizzatore. Se un colpo lo sconfigge, non cambia elemento.
- **Chimera dell'Alambicco** (Fornace): dopo ogni colpo di un principio prende l'elemento di quel colpo. Riscrivo `subisciColpo`: prima il colpo fa il suo danno con l'elemento che la Chimera ha in quel momento, poi lei cambia. I colpi neutri, come l'attacco base, non la cambiano. Anche i suoi colpi sono `ColpoInnato`. Così lanciarle due volte la stessa fiala dà danno normale. Chi gira le fiale nel verso giusto (Sale, poi Mercurio, poi Zolfo, poi di nuovo Sale) fa sempre il doppio: la Chimera costringe a variare.

Tutti e tre i comportamenti stanno dentro le sottoclassi. `Combattimento` e `Partita` non sanno di avere davanti un guardiano: chiamano gli stessi metodi di sempre.

Ogni guardiano lascia una reliquia quando viene sconfitto. `Nemico` ha il metodo `getReliquia()`, che restituisce un `Optional` vuoto; il Golem lo riscrive e restituisce il Cuore di Piombo, il Maestro il Monocolo del Maestro, la Chimera l'Ampolla della Chimera. Così è il guardiano a sapere cosa lascia: un guardiano nuovo porta la sua reliquia senza modificare `Partita`.

Allo stesso modo `getProssimoElemento()` restituisce un `Optional` vuoto: un nemico che decide in anticipo come cambierà elemento lo riscrive. Per ora lo fa solo l'Ouroboros.

### `Ouroboros`

Il nemico finale, l'unico della Camera del Sigillo (piano 13): il serpente che si morde la coda, simbolo dell'alchimia. Ogni volta che viene colpito cambia forma appena prima che il colpo arrivi. La forma successiva è già decisa in anticipo, scelta a caso tra i due principi diversi da quello che ha, e sta nel campo `prossimaForma`. Per cambiare riscrive `subisciColpo`: prende `prossimaForma` con `cambiaElemento`, sceglie subito la forma dopo e poi chiama `super.subisciColpo`. La forma la sceglie in anticipo per il Monocolo del Maestro: `getProssimoElemento()` la restituisce e chi ha il Monocolo la vede a schermo. Se la scegliesse solo al momento del colpo, nessuno potrebbe conoscerla prima. È l'opposto della Chimera, che cambia dopo il colpo. Così l'elemento che il giocatore vede è quello che l'Ouroboros sta per lasciare, e il primo colpo è sempre una scommessa. Per esempio, se è Zolfo diventerà Mercurio o Sale: una fiala di Zolfo può fare il doppio o la metà, una di Mercurio il doppio o il danno normale. Qui servono le reliquie: l'Ampolla toglie il rischio della metà. Il Veleno non lo fa cambiare, perché passa da `subisciDanno` e non da `subisciColpo`. Le sue mosse sono `ColpoInnato`. La forma iniziale la decide il generatore dal seme. Numeri provvisori: 100 di vita, 12 reagenti, Morso della Coda (12) e Stretta delle Spire (18, costa 6).

### `Reliquia` (enum)

Le reliquie che lasciano i guardiani, con nome e descrizione: Cuore di Piombo (una volta per scontro, se un colpo ti sconfiggerebbe, resti con 1 punto vita), Monocolo del Maestro (vedi l'elemento del nemico fin dall'inizio dello scontro e, se cambia forma, anche quello che prenderà) e Ampolla della Chimera (i tuoi colpi con l'elemento sfavorevole fanno il danno pieno invece della metà). `trova(nome)` ritrova una reliquia dal nome e serve al caricamento, come `trova` del `Ricettario`.

Il potere di ogni reliquia sta nella classe che si occupa di quel momento del gioco: il Cuore in `Alchimista` (la vita), il Monocolo in `Combattimento` (cosa vede il giocatore), l'Ampolla in `Alchimista` (il moltiplicatore dei suoi colpi, con `Math.max(1, moltiplicatore)`: la metà diventa 1, il doppio resta doppio). Ho scelto un enum perché le reliquie sono poche e fisse e i loro poteri sono molto diversi tra loro. Il limite è che per una reliquia nuova devo modificare la classe in cui agisce il suo potere. Un'interfaccia `Reliquia` con un metodo per ogni momento dello scontro eviterebbe di toccare quelle classi, ma con tre reliquie sarebbe stata una complicazione senza vantaggi.

La porta della Camera del Sigillo è una parte della storia, non una regola del codice: chi arriva al piano 13 ha battuto i tre guardiani, quindi ha sempre le tre reliquie.

I numeri li ho controllati con una prova automatica su 1000 partite, poi cancellata. Il giocatore simulato usava sempre la fiala con il vantaggio appena conosceva l'elemento, si curava sotto il 35% della vita e non usava le formule imparate. Con il Maestro a 90 di vita e la Chimera a 110 vinceva solo il 14,5% delle partite: dopo il Maestro si arrivava nella Fornace con metà vita e si cadeva subito. Con il Maestro a 80 e la Chimera a 95 vince il 62%. Il Golem non ha battuto nessuno, il Maestro consuma vita ma non batte nessuno, la Chimera batte il 22% di chi ci arriva. Un giocatore vero, che usa anche le formule imparate, dovrebbe fare meglio. Restano numeri provvisori, da rivedere nel bilanciamento finale.

### `Attesa`

Un'azione che non fa niente e non costa niente: è il Riposo del Golem. Ho preferito una piccola classe a un caso speciale nel combattimento ("se il nemico è il Golem, salta il turno"). Così il combattimento tratta il riposo come qualsiasi altra mossa, e un altro nemico potrà usare `Attesa` con un nome diverso.

### `ColpoInnato`

Un colpo che non ha un elemento suo: usa quello che ha chi lo lancia, nel momento in cui lo lancia (`chi.getElemento()`). Lo usano il Maestro e la Chimera, che cambiano elemento durante lo scontro. Con un `Colpo` normale i loro attacchi sarebbero rimasti dell'elemento iniziale anche dopo il cambio. Nel gioco di oggi non cambierebbe niente, perché l'alchimista è Neutro e subisce danno normale da tutti, ma il modello sarebbe stato incoerente. Lo usa anche l'Ouroboros, che cambia forma a ogni colpo. È una classe a parte (estende `AzioneConCosto`) e non una sottoclasse di `Colpo`, perché in `Colpo` l'elemento è fisso e obbligatorio.

### `Oggetto` (interfaccia)

Un oggetto si compra dal mercante, sta nell'inventario e si consuma usandolo in uno scontro. Ha nome, descrizione, prezzo e il metodo `usa(chi, bersaglio)`. Ho usato un'interfaccia perché gli oggetti sono un punto in cui il gioco può crescere: per una "Bomba" che colpisce il nemico basterebbe una classe nuova che implementa `Oggetto`, messa in vendita dal mercante. Per questo `usa` riceve anche il bersaglio, come `esegui` di `Azione`, anche se le pozioni non lo usano. Togliere l'oggetto dall'inventario non è compito dell'oggetto ma dell'alchimista che lo usa.

Non ho fatto delle pozioni delle `Azione`: un'azione si conosce e si usa quante volte si vuole pagando i reagenti, un oggetto si compra con le monete e sparisce dopo l'uso. Sono due cose diverse e le tengo separate.

### `Pozione`

Restituisce a chi la beve punti vita, reagenti o entrambi, senza superare i massimi (usa `cura` e `recuperaReagenti` di `Combattente`). Le pozioni cambiano solo nei numeri, quindi sono oggetti della stessa classe, come i nemici comuni. Oggi ce ne sono due: Pozione di Vita (+30 vita, 30 monete) e Pozione di Reagenti (+10 reagenti, 20 monete). La descrizione è costruita dai numeri, per esempio "Recupera 30 punti vita.". Una pozione che non restituisce niente non si può creare.

### `Mercante`

Sa cosa vende e a che prezzo, e fa rispettare le regole dell'acquisto: `puoComprare(alchimista, oggetto)` dice se bastano le monete e se c'è spazio nell'inventario, `vendi(oggetto, alchimista)` fa pagare e mette l'oggetto nell'inventario. Controlla lo spazio prima di far pagare, così nessuno perde monete senza ricevere niente. `trovaOggetto(nome)` ritrova un oggetto dal nome e serve al caricamento, come `trova` del `Ricettario`. Per vendere un oggetto nuovo basta aggiungerlo all'offerta.

Vende anche gli strumenti. Ha un catalogo di sei: Mortaio di Ferro (9, Neutro, 40 monete), Mazza di Bronzo (10, Neutro, 50), Martello da Fonditore (12, Neutro, 60), Pinze Roventi (8, Zolfo, 40), Bastone d'Alambicco (8, Mercurio, 40) e Guanti di Salgemma (8, Sale, 40). I numeri sono provvisori. Gli strumenti con un elemento fanno meno danno, ma contro il principio giusto lo raddoppiano; quelli neutri danno un danno sicuro. Con l'Ampolla della Chimera gli strumenti con un elemento non fanno mai meno di 8.

Il mercante riceve il seme dal costruttore. Appena creato mescola il catalogo e lo divide a coppie, una per zona, in una `EnumMap` (come `GeneratoreNemiciPerZona`): dopo ogni guardiano propone i due strumenti della zona appena superata (`getStrumentiDopo(zona)`). Così in una partita ogni strumento compare una volta sola, e in partite diverse cambia l'ordine. Se un giorno ci fossero più zone che coppie di strumenti, il costruttore lancia subito un'eccezione invece di sbagliare più tardi.

Lo strumento comprato prende subito il posto di quello in mano, che si perde (`vendiStrumento`). Non va nell'inventario: non si consuma, e altrimenti toglierebbe posto alle pozioni. `puoComprare(alchimista, strumento)` controlla le monete e che l'alchimista non lo impugni già. `trovaStrumento(nome)` serve al caricamento. Ci sono due metodi `puoComprare`, uno per gli oggetti e uno per gli strumenti: Java sceglie quello giusto dal tipo del parametro (sovraccarico, in inglese overloading).

### `Combattimento`

Gestisce uno scontro tra l'alchimista e un nemico. Decide l'ordine dei turni, controlla le mosse e dice quando lo scontro è finito. Ho tenuto queste regole fuori dai combattenti e fuori dalla grafica: l'alchimista sa usare una mossa ma non sa quando tocca a lui, e la grafica si limita a passare la mossa scelta dal giocatore. Un'interfaccia web o mobile potrebbe usare questa classe così com'è.

Il metodo `turnoAlchimista(azione)` gioca un turno intero:

1. controlla che lo scontro non sia finito e che l'alchimista conosca la mossa;
2. l'alchimista usa la mossa sul nemico;
3. se il nemico resta in piedi, sceglie una mossa con `scegliAzione()` e la usa sull'alchimista; se un effetto lo blocca (`puoAgire()` è falso), salta il turno;
4. se nessuno dei due è caduto, agiscono gli effetti di fine turno (per esempio il Veleno): prima quelli dell'alchimista, poi, se è ancora in piedi, quelli del nemico;
5. se lo scontro continua ancora, il nemico recupera 2 reagenti. L'alchimista no: per recuperarli deve distillare.

Invece di fare una mossa, l'alchimista può usare un oggetto dell'inventario con `turnoConOggetto(oggetto)`. Bere una pozione occupa il turno: dopo, il turno continua dal punto 3, con la risposta del nemico. Così una pozione è una scelta (curarsi o attaccare) e non un regalo. I punti 3, 4 e 5 stanno in un metodo privato, `completaIlTurno()`, che usano tutti e due i tipi di turno: le regole della fine del turno sono scritte una volta sola. Nel registro compaiono "Mira usa Pozione di Vita" e "Mira recupera 30 punti vita" (o "recupera 10 reagenti" per la Pozione di Reagenti).

Prima di tutto questo il turno controlla anche che la mossa si possa usare (`puoUsare`): servono i reagenti e la mossa non deve aver finito gli usi dello scontro. Il combattimento conta quante volte l'alchimista ha usato ogni mossa in una mappa (`HashMap`), e `getUsiRimasti` dice quante volte si può ancora usare. Gli usi li conto qui e non nella mossa, perché la stessa Distillazione serve in tutti gli scontri: con un nuovo combattimento il conto riparte da zero.

L'alchimista muove per primo. Se sconfigge il nemico, il nemico non contrattacca. Con il Veleno però poteva succedere che il nemico sconfiggesse l'alchimista e poi morisse avvelenato a fine turno. Ho deciso che gli effetti di fine turno agiscono solo se lo scontro non è già finito, e che quelli del nemico agiscono solo se l'alchimista non è caduto per i suoi. Così non possono cadere tutti e due: se l'alchimista cade, lo scontro è perso. Per sicurezza `isVinto()` controlla che il nemico sia sconfitto e che l'alchimista sia ancora in piedi.

Il danno del Veleno sul nemico conta tra i danni inflitti, e nel registro compare una frase come "Verme Cieco perde 4 punti vita a fine turno". Se il nemico è pietrificato il registro scrive "Verme Cieco è bloccato e salta il turno"; in quel caso il suo elemento resta nascosto, perché non ha mosso.

Per ora solo il nemico può essere bloccato: nessuna mossa dei nemici pietrifica l'alchimista. Se un giorno servisse, andrebbe aggiunto lo stesso controllo anche al turno dell'alchimista.

All'inizio dello scontro chi gioca non sa di che elemento è il nemico. Lo scopre dopo la prima mossa del nemico: `isElementoNemicoRivelato()` diventa vero appena il nemico ha mosso. Prima si può solo intuire, guardando quanti danni fanno le proprie fiale. Con il Monocolo del Maestro invece l'elemento si vede fin dall'inizio. `getProssimoElementoNemicoVisibile()` restituisce anche il prossimo elemento del nemico, ma solo se l'alchimista ha il Monocolo e il nemico l'ha già deciso (oggi solo l'Ouroboros); altrimenti è un `Optional` vuoto. Ho messo questa regola nel combattimento e non nella grafica perché fa parte del gioco: così vale per qualsiasi interfaccia e la posso controllare con un test.

Il combattimento scrive nel registro una frase per ogni mossa, per esempio "Verme Cieco usa Morso: 5 danni a Alchimista". Calcolo il danno come differenza tra la vita del bersaglio prima e dopo la mossa, così funziona con qualsiasi azione senza cambiare l'interfaccia `Azione`. La grafica legge il registro con `getRegistro()`, che restituisce una lista non modificabile. Le frasi sono semplici stringhe e non dipendono da JavaFX. Allo stesso modo controllo la vita di chi fa la mossa: se è cambiata, aggiungo una frase come "Alchimista recupera 4 punti vita" (Sanguisuga, Distillazione) o "Alchimista perde 5 punti vita" (rinculo dell'Esplosione). Se durante la mossa il Cuore di Piombo passa da pronto a usato, scrive "Il Cuore di Piombo tiene in piedi Mira".

Allo stesso modo il combattimento si accorge se un combattente ha cambiato elemento: confronta l'elemento prima e dopo ogni mossa e dopo gli effetti di fine turno. In quel caso scrive "Chimera dell'Alambicco cambia elemento". La frase non dice quale elemento: il giocatore lo vede dal colore solo se l'elemento del nemico è già stato rivelato. Funziona con qualsiasi nemico che cambia elemento, senza controllare di che classe è.

Il combattimento conta anche le statistiche dello scontro, che la grafica mostra alla fine: turni giocati, danni inflitti, danni subiti e reagenti spesi. I danni sono la vita persa davvero: se una fiala da 20 colpisce un nemico che ha solo 10 punti vita, contano 10. Tra i danni subiti conto anche il rinculo dell'Esplosione e la vita spesa con la Trasmutazione, perché è vita che l'alchimista perde. Le conto nel modello perché è lì che succedono i colpi, e così posso controllarle con un test.

### `Zona` (enum)

Le tre zone del laboratorio: Cantine, Laboratorio e Fornace. Ogni zona ha 4 piani. `delPiano(piano)` dice a quale zona appartiene un piano e `posizioneNellaZona(piano)` dice se è il primo, il secondo, il terzo o il quarto piano della zona. Faccio questo conto in un posto solo, così le altre classi non ripetono la divisione.

Ogni zona sa anche quanti punti esperienza dà uno scontro vinto: 40 nelle Cantine, 60 nel Laboratorio, 80 nella Fornace. Il valore è scritto accanto alla zona, insieme al nome mostrato nel gioco e alle monete (`CANTINE("Cantine", 40, 10)`), così aggiungendo una zona non dimentico niente. Il nome lo restituisce `getNome()`, come per gli elementi: prima i nomi delle zone stavano nella grafica (`Aspetto`) e quelli degli elementi nel modello, e li ho messi tutti nello stesso posto. All'inizio avevo messo 30/45/60 con una soglia di 100 per il livello attuale, ma con una prova automatica su 400 partite ho visto che nessuno superava il livello 3: il limite di 5 formule non entrava mai in gioco.

L'ultimo piano di ogni zona è quello del guardiano: `isPianoDelGuardiano(piano)` lo riconosce, così il generatore e la partita non ripetono il conto. Il guardiano vale il doppio dell'esperienza, e `esperienzaDelPiano(piano)` fa questo calcolo. Con questi numeri, vincendo tutti gli scontri, l'alchimista sale di livello dopo i piani 3, 5, 8 e 11. Partendo da tre formule, la terza volta che sale ne ha già cinque e deve dimenticarne una. I numeri restano provvisori.

Allo stesso modo ogni zona sa quante monete dà uno scontro vinto: 10 nelle Cantine, 15 nel Laboratorio, 20 nella Fornace (`CANTINE(40, 10)`), doppie dal guardiano con `moneteDelPiano(piano)`. Il "doppio se c'è il guardiano" vale per esperienza e monete, quindi sta in un metodo privato solo, usato da tutti e due. Vincendo tutto si arriva al primo mercante con 50 monete, al secondo con 75 in più, al terzo con 100 in più.

### `Ricettario`

Contiene tutte le formule del gioco: le tre iniziali e le otto che si imparano salendo di livello. `proponi(alchimista)` sceglie a caso 2 formule diverse tra quelle che l'alchimista non conosce; può riproporre anche una formula iniziale che ha dimenticato. `trova(nome)` restituisce la formula con quel nome e serve al caricamento, perché nel file salvo solo i nomi. `formuleIniziali()` è un metodo `static` che crea le tre formule di partenza: lo usa il costruttore di `Alchimista`, così le formule sono scritte in un posto solo.

Per aggiungere una formula al gioco basta aggiungerla al ricettario: si potrà proporre, imparare e salvare senza cambiare altre classi. Il ricettario riceve il `Random` dal costruttore, come `NemicoComune`, così nei test posso usare un seme fisso. Lo stesso `Random` lo passa a Mercurio Instabile.

Calcolo l'ultimo piano moltiplicando il numero delle zone per i piani di ogni zona. Sotto l'ultima zona c'è la Camera del Sigillo, `PIANO_DEL_SIGILLO` (= `ULTIMO_PIANO + 1`), che non appartiene a nessuna zona. Se aggiungo una quarta zona all'enum, le zone arrivano da sole fino al piano 16 e la Camera diventa il piano 17.

### `GeneratoreNemici` (interfaccia)

`creaNemico(piano)` restituisce il nemico di un piano. `Partita` conosce solo questa interfaccia e non sa come nascono i nemici. Se voglio regole diverse (un'altra zona, una modalità più difficile) scrivo una nuova implementazione e passo quella alla partita, senza modificare `Partita`. Lo stesso vale nei test: gli passo un generatore di prova che crea nemici prevedibili.

`getSeme()` restituisce il seme, il numero da cui dipendono le scelte casuali del generatore. Con lo stesso seme il generatore propone gli stessi nemici negli stessi piani. Mi serve per ricreare la partita dopo un caricamento.

### `GeneratoreNemiciPerZona`

Contiene i numeri e le mosse dei nove nemici comuni, crea il guardiano nell'ultimo piano di ogni zona e l'Ouroboros nella Camera del Sigillo. Ogni nemico ha una mossa gratuita e una più forte che costa 6 reagenti. Nelle zone più profonde i nemici hanno più vita e colpiscono più forte. I valori sono provvisori e li sistemerò nel bilanciamento.

Nei primi tre piani di ogni zona incontro tutti e tre i nemici della zona, uno per principio, ma in un ordine diverso a ogni partita. Ho scelto così per avere partite più varie: in ogni zona devo usare tutti e tre gli elementi. Per farlo, all'inizio della partita il generatore mescola la lista dei tre principi di ogni zona con `Collections.shuffle` e la salva in una `EnumMap`, una mappa che ha come chiavi i valori di un enum.

Subito dopo sceglie a caso gli elementi dei guardiani: uno per il Golem, due diversi per le due fasi del Maestro, uno per la Chimera, e per ultima la prima forma dell'Ouroboros. Così cambiano da una partita all'altra e chi rigioca non sa già tutto. L'Ouroboros l'ho aggiunto in fondo: le scelte fatte prima restano quelle di sempre.

Il generatore riceve il seme dal costruttore e crea da lì il suo `Random`. Il seme risolve due problemi. Nei test posso usare un seme fisso e il risultato si ripete uguale. Quando carico una partita, ricreo il generatore con il seme salvato: le zone vengono mescolate nello stesso ordine di prima e non ritrovo un nemico che avevo già sconfitto.

Prima dei guardiani c'era un errore. Il nemico del quarto piano veniva pescato solo quando ci si arrivava, con lo stesso `Random` che i nemici usano per scegliere le mosse. Dopo un caricamento i numeri estratti erano diversi, quindi poteva uscire un altro nemico. Adesso tutto quello che deve restare uguale dopo un caricamento (l'ordine dei nemici e gli elementi dei guardiani) si decide nel costruttore, prima che qualcuno usi il `Random` per altro. Le mosse dei nemici invece possono cambiare, perché uno scontro non si salva mai a metà.

### `StatoPartita` (enum)

Dice se la partita è in corso, vinta o persa.

### `Partita`

Tiene insieme la partita intera: l'alchimista, il piano attuale e lo scontro in corso. È il punto da cui parte la grafica: dalla partita ottiene lo scontro in corso (`Combattimento`) e l'alchimista, e legge da loro quello che deve mostrare. La grafica però non decide mai le regole: le chiede sempre al modello (per esempio `puoUsare`) e gli passa solo le scelte del giocatore.

`passaAlPianoSuccessivo()` porta l'alchimista al piano dopo. Prima controlla che lo scontro sia vinto e che la partita non sia finita, poi dà all'alchimista la reliquia del nemico, se ne lasciava una, gli toglie gli effetti rimasti dallo scontro (una Corazza non deve passare al piano dopo), ricarica il Cuore di Piombo, gli restituisce il 35% della vita massima e metà dei reagenti massimi, e chiede al generatore il nemico del nuovo piano. Senza questo recupero il gioco diventerebbe frustrante dopo pochi piani. All'inizio la vita recuperata era il 30%, ma giocando arrivavo spesso agli scontri della Fornace con poca vita e perdevo lì: l'ho alzata al 35% dopo una prova con una simulazione. All'inizio restituivo tutti i reagenti, ma così non c'era mai motivo di risparmiarli: ora chi spreca in uno scontro lo paga anche in quello dopo.

Prima del recupero l'alchimista riceve l'esperienza del piano (`Zona.esperienzaDelPiano`, doppia per il guardiano). Se sale di livello, la partita chiede al ricettario 2 formule e le tiene in `getProposte()`. Il giocatore poi sceglie con uno di tre metodi: `imparaFormula(nuova)` se ha spazio, `imparaFormulaAlPostoDi(nuova, dimenticata)` se è pieno, oppure `rinunciaAllaFormula()`. Si possono imparare solo le formule proposte. Il recupero tiene conto dei massimi nuovi, perché il livello sale prima.

Scendendo l'alchimista riceve anche le monete del piano (`Zona.moneteDelPiano`). Dopo ogni guardiano incontra il mercante: `isMercantePresente()` è vero all'ingresso dei piani 5, 9 e 13, finché lo scontro del piano non è iniziato (zero turni giocati). `compra(oggetto)` controlla che il mercante sia lì e poi lascia a `Mercante` le regole dell'acquisto. Se si carica una partita al piano 5, per la partita il mercante c'è ancora, ma la grafica porta subito allo scontro: il salvataggio è stato fatto dopo gli acquisti, quindi il giocatore ha già incontrato il mercante. `getStrumentiInVendita()` restituisce i due strumenti della visita (una lista vuota se il mercante non c'è) e `compraStrumento(strumento)` li vende con lo stesso controllo delle pozioni. La partita ha un seme solo: lo usano il generatore dei nemici e il mercante. Il costruttore della partita controlla che il mercante (`getSeme()`) abbia lo stesso seme del generatore e, se non è così, lancia subito un'eccezione: un errore di questo tipo si vede subito invece di dare un mercante diverso dopo il caricamento.

`getStato()` restituisce PERSA se l'alchimista è sconfitto e VINTA se ha battuto il nemico della Camera del Sigillo, il piano 13. `isNellaCameraDelSigillo()` dice se l'alchimista è arrivato lì; in quel piano `getZona()` lancia un'eccezione, perché la Camera non appartiene a nessuna zona, quindi la grafica controlla prima dove si trova.

La partita riceve l'alchimista, il generatore, il ricettario e il mercante dal costruttore, invece di crearli lei. Così dipende da un'interfaccia e non da una classe concreta (principio di inversione delle dipendenze). Per il caricamento le passo un alchimista ricreato dai dati salvati.

Un secondo costruttore riceve anche il piano: lo uso per riprendere una partita salvata dall'inizio dello scontro di quel piano. `getSeme()` chiede il seme al generatore, così la persistenza lo può salvare senza sapere quale generatore usa la partita.

## Package `persistenza`

Come salvo la partita lo spiego nella pagina [Persistenza](Persistenza). Qui scrivo solo le responsabilità.

### `GestoreSalvataggi` (interfaccia)

Salva, carica e cancella la partita con tre metodi: `salva(partita)`, `carica()` e `cancella()`. La grafica conosce solo questa interfaccia: l'unico punto che sceglie il file JSON è `Main`. Per salvare in un altro modo, per esempio su un server per una versione web, scrivo un'altra implementazione e la grafica resta com'è.

### `DatiPartita` (record)

La fotocopia della partita che finisce nel file: nome, livello, esperienza, vita, reagenti, nomi delle formule, dello strumento e delle reliquie dell'alchimista, monete, nomi degli oggetti nell'inventario, piano e seme. Un `record` è una classe di soli dati che Java scrive per me (costruttore, metodi per leggere i campi, `equals`). L'ho usato perché `DatiPartita` non ha regole. Sa copiare i dati da una partita (`da`) e ricreare la partita dai dati (`creaPartita`). È visibile solo dentro il package `persistenza`: il resto del programma non sa che esiste.

### `SalvataggioJson`

Implementa `GestoreSalvataggi` con un file JSON, scritto e letto con la libreria Gson. Il file sta nella cartella dell'utente, in `.apprendista-alchimista/salvataggio.json`, così funziona su Windows, macOS e Linux. Nei test passo al costruttore un file in una cartella temporanea.

## Package `grafica`

### `Main`

Avvia l'applicazione JavaFX: apre la finestra, crea il gestore dei salvataggi (`SalvataggioJson`) e lo passa al `Navigatore`, poi gli chiede di mostrare il menu. Per salvare in un altro modo cambierei solo questa riga.

### `Navigatore`

Decide quale schermata mostrare. Le schermate non si conoscono tra loro: ognuna riceve dal navigatore cosa fare quando il giocatore vuole andare avanti (un `Runnable`, oppure un `Consumer<String>` per il menu, che passa il nome scelto). Per esempio, quando si preme "Continua" dopo uno scontro, il navigatore guarda lo stato della partita: se è finita mostra la schermata finale, altrimenti fa scendere l'alchimista al piano dopo e mostra la schermata tra i piani.

Dopo la schermata tra i piani, se l'alchimista è salito di livello, mostra la scelta della formula nuova; poi, se la partita dice che il mercante è presente (piani 5, 9 e 13), mostra il negozio; solo dopo mostra lo scontro del piano. Il mercante viene per ultimo perché così il giocatore compra sapendo già quali formule ha.

Decide anche quando salvare: subito prima di ogni scontro, quindi quando inizia una partita nuova e quando l'alchimista scende di piano, dopo l'eventuale scelta della formula e gli acquisti (che quindi finiscono nel salvataggio). Le formule proposte non vengono salvate: se chiudo il gioco prima di scegliere, rigioco il piano appena vinto e mi verranno riproposte. Appena uno scontro chiude la partita (vinta o persa) cancella il salvataggio, già prima che il giocatore prema "Continua": così chiudere la finestra dopo una sconfitta non permette di riprovare il piano. Se il file non si riesce a scrivere, mostra un avviso e il gioco va avanti.

La finestra resta sempre la stessa e cambia solo il contenuto (`scena.setRoot(...)`). Per aggiungere una schermata nuova, come il negozio, basta scriverla e collegarla qui, senza toccare le altre.

### `SchermataMenu`

Il titolo del gioco, una casella per il nome dell'alchimista e i pulsanti "Nuova partita" ed "Esci". Se c'è una partita salvata compare anche "Continua", con il nome dell'alchimista e il piano (per esempio "Continua: Mira, piano 5"). "Nuova partita" sostituisce il salvataggio precedente. La casella non accetta più di 10 caratteri; se resta vuota il nome diventa "Alchimista".

### `SchermataTraPiani`

Compare dopo ogni scontro vinto. Dice quale piano è stato superato, se l'alchimista è salito di livello, quale reliquia ha ottenuto e cosa fa (dopo un guardiano), quanta vita e quanti reagenti ha recuperato, il livello con l'esperienza e se sta entrando in una nuova zona. Prima del piano 13 racconta che le tre reliquie aprono la porta della Camera del Sigillo. Il recupero lo calcola `Partita`: il navigatore legge vita e reagenti prima e dopo il passaggio di piano e passa la differenza alla schermata. Da questa differenza toglie quello che arriva dal livello nuovo (salendo di livello vita e reagenti crescono insieme ai massimi), che la schermata annuncia a parte. Mostra anche le monete. Il pulsante dice cosa viene dopo: "Scegli una formula nuova" se ci sono formule da scegliere, "Incontra il mercante" se nel piano c'è il mercante, altrimenti "Scendi al piano".

### `SchermataNegozio`

Compare ai piani 5, 9 e 13, dopo l'eventuale formula nuova. Mostra le monete, l'inventario (per esempio "Inventario 2 su 3: Pozione di Vita x2"), lo strumento in mano e poi due file di riquadri: sopra le pozioni, sotto i due strumenti della visita. Ogni riquadro ha nome, prezzo, descrizione e il pulsante "Compra". Il pulsante è spento se mancano le monete o lo spazio: la schermata lo chiede a `Mercante.puoComprare` e compra con `Partita.compra` o `Partita.compraStrumento`, senza ripetere le regole. Lo strumento appena comprato ha il pulsante spento con scritto "In mano". Dopo ogni acquisto rilegge tutto. "Prosegui" porta allo scontro.

### `SchermataNuovaFormula`

Compare solo dopo un salto di livello. Mostra le due formule proposte dal ricettario, una accanto all'altra, con nome, costo e descrizione, e un pulsante "Impara" per ognuna; sotto c'è "Rinuncia". Se l'alchimista conosce già 5 formule, premendo "Impara" la schermata mostra l'elenco delle formule conosciute, ognuna con il pulsante "Dimentica", e un pulsante "Indietro" per tornare alle proposte.

La schermata non controlla le regole: chiama `imparaFormula`, `imparaFormulaAlPostoDi` o `rinunciaAllaFormula` della partita, che rifiuta le scelte non valide. Usa solo `haSpazioPerFormula()` per sapere quale delle due parti mostrare.

### `SchermataFinale`

Dice se la partita è vinta o persa, e in caso di sconfitta il piano e il luogo raggiunti (la zona o la Camera del Sigillo). Il pulsante "Torna al menu" permette di iniziare una nuova partita.

### `Aspetto`

Raccoglie in un posto solo come la grafica mostra le cose del modello: i colori degli elementi, il nome del luogo in cui si trova l'alchimista (`luogoDi`, che restituisce il nome della zona oppure "Camera del Sigillo"), il testo con livello ed esperienza (usato sia nello scontro sia tra i piani) , gli oggetti dell'inventario contati per copie (`contaCopie` e `testoInventario`, per esempio "Pozione di Vita x2", usati dal negozio e dallo scontro) e gli stili usati da più schermate. Le copie si contano con una `LinkedHashMap`, che tiene gli oggetti nell'ordine in cui sono stati presi. Prima colori e nomi erano dentro `SchermataCombattimento`; quando sono serviti anche altrove li ho spostati qui invece di copiarli. I nomi degli elementi e delle zone ora stanno nel modello (`Elemento.getNome()`, `Zona.getNome()`). Gli stili comuni sono il titolo, il testo, il nome in grassetto e il bordo dei riquadri affiancati (formule e negozio): prima gli ultimi due erano copiati in due schermate.

### `SchermataCombattimento`

Mostra uno scontro: in cima il piano e la zona (con "Guardiano" nei piani dei guardiani; il testo lo prepara il `Navigatore`, che conosce la partita), il nemico in alto, l'alchimista in basso, il registro dei messaggi a destra e un pulsante per ogni mossa. Nel testo del pulsante c'è il costo della mossa in reagenti, tra parentesi (per esempio "Fiala Ardente (5)"), e le mosse che non si possono usare restano disattivate (lo chiede a `puoUsare` del combattimento). Per le mosse con un limite il pulsante mostra anche gli usi rimasti, per esempio "Distillazione [1 su 2]", e si spegne quando sono finiti. I pulsanti stanno in un `FlowPane`, un contenitore che li manda a capo da solo quando non ci stanno in una riga. Accanto a vita e reagenti compaiono gli effetti attivi con i turni che restano, per esempio "Veleno (2)". Sotto il nome dell'alchimista ci sono livello ed esperienza e, se ne ha, le reliquie (con la descrizione nel `Tooltip`). Con il Monocolo, accanto all'elemento del nemico compare la sua prossima forma, per esempio "Elemento: Mercurio (prossima forma: Sale)": la schermata la chiede al combattimento e non controlla da sola le reliquie. Tenendo il mouse su un pulsante compare la descrizione della mossa (un `Tooltip`).

Accanto al livello ci sono le monete. Se l'inventario non è vuoto, sotto le mosse c'è la riga "Inventario" con un pulsante per ogni tipo di oggetto e le sue copie, per esempio "Pozione di Vita x2" (la descrizione è nel `Tooltip`). Premendolo la schermata chiama `turnoConOggetto`; la riga si ricostruisce dopo ogni turno, perché le copie diminuiscono, e sparisce quando l'inventario è vuoto.

Quando si preme un pulsante, la schermata passa la mossa a `turnoAlchimista` e poi rilegge tutto dal modello: vita, reagenti, registro e se l'elemento del nemico è stato scoperto. Finché non è scoperto il riquadro del nemico ha solo un bordo tratteggiato; dopo prende il colore del suo elemento (Zolfo giallo, Mercurio grigio, Sale azzurrino), e una piccola legenda spiega i colori.

Il registro è una `TextArea`, una casella di testo che il giocatore non può modificare (`setEditable(false)`), con l'a capo attivo (`setWrapText(true)`). Le frasi sono separate da una riga vuota. All'inizio era una `ListView`, e le frasi lunghe (per esempio "Bartolomeo usa Polvere Cristallizzante: 20 danni a Divoratore di Cenere") uscivano dal riquadro. Per farle andare a capo nella lista serviva una classe apposta per disegnare le righe: ho scelto la casella di testo, che lo fa da sola con meno codice. Dopo ogni turno la schermata svuota la casella e ci aggiunge tutte le frasi con `appendText`, che fa scorrere il testo fino all'ultimo messaggio (`setText` invece lascia la casella in cima).

Quando lo scontro finisce, al posto dei pulsanti delle mosse e degli oggetti compare un riepilogo: l'esito, le statistiche dello scontro e il pulsante "Continua". La schermata riceve dal navigatore due azioni: una parte appena lo scontro finisce (serve a cancellare il salvataggio se la partita è finita), l'altra quando si preme "Continua".

La schermata non contiene regole del gioco. Per fare una versione web o mobile basterebbe riscrivere questa classe, lasciando il modello com'è.

## Test

`ElementoTest` controlla il ciclo dei vantaggi, gli svantaggi, lo scontro tra elementi uguali e il comportamento di Neutro.

`CombattenteTest` controlla danni, cure, sconfitta, reagenti, il moltiplicatore dei colpi (anche l'arrotondamento: metà di 5 fa 3) e il metodo `usa`, compreso il caso in cui i reagenti non bastano. Una classe astratta non si può creare, quindi i test usano `CombattenteDiProva`, una piccola sottoclasse che esiste solo nella cartella dei test.

`AlchimistaTest` controlla lo stato iniziale, lo strumento di partenza, le mosse iniziali, che le liste delle mosse e delle formule non si possano modificare da fuori e che il nome venga rifiutato se è vuoto o più lungo di 10 caratteri. Controlla i livelli (con poca esperienza non si sale, salendo crescono i massimi e i punti in più restano, si possono salire più livelli insieme) e le formule (si impara fino a 5, non due volte la stessa, la sostituzione mette la nuova al posto della vecchia). Controlla anche il costruttore per i salvataggi: ricrea tutti i dati e rifiuta valori impossibili.

`RicettarioTest` controlla che il ricettario abbia 11 formule, che trovi una formula dal nome (e rifiuti un nome sconosciuto), che proponga sempre 2 formule diverse che l'alchimista non conosce, che possa riproporre una formula iniziale dimenticata e che la lista delle proposte non si possa modificare.

`AzioniTest` controlla cosa fanno attacco base, colpo e Distillazione, e che non si possano creare strumenti o colpi con valori non validi. Un test controlla che i controlli su nome e costo di `AzioneConCosto` valgano anche per le altre sottoclassi (`Preparazione`, `ColpoInnato`, `Attesa`). Controlla anche le descrizioni: devono contenere i numeri veri della mossa.

`EffettiTest` controlla ogni effetto da solo: quanto toglie il Veleno e quando sparisce, che la Corazza dimezzi i colpi ma non il Veleno, che il Catalizzatore valga per un solo colpo e si perda se non viene usato, che la Pietrificazione blocchi solo fino a fine turno, che lo stesso effetto non si sommi e che la lista degli effetti non si possa modificare da fuori. Controlla anche `ColpoConEffetto` (ogni bersaglio riceve un effetto nuovo, nessun effetto su un bersaglio già sconfitto) e `Preparazione` (l'effetto va a chi la usa). Controlla infine che le loro descrizioni comprendano quella dell'effetto.

`OggettiTest` controlla che le pozioni restituiscano vita e reagenti senza superare i massimi, che la descrizione venga dai numeri e che una pozione senza effetto non si possa creare. Controlla le monete (si guadagnano, si spendono, non si spende quello che non si ha), il limite dell'inventario e che usare un oggetto ne tolga una copia sola. Per il mercante controlla che venda quando ci sono monete e spazio, che senza monete non venda e che con l'inventario pieno non faccia pagare niente, e che rifiuti un oggetto che non vende (anche se ha lo stesso nome di uno dei suoi).

`StrumentiTest` controlla gli strumenti e il mercante che li vende: con lo stesso seme il mercante propone gli stessi strumenti, ogni strumento compare una volta sola nelle tre visite, semi diversi cambiano l'ordine. Comprare uno strumento fa pagare e cambia l'attacco base (nome, descrizione e danno con il suo elemento). Senza monete, con lo strumento già in mano o con uno strumento di un'altra visita non si compra.

`NemicoComuneTest` controlla che il nemico usi tutte le sue mosse quando ha i reagenti, solo quelle gratuite quando non li ha, che con lo stesso seme faccia le stesse scelte e che non si possa creare un nemico senza mosse gratuite.

`CombattimentoTest` controlla un turno completo con i messaggi del registro, le statistiche dello scontro, il vantaggio di elemento durante lo scontro, la vittoria (il nemico sconfitto non contrattacca), la sconfitta, che a fine turno solo il nemico recuperi reagenti, il limite di 2 Distillazioni per scontro (e che riparta da zero nello scontro dopo), quando si scopre l'elemento del nemico (dopo la sua prima mossa, mai se muore prima di muovere) e i casi vietati: giocare dopo la fine, usare una mossa sconosciuta o una mossa che non si può pagare. Controlla anche gli effetti dentro lo scontro: il nemico pietrificato salta il turno, il Veleno conta tra i danni inflitti e può vincere lo scontro, se l'alchimista cade il Veleno non agisce più (né quando lo sconfigge il nemico, né quando cade per un effetto di fine turno), la Corazza protegge già dalla risposta del nemico e il Catalizzatore raddoppia il colpo del turno dopo. Il nemico di prova ha una sola mossa, così so sempre cosa farà. Le formule che non sono tra le tre iniziali, l'alchimista del test le impara prima dal ricettario. Per gli oggetti controlla che bere una pozione occupi il turno (il nemico risponde, la pozione sparisce, il registro scrive quanta vita o quanti reagenti si recuperano) e che non si possa usare un oggetto che non si ha, né a scontro finito.

`ZonaTest` controlla i nomi delle zone, a quale zona appartengono i piani, la posizione dentro la zona, quali sono i piani dei guardiani con la loro esperienza e le loro monete doppie, che i piani fuori dalle zone vengano rifiutati e che la Camera del Sigillo sia il piano 13.

`GeneratoreNemiciPerZonaTest` prova 20 semi diversi e controlla ogni volta che nei primi tre piani di ogni zona escano tutti e tre i principi. Controlla anche che ogni volta nasca un nemico nuovo con la vita piena, che i nemici comuni della Fornace abbiano più vita di quelli delle Cantine, che due generatori con lo stesso seme propongano gli stessi nemici in tutti i piani che nei piani 4, 8 e 12 ci siano i tre guardiani e nel 13 l'Ouroboros, e che i piani che non esistono (0 e 14) vengano rifiutati. Un test ricrea l'errore dei guardiani: fa scegliere a un nemico dieci mosse, così il `Random` va avanti, e controlla che i guardiani e l'Ouroboros abbiano comunque lo stesso elemento di un generatore nuovo con lo stesso seme.

`OuroborosTest` controlla che l'Ouroboros cambi forma prima di subire il colpo: la forma nuova è casuale, quindi il test verifica che il danno corrisponda alla forma che ha preso, qualunque sia. Controlla anche che su 50 colpi non tenga mai la stessa forma due volte di fila e non diventi mai Neutro, che prenda sempre la forma annunciata da `getProssimoElemento()`, che il Veleno non lo faccia cambiare e che non si possa creare Neutro.

`GuardianiTest` controlla che il Golem alterni pugno e riposo e che il riposo non faccia niente. Per il Maestro controlla che a 41 punti vita su 80 sia ancora nella prima fase e a 40 passi alla seconda (nuovo elemento, 10 di danno diventano 15), che anche il Veleno lo faccia cambiare, che se cade non cambi elemento e che non si possa creare con due elementi uguali. Per la Chimera controlla che il colpo usi il suo elemento vecchio (10 di Sale contro Zolfo fa 20) e che poi lei prenda quello del colpo, che i colpi neutri non la cambino e che girando le fiale nel verso giusto faccia sempre il doppio. Controlla anche che un `ColpoInnato` cambi elemento insieme a chi lo usa.

`ReliquieTest` controlla che il Cuore di Piombo lasci 1 punto vita una volta sola, che non si consumi con un danno non mortale, che si ricarichi e che nello scontro compaia nel registro; senza Cuore un colpo mortale sconfigge. Controlla che con il Monocolo l'elemento del nemico si veda subito, che la prossima forma dell'Ouroboros si veda solo con il Monocolo e che per un nemico che non cambia forma non si veda niente, che con l'Ampolla una Fiala Ardente contro il Sale faccia 10 invece di 5 ma contro il Mercurio resti 20, e che l'Ampolla non aiuti chi non ce l'ha. Controlla anche che solo i guardiani lascino una reliquia, che battendo il Golem nella partita si ottenga il Cuore (e battendo un nemico comune niente), che scendendo di piano il Cuore torni pronto e che una reliquia si trovi dal nome.

`PartitaTest` usa `GeneratoreDiProva`, una piccola classe che crea sempre lo stesso nemico: in un test cade al primo colpo, in un altro è imbattibile. Prima i generatori di prova erano lambda; da quando l'interfaccia ha anche `getSeme()` una lambda non basta più. Il test controlla l'inizio della partita, la ripresa da un piano qualsiasi (e il rifiuto dei piani che non esistono e di un mercante con un seme diverso da quello del generatore), che non si possa scendere senza aver vinto, il recupero di vita e reagenti (anche che la vita non superi il massimo), che scendendo di piano si perdano gli effetti, che dopo il piano 12 si scenda nella Camera del Sigillo (che non ha una zona), la vittoria solo lì e la sconfitta. Controlla anche l'esperienza e le proposte: senza salire di livello non ci sono proposte, salendo ne arrivano 2, si può imparare una formula proposta (e solo quella), da pieni bisogna dimenticarne una e si può rinunciare. Infine controlla le monete guadagnate scendendo (doppie dal guardiano), che il mercante ci sia solo dopo un guardiano e se ne vada quando lo scontro inizia, che si possa comprare con le monete guadagnate e che lontano dal mercante non si compri niente, né pozioni né strumenti. Dopo le Cantine il mercante vende i due strumenti di quella visita.

`SalvataggioJsonTest` scrive in una cartella temporanea che JUnit crea e cancella da solo (`@TempDir`). Controlla che una partita salvata si ricarichi uguale (livello, esperienza, vita, reagenti, formule, strumento, reliquie, monete, oggetti, piano e seme), che il mercante caricato proponga gli stessi strumenti, anche nella Camera del Sigillo con tutte e tre le reliquie, con lo stesso nemico al suo piano, che un nuovo salvataggio sostituisca il vecchio, che la cartella venga creata se manca e che dopo `cancella()` non resti niente da caricare (cancellare quando non c'è nessun salvataggio non dà errore). Controlla anche i casi senza salvataggio valido: file assente, vuoto, rovinato, senza nome, con valori impossibili, con una formula, uno strumento, una reliquia o un oggetto che non esiste, con più di 3 oggetti o scritto da una versione precedente del gioco (senza livello e formule, senza reliquie, senza oggetti oppure senza strumento).
