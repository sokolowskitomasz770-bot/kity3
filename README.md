# Kity – plugin z GUI (Paper/Spigot 1.21.x, Java 21)

## Budowanie
**Opcja 1 (bez instalowania czegokolwiek):** wrzuć ten folder na GitHub (nowe repozytorium),
wejdź w zakładkę *Actions* → *Build* → pobierz artefakt `Kity` (plik `Kity.jar`).

**Opcja 2:** `mvn package` (JDK 21 + Maven) → `target/Kity.jar`.

Plik `Kity.jar` wrzuć do `plugins/` i zrestartuj serwer.

## Komendy
- `/kit` – menu kitów, `/kit <nazwa>` – odbiór kitu
- `/akity` – menu admina, `/akity nowy|usun|edytuj <nazwa>`, `/akity lista`, `/akity reload`

## Uprawnienia (LuckPerms)
- `kit.<nazwa>` – dostęp do kitu (np. `kit.vip`), `kit.*` – wszystkie kity
- `kit.admin` – `/akity`
- `kit.bypass` – brak cooldownu

Przykład: `/lp group vip permission set kit.vip true`

Dane: `plugins/Kity/kits.yml` i `cooldowns.yml`.
