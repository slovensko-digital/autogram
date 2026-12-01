---
description: "How to set up Autogram to work through a proxy server and which addresses to allow on the proxy server or firewall for signing and for signature validation."
---

# Proxy

If computers reach the internet through a proxy server, set it in the [Settings](settings.md#other) in the **HTTP proxy** field. When signing from the [command line](cli.md), enter it with the `--proxy` option. Autogram does not support proxy authentication.

If the proxy server or firewall allows only listed addresses, allow the addresses for what you use Autogram for.
Autogram connects over both HTTP (port 80) and HTTPS (port 443). The Slovak trusted list, timestamps and certificate checks work only over HTTP, so allowing HTTPS alone is not enough.

## For signing {#for-signing}

If you sign unsigned documents with a Slovak certificate, for example the Slovak ID card, these addresses are enough:

| What for | Addresses |
| --- | --- |
| Trusted lists, from which Autogram finds out whether your certificate is qualified | `https://ec.europa.eu/tools/lotl/`, `http://tl.nbu.gov.sk` |
| Checking that your certificate has not been revoked | servers of the certification authority that issued it, see the table below |
| Timestamps, if you add them | `http://timestamp.sectigo.com` and `http://tsa.belgium.be`, or your own [timestamp sources](settings.md#signing) |
| Financial Administration forms | `https://forms-slovensko-digital.s3.eu-central-1.amazonaws.com` |
| Forms from slovensko.sk | `https://www.slovensko.sk` |
| Business Register forms | `eformulare.justice.sk` and `www.justice.gov.sk`, over both HTTP and HTTPS |
| Update checks (the Microsoft Store version does not make them) | `https://api.github.com` |

Autogram downloads the schema of a form and how to display it only when it does not receive them together with the form, for example when you sign a form saved in a file.

Servers of certification authorities that Autogram asks whether a certificate has been revoked:

| Certificate | Addresses |
| --- | --- |
| Slovak ID card | `http://svkeidaca2-ocsp.disig.sk` and `http://cdn.disig.sk`. If the OCSP server does not answer, also `http://ecdp1.disig.sk` and `http://ecdp2.disig.sk`. |
| Slovak ID card with an older certificate (issued by SVK eID ACA) | `http://svkeidaca-ocsp.disig.sk` |
| Disig | `http://qca4-ocsp.disig.sk`, `http://cdp1.disig.sk`, `http://cdp2.disig.sk` |
| NASES | `http://snca4-ocsp.snca.gov.sk`, `http://cdp1.snca.gov.sk`, `http://cdp2.snca.gov.sk` |
| I.CA (První certifikační autorita) | `http://ocsp.ica.cz`, `http://qcrldp1.ica.cz`, `http://qcrldp2.ica.cz`, `http://qcrldp3.ica.cz` |
| Ardaco | `http://tsp.ardaco.com` |
| brainit.sk (NFQES) | `http://ocsp.nfqes.sk` |
| Ministry of Defence of the Slovak Republic | `http://ocsp.mil.sk`, `http://crl.mil.sk`, `http://pki.mil.sk`, `http://www.pki.mil.sk` |

The addresses for the Slovak ID card were verified with a real certificate, those of the other certification authorities are from the Slovak trusted list. The exact addresses are written in each certificate, in the *Authority Information Access* and *CRL Distribution Points* fields.

If you sign with a certificate from another country, also allow its trusted list, see [For signature validation](#for-signature-validation). For Czech certificates, it is `https://tsl.gov.cz`.

In the [Settings](settings.md#signature-validation), keep only the countries you need turned on, for example just Slovakia. Autogram does not download the trusted lists of countries that are turned off. If they stayed on and the firewall dropped the connections to them, Autogram would wait in the certificate selection until downloading them fails.

If you do not allow these addresses, you can still sign. The [certificate selection](card-and-pin.md#choosing-the-certificate) then shows **Validity could not be verified** or **Qualification could not be verified**. Without access to timestamps or forms, Autogram reports an error.

## For signature validation {#for-signature-validation}

When you open a document that is already signed, Autogram validates its signatures. It does so also when you only add your signature to the document. Besides the addresses [for signing](#for-signing), it then also needs these:

| What for | Addresses |
| --- | --- |
| Trusted lists of the countries the certificates of signatures and timestamps come from | see the tables below |
| Checking that the certificates of signatures and timestamps have not been revoked | servers of the certification authorities that issued them, for example `http://ocsp.sectigo.com`, `http://crl.sectigo.com` and `http://crt.sectigo.com` for Sectigo timestamps, or `http://ocsp.eidpki.belgium.be`, `http://crl.eidpki.belgium.be` and `http://crt.eidpki.belgium.be` for Belgian timestamps |
| Signature policy, if the signature refers to one | the address given in the signature |

The addresses in the last two rows depend on who signed the document, so they cannot be listed in advance. If you do not allow them, the validation result will not be complete.

Trusted lists of the countries that are turned on in the [Settings](settings.md#signature-validation) by default:

| Country | Address |
| --- | --- |
| Slovakia | `http://tl.nbu.gov.sk` |
| Czechia | `https://tsl.gov.cz` |
| Austria | `https://www.signatur.rtr.at` |
| Poland | `https://www.nccert.pl` |
| Hungary | `https://www.nmhh.hu` |
| Belgium | `https://tsl.belgium.be` |
| Netherlands | `https://www.rdi.nl` |
| Spain | `https://tsl.digital.gob.es` |

Other countries you can turn on:

| Country | Address | Country | Address |
| --- | --- | --- | --- |
| Bulgaria | `https://crc.bg` | Italy | `https://eidas.agid.gov.it` |
| Croatia | `https://gov.hr` | Latvia | `https://trustlist.gov.lv` |
| Cyprus | `https://dec.dmrid.gov.cy` | Lithuania | `https://rrt.lt` |
| Denmark | `https://www.digst.dk`, `https://digst.dk` | Luxembourg | `https://trusted-list.lu` |
| Estonia | `https://sr.riik.ee` | Malta | `https://tsl.mca.org.mt` |
| Finland | `https://dp.trustedlist.fi` | Portugal | `https://www.gns.gov.pt` |
| France | `https://messervices.cyber.gouv.fr` | Romania | `https://trustedlist.adr.gov.ro` |
| Germany | `https://tl.bundesnetzagentur.de` | Slovenia | `https://www.tl.gov.si` |
| Greece | `https://www.eett.gr` | Sweden | `https://trustedlist.pts.se` |
| Ireland | `https://eidas.gov.ie` | | |

Autogram takes the addresses of the countries' lists from the list of the European Commission, so they can change without a new version of Autogram. The tables show the state of December 2026.

## More details

- When downloading trusted lists and CRLs, Autogram follows redirects. That is why Denmark has two addresses.
- For certificate checks and form downloads, Autogram does not connect to addresses in the internal network. If the company DNS server resolves one of the addresses above to an internal IP address, the connection fails.
