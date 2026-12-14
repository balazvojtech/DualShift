# DualShift

## 1. Používateľská príručka

### Popis hry
DualShift je jednoduchá 2D survival hra vytvorená v jazyku Java. Hráč ovláda postavu na mape, snaží sa prežiť čo najdlhšie a porážať nepriateľov, ktorí sa postupne objavujú okolo neho. Hra je inšpirovaná napr. hrou Vampire Survivor alebo Holocure.

Ako taký twist som spravil prepínanie medzi dvoma dimenziami. Po určitom počte zabití sa hráč dočasne dostane do špeciálnej shifted dimenzie, v ktorej je rýchlejší a jeho zbrane sú silnejšie. Zároveň sa mení aj vzhľad hry a niektoré steny sa správajú inak.

### Hra
Po spustení sa zobrazí hlavné menu. V menu sa nachádzajú tlačidlá „Play“ a „Quit“. Po smrti hráča sa zobrazí obrazovka Game Over, kde si môže hráč vybrať, či chce skúsiť hru znova, vrátiť sa do menu alebo aplikáciu ukončiť.

Pohyb hráča sa ovláda klávesmi **WSAD**. Hráč nemusí manuálne strieľať, pretože zbrane útočia automaticky na najbližšieho nepriateľa. Pri zvýšení levelu sa hra pozastaví a zobrazí sa menu s výberom vylepšenia. Vtedy hráč kliknutím myšou vyberie jednu z ponúknutých možností.

Cieľom hry je prežiť čo najdlhšie. Hráč má obmedzený počet životov a keď sa dotkne nepriateľa alebo ho trafí nepriateľská strela, stráca určité množstvo životov. Za porazených nepriateľov získava xp-čka. Po nazbieraní dostatočného počtu xp-čok sa zvýši level hráča a zobrazia sa upgrady. Hra končí, keď hráč umrie.

### Zbrane a vylepšenia
Hráč začína so základnou zbraňou `BasicBlast`. Počas hry môže získavať nové zbrane alebo vylepšovať tie, ktoré už vlastní. V hre som vytvoril tieto zbrane:

- **BasicBlast** - základná rýchla zbraň, ktorá strieľa na najbližšieho nepriateľa
- **SpreadGun** - strieľa viac projektilov naraz v rozptyle
- **PhaseCannon** - silnejšia zbraň s laserom
- **OrbitingMace** - vytvára objekty, ktoré sa točia okolo hráča a robia damage pri kontakte

Každá zbraň má viac levelov. Vylepšovaním sa mení napríklad damage, rýchlosť strieľania, počet projektilov alebo dosah útoku.

### Shifted dimenzia
Po nazbieraní 20 killov sa aktivuje shifted dimenzia. Tá trvá obmedzený čas a počas nej má hráč výhodu - pohybuje sa rýchlejšie a zbrane majú väčšiu silu aj rýchlosť. V HUD-e je vidieť, koľko zabití chýba do aktivácie shiftu, prípadne koľko času ešte shifted dimenzia potrvá.

---

## 2. Programátorská príručka

Projekt je naprogramovaný v jazyku Java a používa Swing na vytvorenie okna, vykresľovanie hry a spracovanie používateľského vstupu. Kód je rozdelený do viacerých balíkov podľa toho, akú časť hry riešia (`core`, `ui`, `game`, `entities`, `weapons`, `map`, ...). Toto rozdelenie mi pomohlo udržať projekt prehľadný, pretože každá časť má svoju zodpovednosť.

Aplikácia sa spúšťa cez triedu `Launcher` v balíku `core`. Tá vytvorí hlavné okno pomocou `JFrame`, nastaví jeho veľkosť, vloží doň `GamePanel` a následne spustí herný loop.

Trieda `GameLoop` pravidelne volá metódy `update()` a `repaint()` na hernom paneli. Hra cieli približne na 60 fps, takže jeden frame trvá asi 16 milisekúnd. Herná slučka je jednoduchá, ale na tento typ projektu úplne postačuje. Konštanty ako veľkosť okna a veľkosť tile-u sú uložené v triede `Config`. V projekte je nastavené rozlíšenie 1400x800 pixelov a veľkosť jedného tile-u je 48 pixelov.

### Herný panel a stavy hry
Hlavným vizuálnym a riadiacim prvkom je trieda `GamePanel`. Tá dedí zo Swing triedy `JPanel` a rieši viac vecí naraz, ako napríklad prepínanie medzi hlavným menu, hraním a game over obrazovkou, vykresľovanie pozadia, vytváranie a odstraňovanie tlačidiel atď.

