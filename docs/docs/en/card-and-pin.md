---
description: "What happens after you click Sign: choosing the card, the keystore password, choosing the certificate and entering the signing PIN."
---

# Choosing a card and entering the PIN

After you click **Sign**, Autogram finds out where your signing certificate is and asks for the PIN. Depending on your card, you go through some of these steps:

1. [choosing the card](#choosing-the-card), if there is anything to choose from,
2. [the keystore password](#keystore-password), if your card has one,
3. [choosing the certificate](#choosing-the-certificate),
4. [the signing PIN](#signing-pin).

For further documents most of the steps are skipped, see [Further signatures](#further-signatures).

## Choosing the card {#choosing-the-card}

Autogram searches all connected readers for cards. If it finds only one card, it uses it without asking and this step does not appear.

### Several cards in several readers

You can have several readers connected to your computer at once, for example a built-in reader with your Slovak ID card and a USB reader with a card from your employer. Autogram finds the cards in all of them and asks **Where is your signing certificate stored?** Choose the card and click **Continue**.

![Choosing from two cards](/assets/images/screenshots/en/token-picker.png)

The cards in the list are named after their type, for example **Slovak ID card (eID client)** or **I\.CA SecureStore**. The card you used last time is preselected.

If two cards of the same type are inserted, for example the ID cards of two people, each shows the reader it is inserted in.

![Two ID cards in two readers](/assets/images/screenshots/en/token-picker-readers.png)

::: callout info "Which reader is which?"
If you cannot tell the readers apart by their names, take out the card you do not want to use and click **Search for cards again**. Only the other one stays in the list.
:::

### Several certificates on one card {#several-certificates-on-one-card}

Some cards store certificates in several parts called slots. Such a card appears in the list several times and the slots are numbered.

![Gemalto IDPrime 940 card with two slots](/assets/images/screenshots/en/token-picker-slots.png)

On a Gemalto IDPrime 940 card, the qualified certificate is often in a different slot than the other certificates. If you do not see your qualified certificate after choosing a slot, or signing fails, click **Sign with another certificate** and choose the other slot.

Besides the qualified certificate, the Slovak ID card also holds a second one that is not used for qualified signing. Autogram does not offer it by default. If you turn on **Show EP certificate of the ID card** in [Settings](settings.md#other), the ID card appears in the list twice. For ordinary signing, choose **qualified**. The second certificate is not qualified, so signing with it also needs **Allow signing with non-qualified certificates**.

![Slovak ID card with a qualified and a non-qualified certificate](/assets/images/screenshots/en/token-picker-eid.png)

### Cannot see your card? {#cannot-see-your-card}

If Autogram finds no card, it shows **No card found**. Check that:

- the card is inserted in the reader,
- the reader is connected to the computer,
- the software for the card is installed, for example the eID client for the Slovak ID card.

Then click **Search for cards again**. If **The card reader is not responding** appears, disconnect the reader from the computer, connect it again and search for cards again. If that does not help, restart the computer.

Which software your card needs is described in [Cards and certificates](cards.md).

## Keystore password {#keystore-password}

With some cards, Autogram asks **What is the keystore password?** after you choose the card. It is the card's code that unlocks the certificates on the card. Some cards have one, some do not.

![What is the keystore password?](/assets/images/screenshots/en/card-code.png)

- If your card has such a code, enter it and click **Continue**. You received it from the card's issuer together with the other codes.
- If your card has no such code, leave the field empty and click **Continue**.

For the Slovak ID card, Autogram asks for the BOK instead, see [Slovak ID card](#slovak-id-card).

## Choosing the certificate {#choosing-the-certificate}

Autogram shows the certificates on the chosen card. Choose the one you want to sign with and click **Sign**.

It offers only certificates meant for signing. Other certificates on the card, for example one for encryption, are not in the list.

![Choosing a certificate](/assets/images/screenshots/en/certificate-picker.png)

While Autogram checks the certificates, the **Sign** button is inactive and reads **Checking certificate validity…**.

![Checking the certificates](/assets/images/screenshots/en/certificate-picker-checking.png)

Autogram checks:

- **whether the certificate was revoked**, for example after the card was lost. It asks the certification authority that issued the certificate, so it needs an internet connection.
- **whether the certificate is qualified** according to the trusted lists of the countries turned on in [Settings](settings.md#signature-validation). Only a qualified certificate makes a qualified electronic signature.

The check usually takes a fraction of a second. Shortly after Autogram starts, it also waits until the trusted lists are loaded, and the button then reads **Loading trusted lists…**. A valid qualified certificate shows nothing. Otherwise the certificate has a label. If Autogram finds out several things about a certificate, the label shows the most important one.

![Certificates with labels after the check](/assets/images/screenshots/en/certificate-picker-checks.png)

| Label | What it means | Can you sign with it? |
| --- | --- | --- |
| **Revoked certificate** | The certification authority revoked the certificate. A signature made with it is not valid. | Only if **Allow signing with expired and revoked certificates** is turned on in [Settings](settings.md#security) |
| **Non-qualified certificate** | The certificate is not qualified according to the trusted lists. | Only if **Allow signing with non-qualified certificates** is turned on in [Settings](settings.md#security) |
| **Validity could not be verified** | Autogram could not find out whether the certificate was revoked. For example, there is no internet connection. | Yes |
| **Qualification could not be verified** | Autogram could not find out whether the certificate is qualified. For example, the trusted list of the country that issued the certificate could not be downloaded, or the country is not added in [Settings](settings.md#signature-validation). | Yes |
| **Expired certificate** | The certificate has expired. Such certificates are shown only if **Allow signing with expired and revoked certificates** is turned on in Settings. | Yes |

If a certificate could not be verified, Autogram shows a warning below the list. You can still sign with it, for example when you are offline at the moment. It is not certain, though, that the signature will be valid.

![Certificates that could not be verified](/assets/images/screenshots/en/certificate-picker-offline.png)

If the certificate was issued by a certification authority from a country that is not added in [Settings](settings.md#signature-validation), Autogram cannot verify whether it is qualified and says so below the certificates. Click the button in the warning, for example **Add Germany**: Autogram adds the country in the settings and checks the certificates again. You can also sign without it.

![Warning that Autogram is not set up to check certificates from a country, with a button that adds it](/assets/images/screenshots/en/certificate-picker-country-off.png)

If none of the certificates is qualified, Autogram shows a hint below them with an **Open settings** link. You can allow signing with non-qualified certificates under [Security](settings.md#security). When you close the settings, the certificate selection appears again.

![Hint when none of the certificates is qualified](/assets/images/screenshots/en/certificate-picker-hint.png)

## Signing PIN {#signing-pin}

Finally, you enter the signing PIN in Autogram's window. Some cards call it QPIN.

![Entering the signature PIN](/assets/images/screenshots/en/pin-dialog.png)

With most cards, codes and PINs are digits only. If you type another character, such as a letter, Autogram leaves it out of the field and tells you.

![Warning that the signing PIN can only include digits](/assets/images/screenshots/en/pin-dialog-digits.png)

::: callout warning "Mind the number of attempts"
A card locks after several wrong PINs. If you are not sure about your PIN, rather cancel signing.
:::

## Slovak ID card {#slovak-id-card}

With the Slovak ID card, you enter two codes, both in Autogram's window.

When Autogram connects to the card, it asks for the BOK (security personal code).

![What is the BOK of your ID card?](/assets/images/screenshots/en/eid-bok-dialog.png)

When signing, it asks for the signing PIN. When signing [several documents at once](batch.md), you enter it only once for all documents.

![What is the signing PIN of your ID card?](/assets/images/screenshots/en/eid-pin-dialog.png)

The BOK and the signing PIN both have 6 digits. If you enter a shorter or longer code, Autogram tells you and doesn't send it to the card, so it doesn't count as a wrong attempt.

![Warning that the BOK must be 6 digits](/assets/images/screenshots/en/eid-bok-dialog-length.png)

## Further signatures {#further-signatures}

Autogram remembers the chosen certificate. You sign further documents with the **Sign as …** button that shows your name, without choosing the card or the certificate again.

After 5 minutes of inactivity the connection to the card is closed and you enter the PIN again for the next signature. You can change this time in [Settings](settings.md#signing).

To sign with another certificate or card, click **Sign with another certificate**.
