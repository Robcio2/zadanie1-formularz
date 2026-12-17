# Zadanie 1

Aplikacja na Androida w Kotlinie i Jetpack Compose. Formularz danych studenta (imię, nazwisko, liczba ocen) z walidacją w czasie rzeczywistym i drugi ekran do wpisania ocen z przedmiotów, który liczy średnią.

- błędy pod polem pokazują się dopiero po interakcji z polem
- po opuszczeniu pola z błędem pojawia się Toast
- przycisk jest aktywny tylko przy poprawnych danych
- stan formularza trzyma ViewModel (StateFlow), więc przeżywa obrót ekranu
- metody cyklu życia aktywności są logowane w Logcat (tag `Lifecycle`)
- lista przedmiotów (LazyColumn) ma tyle wierszy, ile podano ocen; nazwy są w `strings.xml`
- średnia wraca na formularz, a przycisk zmienia się zależnie od tego, czy wynosi co najmniej 3.0

Minimalna wersja Androida: 14 (API 34).