Stav hry je reprezentovaný enumom `GameState`. Vďaka tomu sa dá jednoducho rozlíšiť, či sa má vykresľovať menu, aktívna hra alebo game over obrazovka.

Samotné menu obrazovky sú riešené samostatnými triedami, napríklad `MainMenuScreen` a `GameOverScreen`. Tlačidlá v menu sú reprezentované triedou `MenuButton` a ich akcie sú oddelené pomocou tried `MenuAction` a `MenuActionType`.

### Hlavná herná logika
Najdôležitejšia trieda celej hry je `Game`. Tá predstavuje jednu prebiehajúcu hru. V sebe uchováva mapu, hráča, nepriateľov, zbrane, aktuálne XP, level hráča, počet zabití a informácie o shifted dimenzii.

Pri každom update sa v triede `Game` najprv skontroluje, či nie je otvorené level-up menu. Ak hráč práve vyberá vylepšenie, herná logika sa nepohybuje ďalej. Ak hra normálne beží, aktualizuje sa stav dimenzie, hráč, nepriatelia a zbrane. Potom sa spracujú získané skúsenosti za zabitých nepriateľov.

Levelovanie je riešené cez XP systém. Každý nepriateľ pridá po smrti jeden xp bod. Keď hráč nazbiera dosť xp, zvýši sa jeho level a vytvoria sa náhodné možnosti vylepšenia. Tieto možnosti sú uložené ako objekty `LevelUpOption`, ktorá obsahuje akciu, ktorá sa vykoná po kliknutí.

### Systém hráča a entít
Základom pre objekty v hre je trieda `Entity`, ktorá uchováva pozíciu, rozmery a zdravie. Pohyblivé entity rozširujú triedu `MovingEntity`, ktorá pridáva rýchlosť, pohyb a kolíznu logiku.

Hráč je reprezentovaný triedou `Player`. Pohyb hráča sa spracováva podľa vstupu z klávesnice. Pri stlačení kláves **WASD** sa vytvorí smerový vektor, ktorý sa normalizuje, aby šikmý pohyb nebol rýchlejší ako priamy. Ak je aktívna shifted dimenzia, rýchlosť hráča sa zvýši.

Hráč má tiež krátku dobu nezraniteľnosti po zásahu, aby pri kontakte s nepriateľom nestratil všetky životy okamžite.

### Nepriatelia a ich správanie
Nepriateľov spravuje trieda `EnemyManager`. Tá má na starosti ich spawnovanie, aktualizáciu, vykresľovanie a počítanie XP za porazených nepriateľov. Nepriatelia sa spawnujú na náhodných pozíciách na mape, ale len vtedy, keď je dané miesto voľné a nie je príliš blízko hráča. V hre sú dva typy nepriateľov. Trieda `Enemy` predstavuje základného nepriateľa, ktorý sa snaží dostať k hráčovi. Na pohyb používa hľadanie cesty pomocou triedy `Pathfinder`. Tá pracuje s BFS algoritmom nad tile mapou. Ak má nepriateľ priamu viditeľnosť na cieľ, vie preskočiť zbytočné body cesty a ísť priamo.

Trieda `RangedEnemy` rozširuje základného nepriateľa. Tento typ nepriateľa si drží ako keby odstup od hráča. Ak je príliš ďaleko, približuje sa, ale keď je v dobrej vzdialenosti, pohybuje sa skôr bokom a strieľa projektily. Strieľa iba vtedy, keď má na hráča priamu viditeľnosť.

Obtiažnosť hry sa postupne zvyšuje podľa levelu hráča. S vyšším levelom sa môže objaviť viac nepriateľov, skracuje sa interval spawnovania a zvyšujú sa ich štatistiky.

### Mapa a kolízie
Mapa je uložená v textovom súbore `level1.txt` a načítava ju trieda `MapLoader`. Mapa má pevne nastavené rozmery 50x50. Každá hodnota v súbore predstavuje určitý typ políčka.

Trieda `GridMap` premení číselné dáta mapy na konkrétne objekty tile-ov. V projekte existuje `FloorTile` (podlaha), `WallTile` (pevná stena) a `PhaseWallTile` (stena, ktorá sa mení podľa aktuálnej dimenzie).

Kolízie sa kontrolujú podľa rohov entity. Pri pohybe sa najprv testuje posun na osi X a potom na osi Y. Vďaka tomu sa hráč aj nepriatelia môžu prirodzene posúvať popri stenách a moc sa nezasekávajú.

