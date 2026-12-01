---
description: "Ako nastaviť Autogram na prácu cez proxy server a ktoré adresy treba na proxy serveri alebo firewalle povoliť na podpisovanie a na overovanie podpisov."
---

# Proxy

Ak počítače pristupujú na internet cez proxy server, nastavte ho v [Nastaveniach](settings.md#ine) v poli **HTTP proxy**. Pri podpisovaní z [príkazového riadka](cli.md) ho zadajte prepínačom `--proxy`. Prihlasovanie do proxy servera Autogram nepodporuje.

Ak proxy server alebo firewall povoľuje iba vybrané adresy, povoľte adresy podľa toho, na čo Autogram používate.
Autogram sa pripája cez HTTP (port 80) aj HTTPS (port 443). Slovenský dôveryhodný zoznam, časové pečiatky a overovanie certifikátov fungujú iba cez HTTP, preto nestačí povoliť len HTTPS.

## Na podpisovanie {#na-podpisovanie}

Ak podpisujete nepodpísané dokumenty slovenským certifikátom, napríklad občianskym preukazom, stačia tieto adresy:

| Na čo | Adresy |
| --- | --- |
| Dôveryhodné zoznamy, podľa ktorých Autogram zistí, či je váš certifikát kvalifikovaný | `https://ec.europa.eu/tools/lotl/`, `http://tl.nbu.gov.sk` |
| Overenie, či váš certifikát nebol zrušený | servery certifikačnej autority, ktorá ho vydala, pozrite tabuľku nižšie |
| Časové pečiatky, ak ich pridávate | `http://timestamp.sectigo.com` a `http://tsa.belgium.be` alebo vaše vlastné [zdroje časových pečiatok](settings.md#podpisovanie) |
| Formuláre finančnej správy | `https://forms-slovensko-digital.s3.eu-central-1.amazonaws.com` |
| Formuláre zo slovensko.sk | `https://www.slovensko.sk` |
| Formuláre obchodného registra | `eformulare.justice.sk` a `www.justice.gov.sk`, cez HTTP aj HTTPS |
| Kontrola aktualizácií (verzia z Microsoft Store ju nerobí) | `https://api.github.com` |

Schému formulára a jeho zobrazenie Autogram sťahuje, iba ak ich nedostane spolu s formulárom, napríklad keď podpisujete formulár uložený v súbore.

Servery certifikačných autorít, na ktorých Autogram overuje, či certifikát nebol zrušený:

| Certifikát | Adresy |
| --- | --- |
| Občiansky preukaz | `http://svkeidaca2-ocsp.disig.sk` a `http://cdn.disig.sk`. Ak OCSP server neodpovie, aj `http://ecdp1.disig.sk` a `http://ecdp2.disig.sk`. |
| Občiansky preukaz so starším certifikátom (vydavateľ SVK eID ACA) | `http://svkeidaca-ocsp.disig.sk` |
| Disig | `http://qca4-ocsp.disig.sk`, `http://cdp1.disig.sk`, `http://cdp2.disig.sk` |
| NASES | `http://snca4-ocsp.snca.gov.sk`, `http://cdp1.snca.gov.sk`, `http://cdp2.snca.gov.sk` |
| I.CA (První certifikační autorita) | `http://ocsp.ica.cz`, `http://qcrldp1.ica.cz`, `http://qcrldp2.ica.cz`, `http://qcrldp3.ica.cz` |
| Ardaco | `http://tsp.ardaco.com` |
| brainit.sk (NFQES) | `http://ocsp.nfqes.sk` |
| Ministerstvo obrany SR | `http://ocsp.mil.sk`, `http://crl.mil.sk`, `http://pki.mil.sk`, `http://www.pki.mil.sk` |

Adresy pri občianskom preukaze sú overené na skutočnom certifikáte, adresy ostatných certifikačných autorít sú podľa slovenského dôveryhodného zoznamu. Presné adresy sú zapísané v každom certifikáte, v položkách *Prístup k informáciám o autorite* a *Distribučné body CRL*.

Ak podpisujete certifikátom z inej krajiny, povoľte aj jej dôveryhodný zoznam, pozrite si [Na overovanie podpisov](#na-overovanie-podpisov). Pre české certifikáty je to `https://tsl.gov.cz`.

V [Nastaveniach](settings.md#overovanie-podpisov) nechajte zapnuté iba krajiny, ktoré potrebujete, napríklad len Slovensko. Dôveryhodné zoznamy vypnutých krajín Autogram nesťahuje. Ak by zostali zapnuté a firewall by spojenia na ne zahadzoval, Autogram by pri výbere certifikátu čakal, kým ich sťahovanie zlyhá.

Ak tieto adresy nepovolíte, podpisovať sa dá aj tak. Vo [výbere certifikátu](card-and-pin.md#vyber-certifikatu) sa však zobrazí **Platnosť sa nepodarilo overiť** alebo **Kvalifikáciu sa nepodarilo overiť**. Bez prístupu k časovým pečiatkam alebo k formulárom Autogram ohlási chybu.

## Na overovanie podpisov {#na-overovanie-podpisov}

Keď otvoríte dokument, ktorý už je podpísaný, Autogram overí jeho podpisy. Robí to aj vtedy, keď k dokumentu iba pridávate svoj podpis. Okrem adries [na podpisovanie](#na-podpisovanie) potom potrebuje aj tieto:

| Na čo | Adresy |
| --- | --- |
| Dôveryhodné zoznamy krajín, z ktorých pochádzajú certifikáty podpisov a časových pečiatok | podľa tabuľky nižšie |
| Overenie, či certifikáty podpisov a časových pečiatok neboli zrušené | servery certifikačných autorít, ktoré ich vydali, napríklad `http://ocsp.sectigo.com`, `http://crl.sectigo.com` a `http://crt.sectigo.com` pre časové pečiatky Sectigo alebo `http://ocsp.eidpki.belgium.be`, `http://crl.eidpki.belgium.be` a `http://crt.eidpki.belgium.be` pre belgické časové pečiatky |
| Politika podpisu, ak sa na ňu podpis odvoláva | adresa uvedená v podpise |

Adresy v posledných dvoch riadkoch závisia od toho, kto dokument podpísal, preto sa nedajú vymenovať vopred. Ak ich nepovolíte, výsledok overenia nebude úplný.

Dôveryhodné zoznamy krajín, ktoré sú v [Nastaveniach](settings.md#overovanie-podpisov) zapnuté predvolene:

| Krajina | Adresa |
| --- | --- |
| Slovensko | `http://tl.nbu.gov.sk` |
| Česko | `https://tsl.gov.cz` |
| Rakúsko | `https://www.signatur.rtr.at` |
| Poľsko | `https://www.nccert.pl` |
| Maďarsko | `https://www.nmhh.hu` |
| Belgicko | `https://tsl.belgium.be` |
| Holandsko | `https://www.rdi.nl` |
| Španielsko | `https://tsl.digital.gob.es` |

Ostatné krajiny, ktoré môžete zapnúť:

| Krajina | Adresa | Krajina | Adresa |
| --- | --- | --- | --- |
| Bulharsko | `https://crc.bg` | Lotyšsko | `https://trustlist.gov.lv` |
| Cyprus | `https://dec.dmrid.gov.cy` | Luxembursko | `https://trusted-list.lu` |
| Dánsko | `https://www.digst.dk`, `https://digst.dk` | Malta | `https://tsl.mca.org.mt` |
| Estónsko | `https://sr.riik.ee` | Nemecko | `https://tl.bundesnetzagentur.de` |
| Fínsko | `https://dp.trustedlist.fi` | Portugalsko | `https://www.gns.gov.pt` |
| Francúzsko | `https://messervices.cyber.gouv.fr` | Rumunsko | `https://trustedlist.adr.gov.ro` |
| Grécko | `https://www.eett.gr` | Slovinsko | `https://www.tl.gov.si` |
| Chorvátsko | `https://gov.hr` | Švédsko | `https://trustedlist.pts.se` |
| Írsko | `https://eidas.gov.ie` | Taliansko | `https://eidas.agid.gov.it` |
| Litva | `https://rrt.lt` | | |

Adresy zoznamov jednotlivých krajín Autogram berie zo zoznamu Európskej komisie, takže sa môžu zmeniť aj bez novej verzie Autogramu. Tabuľky zodpovedajú stavu z decembra 2026.

## Ďalšie podrobnosti

- Pri sťahovaní dôveryhodných zoznamov a CRL Autogram nasleduje presmerovania. Preto sú pri Dánsku dve adresy.
- Na overovanie certifikátov a sťahovanie formulárov sa Autogram nepripojí na adresy vo vnútornej sieti. Ak firemný DNS server preloží niektorú z uvedených adries na vnútornú IP adresu, spojenie zlyhá.
