CREATE OR REPLACE PROCEDURE borrow_book (
    bookId   NUMBER,
    readerId NUMBER
) AS
    v_total_books       NUMBER;
    v_borrowed_books    NUMBER;
    v_reader_age        NUMBER;
    v_is_restricted     CHAR(1);
BEGIN
    SELECT COUNT(*)
    INTO v_total_books
    FROM books
    WHERE book_id = bookId;

    SELECT COUNT(*)
    INTO v_borrowed_books
    FROM borrowed_books
    WHERE books_book_id = bookId;

    IF v_borrowed_books >= v_total_books THEN
        RAISE_APPLICATION_ERROR(-20001, 'All books already borrowed');
    END IF;

    SELECT EXTRACT(YEAR FROM SYSDATE) - EXTRACT(YEAR FROM birth_date)
    INTO v_reader_age
    FROM readers
    WHERE reader_id = readerId;

    SELECT bi.is_age_restricted
    INTO v_is_restricted
    FROM books_info bi JOIN books b ON (bi.isbn = b.books_info_isbn)
    WHERE b.book_id = bookId;

    IF v_reader_age < 18 AND v_is_restricted = 'Y' THEN
        RAISE_APPLICATION_ERROR(-20002, 'Book is not allowed for underaged');
    END IF;

    INSERT INTO borrowed_books (
        borrowed_id,
        date_borrowed,
        due_date,
        is_due_date_extended,
        books_book_id,
        readers_reader_id
    ) VALUES (
        borrowed_books_seq.NEXTVAL,
        SYSDATE,
        SYSDATE + 30,
        'N',
        bookId,
        readerId
    );

    COMMIT;
END;
/

CREATE OR REPLACE PROCEDURE return_book (
    borrowedId  NUMBER
) AS
    v_reader_id     NUMBER;
    v_book_id       NUMBER;
    v_date_borrowed DATE;
BEGIN
    SELECT readers_reader_id, books_book_id, date_borrowed
    INTO v_reader_id, v_book_id, v_date_borrowed
    FROM borrowed_books
    WHERE borrowed_id = borrowedId;

    INSERT INTO borrowed_books_history (
        borrowed_history_id,
        date_borrowed,
        date_returned,
        readers_reader_id,
        books_book_id
    ) VALUES (
        borrowed_books_history_seq.NEXTVAL,
        v_date_borrowed,
        SYSDATE,
        v_reader_id,
        v_book_id
    );

    DELETE FROM borrowed_books
    WHERE borrowed_id = borrowedId;

    COMMIT;
END;
/

CREATE OR REPLACE PROCEDURE extend_borrowed_book (
    borrowedId  NUMBER
) AS
    v_was_extended  CHAR(1);
    v_due_date      DATE;
    v_new_date      DATE;
BEGIN
    SELECT is_due_date_extended, due_date
    INTO v_was_extended, v_due_date
    FROM borrowed_books
    WHERE borrowed_id = borrowedId;

    IF v_was_extended = 'Y' THEN
        RAISE_APPLICATION_ERROR(-20003, 'Due date was already extended once');
    END IF;

    IF SYSDATE > v_due_date THEN
        RAISE_APPLICATION_ERROR(-20005, 'Cannot extend due date after it has passed');
    END IF;

    SELECT due_date + 30
    INTO v_new_date
    FROM borrowed_books
    WHERE borrowed_id = borrowedId;

    UPDATE borrowed_books
    SET is_due_date_extended = 'Y'
    WHERE borrowed_id = borrowedId;

    UPDATE borrowed_books
    SET due_date = v_new_date
    WHERE borrowed_id = borrowedId;

    COMMIT;
END extend_borrowed_book;
/

CREATE OR REPLACE TRIGGER penalty_check
BEFORE INSERT ON borrowed_books
FOR EACH ROW
DECLARE
    v_reader_penalty    NUMBER;
BEGIN
    SELECT penalty
    INTO v_reader_penalty
    FROM readers
    WHERE reader_id = :new.readers_reader_id;

    IF v_reader_penalty > 0 THEN
        RAISE_APPLICATION_ERROR(-20004, 'Reader has penalties and cannot borrow a book');
    END IF;
END penalty_check;
/

CREATE OR REPLACE TRIGGER penalty_add
BEFORE INSERT ON borrowed_books_history
FOR EACH ROW
DECLARE
    v_due_date      DATE;
    v_prev_penalty  NUMBER;
BEGIN
    SELECT due_date
    INTO v_due_date
    FROM borrowed_books
    WHERE books_book_id = :new.books_book_id;

    SELECT penalty
    INTO v_prev_penalty
    FROM readers
    WHERE reader_id = :new.readers_reader_id;

    UPDATE readers
    SET penalty = v_prev_penalty + (SYSDATE - v_due_date)
    WHERE reader_id = :new.readers_reader_id;
END penalty_add;
/