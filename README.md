# Orarul lecțiilor — aplicație Android Java

Proiect individual, tema 15: evidența disciplinelor, profesorilor, sălilor, zilelor și orelor de studiu. Autor: Varzari Eugeniu.

## Deschidere și rulare (Windows)
1. Deschideți folderul proiectului în Android Studio.
2. Așteptați sincronizarea Gradle și instalarea Android SDK 36 dacă este solicitată.
3. Porniți un emulator sau conectați un dispozitiv Android cu USB debugging activat.
4. Rulați configurația `app`.

Proiectul include Gradle Wrapper 8.13 și Android Gradle Plugin 8.13.2. Codul folosește Java 11; pentru Gradle este necesar JDK 17 sau mai nou.

## Funcții
- Orar demonstrativ pe zile, grupat după zi și sortat după ora începerii.
- Căutare după disciplină, profesor sau sală.
- Filtrarea orarului după ziua săptămânii.
- Adăugarea, editarea și ștergerea lecțiilor; ștergerea se confirmă într-un dialog.
- Selectarea orei prin TimePicker și transmiterea ID-ului lecției prin Intent.
- Validarea câmpurilor obligatorii și stocarea persistentă în SQLite.

## Ecrane
`CatalogActivity`, `LessonDetailsActivity`, `LessonFormActivity`.

Baza locală `orar_lectii.db` conține tabela `lessons`.
