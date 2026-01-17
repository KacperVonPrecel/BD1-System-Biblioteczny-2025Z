CREATE OR REPLACE PROCEDURE books_quality_control
AS
    CURSOR cr IS
        SELECT * FROM books WHERE EXTRACT(YEAR FROM SYSDATE) - EXTRACT(YEAR FROM acquisition_date) > 5;
    v_rec_books books%ROWTYPE;
BEGIN
    OPEN cr;
    LOOP
        EXIT WHEN cr%NOTFOUND;
        FETCH cr INTO v_rec_books;
        dbms_output.put_line('Book older than 5 years, perform quality control: [' || v_rec_books.book_id || ', ' || v_rec_books.books_info_isbn || '], ' || v_rec_books.acquisition_date);
    END LOOP;
    CLOSE cr;
END;
/

CREATE OR REPLACE FUNCTION books_quality_control_total
RETURN NUMBER
AS
    CURSOR cr IS
        SELECT * FROM books WHERE EXTRACT(YEAR FROM SYSDATE) - EXTRACT(YEAR FROM acquisition_date) > 5;
    v_rec_books books%ROWTYPE;
    v_total     NUMBER := 0;
BEGIN
    OPEN cr;
    LOOP
        EXIT WHEN cr%NOTFOUND;
        FETCH cr INTO v_rec_books;
        v_total := v_total + 1;
    END LOOP;
    CLOSE cr;

    RETURN v_total;
END;
/

CREATE OR REPLACE FUNCTION books_isbn_prefix_total(prefix VARCHAR2) 
RETURN NUMBER 
AS
    v_total     NUMBER := 0;
BEGIN
    FOR r_books IN (SELECT * FROM books WHERE books_info_isbn LIKE prefix || '%')
    LOOP
        v_total := v_total + 1;
    END LOOP;

    RETURN v_total;
END;
/