---
description: "Čo nasleduje po kliknutí na Podpísať: výber karty, kód k úložisku kľúčov, výber certifikátu a zadanie podpisového PIN-u."
---

# Výber karty a zadanie PIN-u

Po kliknutí na **Podpísať** Autogram zistí, kde máte podpisový certifikát, a vypýta si PIN. Podľa toho, akú kartu máte, prejdete niektorými z týchto krokov:

1. [výber karty](#vyber-karty), ak je z čoho vyberať,
2. [kód k úložisku kľúčov](#kod-k-ulozisku-klucov), ak ho vaša karta má,
3. [výber certifikátu](#vyber-certifikatu),
4. [podpisový PIN](#podpisovy-pin).

Pri ďalších dokumentoch sa väčšina krokov preskočí, pozrite si [Ďalšie podpisy](#dalsie-podpisy).

## Výber karty {#vyber-karty}

Autogram vyhľadá karty vo všetkých pripojených čítačkách. Ak nájde iba jednu kartu, použije ju bez pýtania a tento krok sa nezobrazí.

### Viac kariet vo viacerých čítačkách

K počítaču môžete mať pripojených viac čítačiek naraz, napríklad zabudovanú čítačku s občianskym preukazom a USB čítačku s kartou od zamestnávateľa. Autogram nájde karty vo všetkých a opýta sa **Kde je uložený podpisový certifikát?** Vyberte kartu a kliknite na **Pokračovať**.

![Výber z dvoch kariet](/assets/images/screenshots/sk/token-picker.png)

Karty sú v zozname pomenované podľa typu, napríklad **Občiansky preukaz** alebo **I\.CA SecureStore**. Karta, ktorú ste použili naposledy, je vopred vybraná.

Ak sú vložené dve karty rovnakého typu, napríklad občianske preukazy dvoch ľudí, pod každou je uvedená čítačka, v ktorej je vložená.

![Dva občianske preukazy v dvoch čítačkách](/assets/images/screenshots/sk/token-picker-readers.png)

::: callout info "Ktorá čítačka je ktorá?"
Ak podľa názvu nespoznáte, ktorá čítačka je ktorá, vytiahnite kartu, ktorú nechcete použiť, a kliknite na **Vyhľadať karty znova**. V zozname ostane iba tá druhá.
:::

### Viac certifikátov na jednej karte {#viac-certifikatov-na-jednej-karte}

Niektoré karty majú certifikáty uložené vo viacerých častiach, ktoré sa volajú sloty. Takáto karta je v zozname viackrát a sloty sú očíslované.

![Karta Gemalto IDPrime 940 s dvoma slotmi](/assets/images/screenshots/sk/token-picker-slots.png)

Na karte Gemalto IDPrime 940 býva kvalifikovaný certifikát v inom slote ako ostatné certifikáty. Ak po výbere slotu neuvidíte svoj kvalifikovaný certifikát alebo podpis zlyhá, kliknite na **Podpísať iným certifikátom** a vyberte druhý slot.

Občiansky preukaz má okrem kvalifikovaného certifikátu aj druhý, ktorý sa na kvalifikované podpisovanie nepoužíva. Autogram ho predvolene neponúka. Ak v [Nastaveniach](settings.md#ine) zapnete **Zobraziť EP certifikát občianskeho preukazu**, preukaz bude v zozname dvakrát. Na bežné podpisovanie vyberte **kvalifikovaný**. Druhý certifikát je nekvalifikovaný, takže na podpis ním treba zapnúť aj **Povoliť podpisovanie nekvalifikovanými certifikátmi**.

![Občiansky preukaz s kvalifikovaným a nekvalifikovaným certifikátom](/assets/images/screenshots/sk/token-picker-eid.png)

### Nevidíte svoju kartu? {#nevidite-svoju-kartu}

Ak Autogram kartu nenájde, zobrazí **Nenašla sa žiadna karta**. Skontrolujte, či:

- je karta vložená v čítačke,
- je čítačka pripojená k počítaču,
- máte nainštalovaný obslužný softvér ku karte, napríklad eID klient pre občiansky preukaz.

Potom kliknite na **Vyhľadať karty znova**. Ak sa zobrazí **Čítačka kariet neodpovedá**, odpojte čítačku od počítača, znova ju pripojte a vyhľadajte karty znova. Ak to nepomôže, reštartujte počítač.

Ktorý softvér potrebuje vaša karta, zistíte na stránke [Karty a certifikáty](cards.md).

## Kód k úložisku kľúčov {#kod-k-ulozisku-klucov}

Pri niektorých kartách sa Autogram po výbere karty opýta **Aký je kód k úložisku kľúčov?** Je to kód ku karte, ktorým sa sprístupnia certifikáty na karte. Niektoré karty ho majú, niektoré nie.

![Aký je kód k úložisku kľúčov?](/assets/images/screenshots/sk/card-code.png)

- Ak vaša karta kód má, zadajte ho a kliknite na **Pokračovať**. Dostali ste ho od vydavateľa karty spolu s ostatnými kódmi.
- Ak vaša karta kód nemá, nechajte pole prázdne a kliknite na **Pokračovať**.

Pri občianskom preukaze sa namiesto toho Autogram opýta na BOK, pozrite si [Občiansky preukaz](#obciansky-preukaz).

## Výber certifikátu {#vyber-certifikatu}

Autogram zobrazí certifikáty z vybranej karty. Vyberte ten, ktorým chcete podpisovať, a kliknite na **Podpísať**.

Ponúka iba certifikáty určené na podpisovanie. Ostatné certifikáty na karte, napríklad šifrovací, v zozname nie sú.

![Výber certifikátu](/assets/images/screenshots/sk/certificate-picker.png)

Kým Autogram overuje certifikáty, tlačidlo **Podpísať** je neaktívne a píše **Overuje sa platnosť certifikátov…**.

![Overovanie certifikátov](/assets/images/screenshots/sk/certificate-picker-checking.png)

Autogram zisťuje:

- **či certifikát nebol zrušený**, napríklad po strate karty. Pýta sa na to certifikačnej autority, ktorá ho vydala, preto potrebuje pripojenie na internet.
- **či je certifikát kvalifikovaný** podľa dôveryhodných zoznamov krajín zapnutých v [Nastaveniach](settings.md#overovanie-podpisov). Kvalifikovaný elektronický podpis vytvoríte iba kvalifikovaným certifikátom.

Overovanie zvyčajne trvá zlomok sekundy. Krátko po spustení Autogramu ešte počká, kým sa načítajú dôveryhodné zoznamy, a tlačidlo vtedy píše **Načítavajú sa dôveryhodné zoznamy…**. Pri platnom kvalifikovanom certifikáte sa nič nezobrazí. Inak je pri certifikáte štítok. Ak Autogram zistí o certifikáte viac vecí naraz, štítok ukáže tú najdôležitejšiu.

![Certifikáty so štítkami po overení](/assets/images/screenshots/sk/certificate-picker-checks.png)

| Štítok | Čo znamená | Dá sa ním podpísať? |
| --- | --- | --- |
| **Zrušený certifikát** | Certifikačná autorita certifikát zrušila. Podpis ním nie je platný. | Iba ak je v [Nastaveniach](settings.md#bezpecnost) zapnuté **Povoliť podpisovanie exspirovanými a zrušenými certifikátmi** |
| **Nekvalifikovaný certifikát** | Certifikát nie je kvalifikovaný podľa dôveryhodných zoznamov. | Iba ak je v [Nastaveniach](settings.md#bezpecnost) zapnuté **Povoliť podpisovanie nekvalifikovanými certifikátmi** |
| **Platnosť sa nepodarilo overiť** | Autogram nezistil, či certifikát nebol zrušený. Napríklad nemá pripojenie na internet. | Áno |
| **Kvalifikáciu sa nepodarilo overiť** | Autogram nezistil, či je certifikát kvalifikovaný. Napríklad sa nepodarilo stiahnuť dôveryhodný zoznam krajiny, v ktorej bol certifikát vydaný, alebo túto krajinu nemáte pridanú v [Nastaveniach](settings.md#overovanie-podpisov). | Áno |
| **Exspirovaný certifikát** | Platnosť certifikátu uplynula. Takéto certifikáty sa zobrazia, iba ak je v Nastaveniach zapnuté **Povoliť podpisovanie exspirovanými a zrušenými certifikátmi**. | Áno |

Ak sa niektorý certifikát nepodarilo overiť, Autogram na to pod zoznamom upozorní. Podpísať ním môžete aj tak, napríklad keď práve nemáte pripojenie na internet. Nie je však isté, či bude podpis v poriadku.

![Certifikáty, ktoré sa nepodarilo overiť](/assets/images/screenshots/sk/certificate-picker-offline.png)

Ak certifikát vydala certifikačná autorita z krajiny, ktorú nemáte pridanú v [Nastaveniach](settings.md#overovanie-podpisov), Autogram nevie overiť, či je kvalifikovaný, a pod certifikátmi na to upozorní. Kliknite na tlačidlo v upozornení, napríklad **Pridať krajinu Nemecko**: Autogram krajinu pridá v nastaveniach a certifikáty overí znova. Podpísať môžete aj bez toho.

![Upozornenie, že Autogram nemá nastavené overovanie certifikátov z krajiny, s tlačidlom, ktoré ju pridá](/assets/images/screenshots/sk/certificate-picker-country-off.png)

Ak nie je kvalifikovaný žiadny certifikát, Autogram pod nimi zobrazí radu s odkazom **Otvoriť nastavenia**. Podpisovanie nekvalifikovanými certifikátmi môžete povoliť v časti [Bezpečnosť](settings.md#bezpecnost). Keď nastavenia zatvoríte, výber certifikátu sa zobrazí znova.

![Rada, keď nie je kvalifikovaný žiadny certifikát](/assets/images/screenshots/sk/certificate-picker-hint.png)

## Podpisový PIN {#podpisovy-pin}

Nakoniec zadáte v okne Autogramu podpisový PIN, pri niektorých kartách sa volá QPIN.

![Zadanie podpisového PIN-u](/assets/images/screenshots/sk/pin-dialog.png)

Pri väčšine kariet sú kódy aj PIN-y iba číslice. Ak napíšete iný znak, napríklad písmeno, Autogram ho do poľa nezapíše a upozorní vás na to.

![Upozornenie, že podpisový PIN môže obsahovať iba číslice](/assets/images/screenshots/sk/pin-dialog-digits.png)

::: callout warning "Pozor na počet pokusov"
Karta sa po niekoľkých nesprávne zadaných PIN-och zablokuje. Ak si PIN nie ste istí, podpisovanie radšej zrušte.
:::

## Občiansky preukaz {#obciansky-preukaz}

Pri občianskom preukaze zadávate dva kódy, oba v okne Autogramu.

Keď sa Autogram pripája ku karte, opýta sa na BOK (bezpečnostný osobný kód).

![Aký je BOK k občianskemu preukazu?](/assets/images/screenshots/sk/eid-bok-dialog.png)

Pri podpise sa opýta na podpisový PIN. Pri podpisovaní [viacerých dokumentov naraz](batch.md) ho zadáte iba raz pre všetky dokumenty.

![Aký je podpisový PIN k občianskemu preukazu?](/assets/images/screenshots/sk/eid-pin-dialog.png)

BOK aj podpisový PIN majú 6 číslic. Ak zadáte kratší alebo dlhší kód, Autogram vás upozorní a na kartu ho nepošle, takže sa nezaráta ako nesprávny pokus.

![Upozornenie, že BOK musí mať 6 číslic](/assets/images/screenshots/sk/eid-bok-dialog-length.png)

## Ďalšie podpisy {#dalsie-podpisy}

Vybraný certifikát si Autogram pamätá. Ďalšie dokumenty podpíšete tlačidlom **Podpísať ako …** s vaším menom a kartu ani certifikát už nevyberáte.

Po 5 minútach nečinnosti sa spojenie s kartou ukončí a pri ďalšom podpise sa PIN zadáva znova. Čas nastavíte v [Nastaveniach](settings.md#podpisovanie).

Ak chcete podpísať iným certifikátom alebo inou kartou, kliknite na **Podpísať iným certifikátom**.
