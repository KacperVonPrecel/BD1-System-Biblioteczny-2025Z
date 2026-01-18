# Dokumentacja

## Temat projektu

Zrobiliśmy bazę danych dla biblioteki, skupiając się na trzymaniu informacji o książkach i ich wypożyczeniach. W bazie nie trzymamy żadnych informacji o pracownikach, którzy zarządzają biblioteka (np. informacji kto dodał daną książkę, autora itp. do bazy danych), czy informacji który pracownik wypożyczył książkę.

Aplikacja komunikująca się z bazą danych jest napisana w javie, za pomocą spring boota, i do wyświetlania jest zastosowany thymeleaf.

Program działa na standardowym porcie spring boota, czyli 8080. Aby zobaczyć działanie programu po uruchomieniu aplikacji przez gradle należy wpisać w przeglądarkę:

```
http://localhost:8080
```

Uruchomienie aplikacji:

```
./gradlew bootRun
```

## Diagram ER
![library_system_erd.png](library_system_erd.png)

## Model relacyjny
![library_system_relational.png](library_system_relational.png)

## Skrypt do założenia schematu bazy danych

Skrypt został wygenerowany na podstawie diagramów przez program SQLDevelopr i jest dostępny [tutaj](/database/library_system.ddl).

## Skrypt do załadowania danych

Skrypt powstał przez wygenerowanie przykładowych danych w plikach `.csv` przy użyciu Python i biblioteki Faker. Pliki `.csv` zostały następnie przerobione przez SQLDeveloper do skryptów SQL i mieszczą się [tutaj](/database/data_insert_scripts).

## Skrypty testujące bazę danych

Testy zostały zrealizowane w postaci pakietów testujących. Wewnątrz znajdują się procedury przygotowujące testowe dane oraz funkcję sprawdzające poprawność wszelakich funkcji, procedur i wyzwalaczy.

W skryptach testujących znajdują się następujące testy:

