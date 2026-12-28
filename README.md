# NFCVault

A slick, monochrome **NFC card manager** for Android. Read, store, clone-to-blank-tag, and
emulate the 13.56 MHz cards your phone can actually handle — with every card honestly
labelled by what's possible. On-device, encrypted, no cloud.

---

## ⚠️ What a phone can and can't do (please read)

| Capability | Status | Why |
|---|---|---|
| Read 13.56 MHz (MIFARE, NTAG, DESFire UID/NDEF) | ✅ | Standard Android NFC |
| Read MIFARE Classic sectors | ⚠️ with known/default keys | Unknown custom keys need a Proxmark3 |
| Clone to a blank/magic 13.56 MHz tag | ✅ | Writes data blocks / NDEF, **verified after write** |
| Clone a MIFARE **UID** (block 0) | ✅ on magic tags | Gen1a backdoor or Gen2/CUID direct write; normal tags' UID is locked |
| Emulate an **NDEF Type-4** card (HCE) | ⚠️ Type-4 only | `HceService` answers Type-4 NDEF readers; **can't** present as a Type-2 NTAG or set the UID |
| Emulate a card's **UID** | ❌ | Android HCE can't set the UID → most door systems won't open (clone to a magic tag instead) |
| Read **125 kHz** fobs (HID Prox, EM4100) | ❌ | Phones have no LF radio |
| Add to Google/Samsung Wallet | ❌ | Closed secure element |

This app is for reading/cloning **cards you own**, for your own home and devices.

---

## Build

Requires **Android Studio** (Koala / Ladybug or newer), JDK 17, an **NFC-capable
device** (the emulator has no NFC).

```bash
# From Android Studio: Open this folder, let it sync, Run on a physical device.
# Or regenerate the Gradle wrapper first if ./gradlew is missing:
gradle wrapper --gradle-version 8.9
./gradlew assembleDebug
```

- `minSdk 26`, `targetSdk 34`, Kotlin 1.9.24, Compose BOM 2024.09, AGP 8.5.2.
- **SQLCipher** (`net.zetetic:sqlcipher-android:4.6.1`) encrypts the vault. If dependency
  resolution fails, swap to `net.zetetic:android-database-sqlcipher:4.5.4` and update the
  import in `VaultDatabase.kt` to `net.sqlcipher.database.SupportFactory`.

---

## Architecture

```
app/src/main/java/com/tapvault/
├── MainActivity.kt           # NFC reader-mode lifecycle, edge-to-edge host
├── TapVaultApp.kt            # Application
├── nfc/
│   ├── NfcReader.kt          # Tag → Card draft (type/UID/dump/capability)
│   ├── MifareClassicHelper.kt# sector dump via key dictionary
│   ├── KeyDictionary.kt      # well-known MIFARE keys
│   ├── TagWriter.kt          # write NDEF + MIFARE data blocks to blank tags
│   ├── HceService.kt         # NDEF Type-4 tag emulation (real APDU state machine)
│   ├── EmulationState.kt     # NDEF bytes the HCE service serves
│   ├── ReaderModeController.kt # reader-mode ↔ HCE mutual exclusion
│   ├── TagEvents.kt          # tag event bus
│   └── HexUtils.kt
├── data/
│   ├── model/                # Card, CardCapability, CardColor, CardDump
│   ├── local/                # Room entity/dao + SQLCipher DB + key manager
│   └── repo/CardRepository.kt
└── ui/
    ├── theme/                # Tv palette, Material3 theme
    ├── components/           # AppBackground, surface kit, NfcCardFace
    ├── vm/                   # Vault / Scan / Clone view models
    ├── screens/              # Vault, Scan, Detail, Clone, Emulate, Tools, Settings
    └── TapVaultRoot.kt       # nav + floating bottom bar
```

---

## Feature checklist

**Phase 0 — Foundation**
- [x] Gradle/Compose/KSP scaffold, monochrome theme, static backdrop
- [x] Bottom-nav shell + scan FAB

**Phase 1 — Read**
- [x] Reader-mode foreground dispatch
- [x] Detect tag type, read UID / ATQA / SAK
- [x] Read NDEF message
- [x] Read MIFARE Classic sectors via key dictionary
- [x] Capability auto-tagging (Phone Emulate / Clone to Tag / Read Only)

**Phase 2 — Vault**
- [x] Room + SQLCipher encrypted store
- [x] Card list, detail, favorite, delete
- [x] Rename + color on save

**Phase 3 — Write / Clone**
- [x] Write NDEF to NTAG/formatable tags
- [x] Write MIFARE data blocks to blank/magic tags (trailers/block 0 skipped)
- [x] Guided progress + success/error states

**Phase 4 — Emulate (HCE)**
- [x] NDEF Type-4 `HostApduService`
- [x] Emulate screen, reader-mode handoff
- [x] UID-limit messaging

**Phase 6 — Security & polish**
- [x] AES-256 at rest (SQLCipher) + hardware-backed key
- [x] Empty / NFC-off / error states
- [x] Biometric lock (BiometricPrompt gate, re-locks on background)
- [x] Encrypted `.vault` export / import (password-based AES-256-GCM, PBKDF2)
- [x] Verify-after-write read-back diff (re-reads blocks / NDEF, reports `verified X/Y`)
- [x] UID / block-0 cloning for magic MIFARE tags (Gen1a + Gen2/CUID)

---

## License / use

For personal use with cards you own. Respect local laws on access credentials.