### Zbrane a projektily
Systém zbraní je postavený na abstraktnej triede `Weapon`. Každá zbraň má názov, maximálny level, aktuálny level a cooldown. Trieda `Weapon` rieši všeobecnú logiku, napríklad odpočítavanie cooldownu, kontrolu, či môže zbraň strieľať, levelovanie a hľadanie uhla na najbližšieho nepriateľa.

Konkrétne zbrane implementujú vlastné správanie v metóde `shoot()`. Napríklad `BasicBlast` strieľa jeden alebo viac projektilov na najbližšieho nepriateľa, `SpreadGun` vytvorí širší rozptyl striel, `PhaseCannon` vystrelí dlhší laser a `OrbitingMace` namiesto streľby vytvára objekty obiehajúce okolo hráča.

Zbrane spravuje trieda `Weapons`. Tá uchováva zoznam aktívnych zbraní a zoznam ich objektov vo svete. Zároveň vytvára level-up možnosti. Pri level-upe sa môže buď zvýšiť level existujúcej zbrane, alebo odomknúť nová zbraň.

Počas shifted dimenzie sa zbraniam zvyšuje rýchlosť a poškodenie. Táto logika je spoločná pre všetky zbrane a nachádza sa priamo v triede `Weapon`.

### GUI
Vykresľovanie hry je rozdelené medzi viacero tried. `GamePanel` pripraví grafický kontext a podľa stavu hry rozhodne, či sa kreslí menu alebo aktívna hra. Samotnú hernú scénu kreslí trieda `GameView`, ktorá používa jednoduchú kameru, ktorá posúva scénu tak, aby bol hráč približne v strede obrazovky. Najprv sa vykreslí mapa, potom herné objekty ako nepriatelia, projektily a hráč. Následne sa vykreslí HUD.

HUD je riešený v triede `GameHud`. Zobrazuje level hráča, XP, životy, počet zabití a stav shift mechaniky. Ak je aktívna shifted dimenzia, zmenia sa aj niektoré farby na HUD-e a zobrazí sa informácia hore na obrazovke o tom, že je hráč v tej druhej dimenzii.

Level-up menu je samostatná časť používateľského rozhrania. Keď hráč získa nový level, hra sa zastaví a zobrazia sa možnosti vylepšenia. Po kliknutí na jednu možnosť sa jej akcia vykoná a hra pokračuje.

Projekt som sa snažil navrhnúť tak, aby bol rozšíriteľný. Novú zbraň je možné pridať vytvorením ďalšej triedy, ktorá dedí z `Weapon`. Nový typ nepriateľa by sa dal podobne vytvoriť rozšírením triedy `Enemy`. Mapa je oddelená v textovom súbore, takže sa dá upravovať bez zásahu do hlavnej logiky hry.

Pôvodný plán bolo implementovať výber z viacerých levelov, ale kvôli času som sa hlavne sústredil na hru.

Ako možné budúce vylepšenia by sa dali doplniť zvuky, animácie, ukladanie najlepšieho skóre, ďalšie typy nepriateľov...

### Použitie Graphics2D
V projekte používam triedu `Graphics2D`, ktorá je súčasťou knižnice Java AWT. Slúži na vykresľovanie grafických prvkov do okna hry, napríklad hráča, nepriateľov, projektilov, mapy, HUD rozhrania alebo menu. Oproti základnej triede `Graphics` poskytuje rozšírené možnosti kreslenia, ako je práca s farbami, tvarmi, textom a podobne, čo mi umožnilo prispôsobiť si vzhľad hry.

V mojej hre sa `Graphics2D` používa hlavne v triede `GamePanel`, kde sa nachádza v metóde `paintComponent(Graphics g)`.

Tento objekt sa následne posúva ďalším častiam hry, ktoré sa majú vykresliť. Napríklad trieda `GameView` pomocou neho vykresľuje mapu, entity a herné rozhranie. Každý objekt, ktorý implementuje rozhranie `Drawable`, má vlastnú metódu `draw(Graphics2D g2)`, v ktorej definuje svoj vzhľad.

Príkladom je hráč v triede `Player`, kde sa pomocou `Graphics2D` nastaví farba a vykreslí sa obdĺžnik reprezentujúci postavu. Podobne sa `Graphics2D` používa aj pri vykresľovaní mapy, stien, projektilov, životov atď. Pri pohybe kamery sa využíva aj metóda `translate`, ktorá posúva celý herný svet tak, aby bol hráč zobrazený približne v strede obrazovky.