| Test | Opis                                                                                                                                                                                        |
| --- |---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| test_no_available_copies | Test do [borrow_book](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy niedozwolone jest wypożyczenie już wypożyczonej ksiązki.                                                               |
| test_underage_restricted | Test do [borrow_book](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy niedozwolone jest wypożyczenie książki z ograniczeniem wiekowym przez osobę niepełnoletnią.                            |
| test_reader_with_penalty | Test do [borrow_book](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy niemożliwe jest wypożyczenie książki przez użytkownika z naliczoną karą.                                               |
| test_positive_unrestricted | Test do [borrow_book](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy wypożyczenie książki nieograniczonej wiekowo przez dorosłego jest poprawnie wykonane.                                  |
| test_positive_restricted_adult | Test do [borrow_book](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy wypożyczenie książki ograniczonej wiekowo przez dorosłego jest poprawnie wykonane.                                     |
| test_return_moves_row_to_history | Test do [return_book](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy po zwróceniu książki poprawnie usuwa się rekord z borrowed_books i zostaje wstawiony rekord do borrowed_books_history. |
| test_penalty_added_on_late_return | Test do [return_book](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy po zwróceniu książki po terminie naliczana jest opłata.                                                                |
| test_extend_positive | Test do [extend_borrowed_book](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy po przedłużeniu wypożyczenia książki zwiększa się termin jej oddania.                                         |
| test_extend_already_extended | Test do [extend_borrowed_book](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy niemośliwe jest przedłużenie wypożyczenia kiedy użytkownik już raz przedłużył wypożyczenie.                   |
| test_extend_after_due_date | Test do [extend_borrowed_book](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy niemożliwe jest przedłużenie wypożyczenia jeśli minął już termin zwrotu.                                      |
| test_quality_control_output | Test do [books_quality_control](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy podczas wykonywania nie zachodzą żadne błędy.                                                                |
| test_quality_control_total_one_old | Test do [books_quality_control_total](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy po dodaniu jednej nowej książki starszej niż 5 lat wynik odpowiednio się zmienia.                      |
| test_quality_control_total_one_new | Test do [books_quality_control_total](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy po dodaniu jednej nowej książki wynik pozostaje taki sam.                                              |
| test_quality_control_total_two_old_one_new | Test do [books_quality_control_total](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy po dodaniu 2 nowych książek starszych niż 5 lat i 1 nowszej wynik odpowiednio się zmienia.             |
| test_isbn_prefix_total_none | Test do [books_isbn_prefix_total](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy po dodaniu książek z tym innym prefiksem niż poszukiwany wartość funkcji pozostaje taka sama.              |
| test_isbn_prefix_total | Test do [books_isbn_prefix_total](#opis-procedurfunkcjiwyzwalaczy). Sprawdza czy po dodaniu książek z tym samym prefiksem wartość funkcji odpowiednio się zwiększa.                         |

W plikach z testami istnieje możliwość puszczenia wszystkich testów z danego pliku. Aby przechodził pierwszy test z pliku test_books trzeba zwiększyć rzomiar bufora dbms output. Można to zrobić używając takiej procedury:

BEGIN
DBMS_OUTPUT.ENABLE(1000000);
END;
/

## Opis tabel

- Jeżeli nie jest napisane inaczej w opisie danego pola, to dane pole jest obowiazkowe.

### Addresses

Tabela z danymi o adresach, dla [wydawców książki](#publishers)  i [filii biblioteki](#library_branches). 

| Nazwa pola  | Opis                       |
| :---------- | :------------------------- |
| address_id  | Identyfikator adresu       |
| street      | Nazwa ulicy danego adresu  |
| postal_code | Kod pocztowy danego adresu |
| city        | Miasto danego adresu       |

### Library_branches

Tabela z filiami biblioteki

| Nazwa pola            | Opis                             |
| :-------------------- | :------------------------------- |
| branch_id             | Identyfikator filii              |
| name                  | Nazwa filii                      |
| addressess_address_id | Klucz obcy do adresu danej filii |

### Publishers

Tabela z wydawcami książek

| Nazwa pola            | Opis                                 |
| :-------------------- | :----------------------------------- |
| publisher_id          | Identyfikator wydawcy                |
| name                  | Nazwa wydawcy                        |
| telephone             | Opcjonalny numer telefonu do wydawcy |
| email                 | Adres email do wydawcy               |
| addressess_address_id | Adres danego wydawcy                 |

### Books_info

Tabela z informacjami o książce

| Nazwa pola              | Opis                                                              |
| :---------------------- | :---------------------------------------------------------------- |
| isbn                    | Identyfikator informacji o książce                                |
| title                   | Tytuł książki                                                     |
| publish_date            | Opcjonalna data wydania książki                                   |
| is_age_restricted       | Informacja czy dana książka jest jedynie dla dorosłego czytelnika |
| publishers_publisher_id | Identyfikator wydawcy ksiązki                                     |
| languages_language_id   | Identyfikator języka w jakim języku dana książka została wydana   |

### Languages 

Tabela z językami w których książki mogą zostać napisane

| Nazwa pola  | Opis                 |
| :---------- | :------------------- |
| language_id | Identyfikator języku |
| name        | Nazwa języku         |

### Book_categories

Tabela z kategoriami książki

| Nazwa pola  | Opis                                |
| :---------- | :---------------------------------- |
| category_id | Identyfikator kategorii dla książek |
| name        | Nazwa kategorii                     |

### Fk_books_bookcategories

Tabela asocjacyjna służąca do przypisania kategorii do książek.

| Nazwa pola                  | Opis                                |
| :-------------------------- | :---------------------------------- |
| book_categories_category_id | Identyfikator kategorii dla książek |
| books_info_isbn             | Identyfikator informacji o książce  |

### Authors

Tabela z autorami książek.

| Nazwa pola | Opis                 |
| :--------- | :------------------- |
| author_id  | Identyfikator autora |
| first_name | Imię autora          |
| last_name  | Nazwisko autor       |

### Fk_books_authors

Tabela asocjacyjna służąca do przypisania autorów do książek.

| Nazwa pola        | Opis                               |
| :---------------- | :--------------------------------- |
| authors_author_id | Identyfikator autora               |
| books_info_isbn   | Identyfikator informacji o książce |

### Books

Tabela z ksiązkami w bibliotece. Każdy rekord reprezentuje jedną fizyczną książke w bibliotece.

| Nazwa pola                 | Opis                                                         |
| :------------------------- | :----------------------------------------------------------- |
| book_id                    | Identyfikator książki                                        |
| acquisition_date           | Data zakupienia/otrzymania danej książki do biblioteki       |
| library_branches_branch_id | Identyfikator filii biblioteki w której znajduję się książka |
| books_info_isbn            | Identyfikator informacji o książce                           |

### Readers

Tabela z czytelnikami biblioteki .

| Nazwa pola | Opis                                                                                            |
| :--------- | :---------------------------------------------------------------------------------------------- |
| reader_id  | Identyfikator czytelnika                                                                        |
| first_name | Imię czytelnika                                                                                 |
| last_name  | Nazwisko czytelnika                                                                             |
| birth_date | Data urodzenia czytelnika                                                                       |
| penalty    | Kwota w groszach do zapłacenia przez czytelnika, za przetrzymanie za długo wypożyczonej książki |

### Borrowed_books 

Tabela z informacjami o aktualnie wypożyczonych książkach (czyli wypożyczone, które nie zostały oddane). Po oddaniu dany rekord jest kasowany i tworzony w [borrowed_books_history](#borrowed_books_history)

| Nazwa pola           | Opis                                                                                                                          |
| :------------------- | :---------------------------------------------------------------------------------------------------------------------------- |
| borrowed_id          | Identyfikator wypożyczenia                                                                                                    |
| date_borrowed        | Data wypożyczenia książki                                                                                                     |
| due_date             | Data do kiedy dana książka powinna zostać oddana                                                                              |
| is_due_date_extended | Informacja czy data oddania została przedłużona. Można tylko jeden raz przedłuż datę oddania, dla danego wypożeczenia książki |
| books_book_id,       | Identyfikator wypożyczonej ksiązki                                                                                            |
| readers_reader_id    | Identyfikator czytelnika który wypożyczył książke                                                                             |

### Borrowed_books_history 

Tabela z historią wypożyczeń książek

| Nazwa pola          | Opis                                              |
| :------------------ | :------------------------------------------------ |
| borrowed_history_id | Identyfikator danych z historii wypożyczenia      |
| date_borrowed       | Data wypożyczenia książki                         |
| date_returned       | Data zwrócenia ksiązki                            |
| books_book_id,      | Identyfikator wypożyczonej ksiązki                |
| readers_reader_id   | Identyfikator czytelnika który wypożyczył książke |

## Opis procedur/funkcji/wyzwalaczy

### Procedury

| Procedura | Opis |
| --------- | ---- |
| borrow_book(bookId, readerId) | Przyjmuje id książki, którą wypożyczył użytkownik o id `readerId`. Sprawdza czy są jeszcze książki do wypożyczenia oraz czy czytelnik spełnia wymagania wiekowe, a następnie dodaje książkę o danym id do tabeli `borrowed_books` |
| return_book(borrowedId) | Przyjmuje id wskazujące na wypożyczoną książkę. Dodaje ją do `borrowed_books_history` oraz usuwa z `borrowed_books`. |
| extend_borrowed_book(borrowedId) | Przyjmuje id wskazujące na wypożyczoną książkę. Jeśli nie była wcześniej przedłużana oraz jest przed datą oddania, oznacza ją jako przedłużoną (aby czytelnik nie mógł tego robić wielokrotnie) oraz dodaje do `due_date` 30 dni. |
| books_quality_control | Wykorzystując jawny kursor wypisuje wszystkie id, ISBN oraz datę pozyskania książek starszych niż 5 lat. |

### Funkcje
| Funkcja | Opis |
| ------- | ---- |
| books_quality_control_total | Wykorzystując jawny kursor zlicza liczbę książek pozyskanych wcześniej niż 5 lat temu. |
| books_isbn_prefix_total(prefix) | Wykorzystując kursor niejawny zlicza liczbę książek, których ISBN zaczyna się od podanego prefiksu. |

### Wyzwalacze

| Wyzwalacz | Opis |
| --------- | ---- |
| penalty_check | Przed dodaniem nowej książki do `borrowed_books` sprawdza czy użytkownik nie posiada kar. Jeżeli je posiada anuluje operacje. |
| penalty_add | Przed dodaniem ksiązki do `borrowed_books_history` (czyli przy oddawaniu książki) przelicza ile kary powinien dostać czytelnik. Jeżeli oddał przed czasem jest to 0, a w przeciwnym wypadku jest to przelicznik 1 za każdy dzień po terminie. |

## Analiza rozwiązania

- Zamiast numeru ISBN do identyfikacji książki w bazie danych, mógłby być identyfikator generowany przez bazę danych, ponieważ numer ISBN może nie istnieć dla niektórych książek
- Podział na dwie tabela Borrowed_books i Borrowed_books_history przyspiesza wyszukiwanie informacji o obecnym wypożyczeniu książki i w ogóle informacji, czy jest ona wypożyczona, ale wymusza branie informacji z dwóch tabel w celu wyświetlenia informacji historii i aktualnych wypożyczeń użytkownika. Taki podział utrudnia również utrzymanie spójności danych w bazie danych. Trzeba pamiętać o zapisaniu rekordu Borrowed_books_history w tej samej transakcji co skasowanie rekordu z Borrowed_books.
- Między informacjami o książkach nie ma żadnego powiązania, więc nie można trzymać żadnej informacji o serii książek itp. informacji.
- Zakładamy, że dana książka może mieć więcej niż jednego autora oraz może przynależeć do paru kategorii naraz.
- Przy kluczach obcych nie ma zrobionych indeksów, aby poprawić wydajność wczytywania danych, przy wczytywaniu danych (w szczególności, gdyby przybyła liczba rekordów była zdecydowanie większa) należałoby dodać w większości kluczy obcych indeksy.
- W tabeli borrowed_books_history można by było dodać indeks na id książki, jeżeli by była potrzeba częstego wyświetlania historii wypożyczeń danej książki. Takiej potrzeby aktualnie nie zauważyliśmy, więc tego indeksu założonego nie ma. 