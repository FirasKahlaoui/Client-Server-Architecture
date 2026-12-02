# TP4 CORBA — What we did and how

This document explains, step by step, what was built for TP4 (distributed objects with CORBA), how it was built, how it was checked, and what is still on you to do.

## 1. What the assignment asked for

The lab takes the library "consultation service" from the earlier labs (list the catalogue, search by theme) and publishes it as a **CORBA object** instead of a Java RMI one. Three exercises:

1. Describe the service in **IDL** and compile it with `idlj`.
2. Write the **servant** and the **server** (ORB + POA + naming service).
3. Write the **client**, find the object two ways (naming service / IOR), and observe the three error families.

Then: a deployment on separate machines, a comparison table RMI vs CORBA, and three synthesis questions.

## 2. What we built

| Piece | File | What it does |
|---|---|---|
| Contract | `idl/Bibliotheque.idl` | Module `BibliothequeApp` with struct `LivreInfo`, `sequence<LivreInfo>` (`ListeLivres`), exception `ThemeInvalide { string raison; }`, interface `ServiceBibliotheque` (2 operations, one `raises ThemeInvalide`). |
| Generated code | `gen/BibliothequeApp/*` (14 files) | Produced by `idlj -fall`. Stub (client), POA skeleton (server), Helpers, Holders, `LivreInfo`, `ThemeInvalide`... never edited by hand. |
| Servant | `ServiceBibliothequeServant.java` | Extends `ServiceBibliothequePOA`; delegates to `GestionBibliotheque`; converts `List<Livre>` → `LivreInfo[]`; converts `IllegalArgumentException` → `ThemeInvalide`; prints operation, theme and thread name. |
| Server | `ServeurBibliothequeCORBA.java` | `ORB.init` → RootPOA + activate → one `GestionBibliotheque` + servant → `servant_to_reference` + `narrow` → IOR written to `service.ior` → `rebind("ServiceBibliotheque")` in the naming service → `orb.run()`. |
| Client | `ClientBibliothequeCORBA.java` | Locates the object via naming (`resolve_str`) or via the IOR file (`string_to_object`); commands `LISTE`, `RECHERCHE <theme>`, `RECHERCHE_NULL`; catches `ThemeInvalide`, `NotFound` and `SystemException` separately. Output format `OK;n;id:titre;...`. |
| Business classes | `Livre`, `Bibliotheque`, `CatalogueInitial`, `GestionBibliotheque` | Java 8-compatible (no `List.of`, no `isBlank`). **See section 5: these are stand-ins.** |
| Test automation | `run_tests.sh`, `run_reseau_test.sh` | Reproduce every test below in one command. |
| Report | `Compte_rendu_TP4_CORBA.docx` | The French *compte rendu*: IDL, generated-files table, answers to all questions, test results, comparison table, Q1–Q3. |

## 3. How we did it (in order)

1. **Read the handout** and extracted the required deliverables: IDL, table of generated files, servant, server, client, 7 guided tests, deployment checks, comparison table, Q1–Q3.
2. **Got the right JDK.** `idlj`, `orbd` and `org.omg.*` were removed from the JDK in Java 11 (JEP 320). The sandbox had Java 21, so we installed OpenJDK 8 and used it for everything (`javac -source 8 -target 8`). One snag: a preset `JAVA_TOOL_OPTIONS` was rejected by JDK 8, so scripts `unset` it.
3. **Wrote the IDL** exactly as the handout's skeleton prescribes, completing `ThemeInvalide` and the interface.
4. **Compiled it:** `idlj -fall -td gen idl/Bibliotheque.idl` → 14 files. The table of generated files in the report is based on reading these files.
5. **Wrote servant, server, client** following the step lists in the handout, then compiled all with `javac` 8.
6. **Ran everything for real** with `orbd` on port 1050, the server, and the client in both locating modes. `run_tests.sh` does this in one go and stores the output in `logs/`.
7. **Checked the networking claim** from the handout by decoding `service.ior` (`run_reseau_test.sh`).
8. **Wrote the report** from the real observations, not from the expected values in the handout.

## 4. What we observed (all 12 tests passed as the handout predicts)

| Test | Observed |
|---|---|
| LIST via naming and via IOR | 5 books, identical |
| SEARCH `JAVA` and `" java "` | `OK;2;L1:...;L3:...` |
| SEARCH `HISTOIRE` | `OK;0` |
| SEARCH `""` | `ThemeInvalide` received; next valid request works |
| SEARCH `null` | `BAD_PARAM` at the client (COMPLETED_MAYBE); server log shows **0** calls with null |
| Server stopped, `orbd` up | Name still resolves; call fails with `COMM_FAILURE` (COMPLETED_NO); same via IOR |
| Unknown name | `NotFound` (not a communication error) |
| Two successive clients | Both served without restart |
| IOR without `ORBServerHost` | Host `127.0.0.1`, random object port (e.g. 46575) — would break a remote client |
| IOR with `-Dcom.sun.CORBA.ORBServerHost=<ip>` | Host is the real address (port e.g. 33207); client by IOR works |

Key lessons: port 1050 belongs to `orbd`, not to the object; `orbd` keeps the stale binding after the server stops, so getting a reference proves nothing about reachability; `null` fails in the client's stub because CDR strings have no null value.

## 5. Honest limits — please read

- **Business classes are stand-ins.** The handout says `Livre`, `Bibliotheque`, `CatalogueInitial`, `GestionBibliotheque` come from your earlier labs, but they were not provided. I wrote Java 8 versions that follow the stated search rules. **The five titles and themes are invented** (L1 and L3 = Java, so that `JAVA` returns L1 and L3 as the handout requires). Copy your own TP3 classes into `src/` (keeping `GestionBibliotheque` constructor and method names: `listerLivres()` returning `List<Livre>`, `rechercherParTheme(String)` throwing `IllegalArgumentException`; `Livre` getters `getIdentifiant()/getTitre()/getTheme()`), adjust the servant's getters if yours differ, recompile and re-run `./run_tests.sh` so the report's outputs match your data.
- **Not tested on two physical machines.** Everything ran on one host. The IOR/host behaviour was verified, but the cross-machine run and firewall checks must be done in the lab and validated by the teacher, as the handout demands.
- **Report assumptions.** The RMI column of the comparison table and the "Q3" wording about earlier labs rely on what the handout says about TP1–TP3, not on your actual code; adjust them to what you really wrote. Fill in your name/group on the report's first page.
- Cross-language interoperability is a property of the CORBA standard; only Java ↔ Java was verified (the handout asks to state this).

## 6. Re-running

    ./run_tests.sh              # full scenario, results in logs/essais.log
    ./run_reseau_test.sh        # IOR host/port demo
See `README.md` for manual commands.
