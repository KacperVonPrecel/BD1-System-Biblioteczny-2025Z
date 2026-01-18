---borrow tests
CREATE OR REPLACE PACKAGE borrow_tests IS
    FUNCTION test_no_available_copies RETURN BOOLEAN;
    FUNCTION test_underage_restricted RETURN BOOLEAN;
    FUNCTION test_reader_with_penalty RETURN BOOLEAN;
    FUNCTION test_positive_unrestricted RETURN BOOLEAN;
    FUNCTION test_positive_restricted_adult RETURN BOOLEAN;
    FUNCTION test_return_moves_row_to_history RETURN BOOLEAN;
    FUNCTION test_penalty_added_on_late_return RETURN BOOLEAN;
    FUNCTION test_extend_positive RETURN BOOLEAN;
    FUNCTION test_extend_already_extended RETURN BOOLEAN;
    FUNCTION test_extend_after_due_date RETURN BOOLEAN;
    PROCEDURE run_all_tests;
END;
/

CREATE OR REPLACE PACKAGE BODY borrow_tests IS
    --constant ids of objects created for tests
    c_reader_adult        CONSTANT NUMBER := -1001;
    c_reader_underage     CONSTANT NUMBER := -1002;
    c_reader_penalty      CONSTANT NUMBER := -1003;

    c_book_unrestricted   CONSTANT NUMBER := -2001;
    c_book_restricted     CONSTANT NUMBER := -2002;
    c_book_unavailable    CONSTANT NUMBER := -2003;

    c_books_info_restricted_isbn   CONSTANT VARCHAR2(20) := '123';
    c_books_info_unrestricted_isbn CONSTANT VARCHAR2(20) := '321';
    
    c_publisher_test_id             CONSTANT NUMBER := -4001;
    c_address_publisher             CONSTANT NUMBER := -5002;
    c_address_branch                CONSTANT NUMBER := -5003;
    c_language_test_id              CONSTANT NUMBER := -6001;
    
    c_borrowed_book                 CONSTANT NUMBER := -7001;
    c_borrowed_book_not_overdue     CONSTANT NUMBER := -7002;
    c_borrowed_book_extended        CONSTANT NUMBER := -7003;
    
    c_branch_test_id                CONSTANT NUMBER := -8001;
    
    
    --helper procedures for inserting test data
    PROCEDURE setup_reader_adult IS
    BEGIN
        DELETE FROM borrowed_books WHERE readers_reader_id = c_reader_adult;
        DELETE FROM readers WHERE reader_id = c_reader_adult;
        INSERT INTO readers (reader_id, first_name, last_name, birth_date, penalty)
        VALUES (c_reader_adult, 'Marek', 'Duch', DATE '1990-01-01', 0);
    END;
    
    PROCEDURE setup_address_publisher_test IS
    BEGIN
        DELETE FROM addresses WHERE address_id = c_address_publisher;
        INSERT INTO addresses (address_id, street, postal_code, city)
        VALUES (c_address_publisher, 'Test Street', '00-001', 'Test City');
    END;
    PROCEDURE setup_address_branch_test IS
    BEGIN
        DELETE FROM addresses WHERE address_id = c_address_branch;
        INSERT INTO addresses (address_id, street, postal_code, city)
        VALUES (c_address_branch, 'Test Street', '00-001', 'Test City');
    END;
    PROCEDURE setup_library_branch_test IS
    BEGIN
            DELETE FROM library_branches WHERE branch_id = c_branch_test_id;
            setup_address_branch_test();
            INSERT INTO library_branches (branch_id, name, addresses_address_id)
            VALUES (c_branch_test_id, 'Test Branch', c_address_branch);
    END;
    PROCEDURE setup_publisher_test IS
    BEGIN
    DELETE FROM books
    WHERE books_info_isbn IN (
        SELECT isbn FROM books_info WHERE publishers_publisher_id = c_publisher_test_id
    );
    DELETE FROM books_info WHERE publishers_publisher_id = c_publisher_test_id;
        DELETE FROM publishers WHERE publisher_id = c_publisher_test_id;
        setup_address_publisher_test();
        INSERT INTO publishers (publisher_id, name, telephone, email, addresses_address_id)
        VALUES (c_publisher_test_id, 'Test Publisher', '123456789', 'test@example.com', c_address_publisher);
    END;
    PROCEDURE setup_language_test IS
    BEGIN
    DELETE FROM books
    WHERE books_info_isbn IN (
        SELECT isbn FROM books_info WHERE languages_language_id = c_language_test_id
    );
    DELETE FROM books_info WHERE languages_language_id = c_language_test_id;
        DELETE FROM books_info WHERE languages_language_id = c_language_test_id;
        DELETE FROM languages WHERE language_id = c_language_test_id;
        DELETE FROM languages WHERE language_id = c_language_test_id;
        INSERT INTO languages (language_id, name)
        VALUES (c_language_test_id, 'English');
    END;
    PROCEDURE setup_reader_underage IS
    BEGIN
        DELETE FROM borrowed_books WHERE readers_reader_id = c_reader_underage;
        DELETE FROM readers WHERE reader_id = c_reader_underage;
        INSERT INTO readers (reader_id, first_name, last_name, birth_date, penalty)
        VALUES (c_reader_underage, 'Marek', 'Duch', SYSDATE, 0);
    END;
    PROCEDURE setup_reader_with_penalty IS
    BEGIN
        DELETE FROM borrowed_books WHERE readers_reader_id = c_reader_penalty;
        DELETE FROM readers WHERE reader_id = c_reader_penalty;
        INSERT INTO readers (reader_id, first_name, last_name, birth_date, penalty)
        VALUES (c_reader_penalty, 'Marek', 'Duch', DATE '1990-01-01', 200);
    END;
    PROCEDURE setup_books_info_restricted IS
    BEGIN
         DELETE FROM books WHERE books_info_isbn = c_books_info_restricted_isbn;
         DELETE FROM books_info WHERE isbn = c_books_info_restricted_isbn;
         setup_language_test();
        setup_publisher_test();
        INSERT INTO books_info (isbn, title, published_date, is_age_restricted, publishers_publisher_id, languages_language_id)
        VALUES (c_books_info_restricted_isbn, 'Restricted Book', DATE '2020-01-01', 'Y', c_publisher_test_id, c_language_test_id);
    END;
    PROCEDURE setup_books_info_unrestricted IS
    BEGIN
        DELETE FROM books WHERE books_info_isbn = c_books_info_unrestricted_isbn;
        DELETE FROM books_info WHERE isbn = c_books_info_unrestricted_isbn;
        setup_language_test();
        setup_publisher_test();
        INSERT INTO books_info (isbn, title, published_date, is_age_restricted, publishers_publisher_id, languages_language_id)
        VALUES (c_books_info_unrestricted_isbn, 'Unrestricted Book', DATE '2020-01-01', 'N', c_publisher_test_id, c_language_test_id);
    END;
    PROCEDURE setup_book_restricted IS
    BEGIN
        DELETE FROM borrowed_books WHERE books_book_id = c_book_unrestricted;
        DELETE FROM borrowed_books WHERE books_book_id = c_book_restricted;
        DELETE FROM borrowed_books WHERE books_book_id = c_book_unavailable;
        DELETE FROM books WHERE book_id = c_book_restricted;
        setup_books_info_restricted();
        setup_library_branch_test();
        INSERT INTO books (book_id, acquisition_date, library_branches_branch_id, books_info_isbn)
        VALUES (c_book_restricted, SYSDATE, c_branch_test_id , c_books_info_restricted_isbn);
    END;
    PROCEDURE setup_book_unrestricted IS
    BEGIN
        DELETE FROM borrowed_books WHERE books_book_id = c_book_unrestricted;
        DELETE FROM borrowed_books WHERE books_book_id = c_book_restricted;
        DELETE FROM borrowed_books WHERE books_book_id = c_book_unavailable;
        DELETE FROM books WHERE book_id = c_book_unrestricted;
        setup_books_info_unrestricted();
        setup_library_branch_test();
        INSERT INTO books (book_id, acquisition_date, library_branches_branch_id, books_info_isbn)
        VALUES (c_book_unrestricted, SYSDATE, c_branch_test_id , c_books_info_unrestricted_isbn);
    END;
    
    PROCEDURE setup_book_unavailable IS
    BEGIN
        DELETE FROM borrowed_books WHERE books_book_id = c_book_unrestricted;
        DELETE FROM borrowed_books WHERE books_book_id = c_book_restricted;
        DELETE FROM borrowed_books WHERE books_book_id = c_book_unavailable;
        DELETE FROM books WHERE book_id = c_book_unavailable;
        setup_books_info_unrestricted();
        setup_library_branch_test();
        INSERT INTO books (book_id, acquisition_date, library_branches_branch_id, books_info_isbn)
        VALUES (c_book_unavailable, SYSDATE, c_branch_test_id , c_books_info_unrestricted_isbn);
    END;
    PROCEDURE setup_borrowed_book IS
    BEGIN
        setup_reader_underage();
        setup_book_unavailable();
        DELETE FROM borrowed_books WHERE books_book_id = c_book_unavailable AND readers_reader_id = c_reader_underage;
        INSERT INTO borrowed_books (borrowed_id, date_borrowed, due_date, is_due_date_extended, books_book_id, readers_reader_id)
        VALUES (c_borrowed_book , SYSDATE - 40, SYSDATE - 10, 'N', c_book_unavailable, c_reader_underage);
    END;
    PROCEDURE setup_borrowed_book_not_overdue IS
    BEGIN
        setup_reader_underage();
        setup_book_unavailable();
        DELETE FROM borrowed_books WHERE books_book_id = c_book_unavailable AND readers_reader_id = c_reader_underage;
        INSERT INTO borrowed_books (borrowed_id, date_borrowed, due_date, is_due_date_extended, books_book_id, readers_reader_id)
        VALUES (c_borrowed_book_not_overdue , SYSDATE, SYSDATE + 30, 'N', c_book_unavailable, c_reader_underage);
    END;
    PROCEDURE setup_borrowed_book_extended IS
    BEGIN
        setup_reader_underage();
        setup_book_unavailable();
        DELETE FROM borrowed_books WHERE books_book_id = c_book_unavailable AND readers_reader_id = c_reader_underage;
        INSERT INTO borrowed_books (borrowed_id, date_borrowed, due_date, is_due_date_extended, books_book_id, readers_reader_id)
        VALUES (c_borrowed_book_extended , SYSDATE - 10, SYSDATE + 40, 'Y', c_book_unavailable, c_reader_underage);
    END;
    
    FUNCTION test_return_moves_row_to_history RETURN BOOLEAN IS
    v_count_borrowed NUMBER;
    v_count_history  NUMBER;
    BEGIN
    setup_borrowed_book();
    BEGIN
        return_book(c_borrowed_book);

        -- borrowed_books no longer contains the row
        SELECT COUNT(*) INTO v_count_borrowed
        FROM borrowed_books
        WHERE borrowed_id = c_borrowed_book;

        -- borrowed_books_history contains the row
        SELECT COUNT(*) INTO v_count_history
        FROM borrowed_books_history
        WHERE readers_reader_id = c_reader_underage
          AND books_book_id = c_book_unavailable;
          
        ROLLBACK;
        RETURN (v_count_borrowed = 0 AND v_count_history = 1);
    EXCEPTION
        WHEN OTHERS THEN
            DBMS_OUTPUT.PUT_LINE('ERROR in test_return_moves_row_to_history: ' || SQLERRM);
            ROLLBACK;
            RETURN FALSE;
    END;
END;

    --run a single test
    PROCEDURE run_test(p_name VARCHAR2, result BOOLEAN, passed IN OUT NUMBER, failed IN OUT NUMBER) IS
    BEGIN
        IF result THEN
            DBMS_OUTPUT.PUT_LINE(p_name || ': PASSED');
            passed := passed + 1;
        ELSE
            DBMS_OUTPUT.PUT_LINE(p_name || ': FAIL');
            failed := failed + 1;
        END IF;
    END;
    
    PROCEDURE run_all_tests IS
    passed NUMBER := 0;
    failed NUMBER := 0;
    BEGIN
    
    run_test('No available copies', test_no_available_copies, passed, failed);
    run_test('Underage restricted', test_underage_restricted, passed, failed);
    run_test('Reader with penalty', test_reader_with_penalty, passed, failed);
    run_test('Positive unrestricted', test_positive_unrestricted, passed, failed);
    run_test('Positive restricted adult', test_positive_restricted_adult, passed, failed);
    run_test('Returning book moves row to history', test_return_moves_row_to_history, passed, failed);
    run_test('Adding penalty when returning late', test_penalty_added_on_late_return, passed, failed);
    run_test('Extending due date when extending borrowed book', test_extend_positive, passed, failed); 
    run_test('Extending due date when already extended', test_extend_already_extended, passed, failed);
    run_test('Extending after due date', test_extend_after_due_date, passed, failed);
    
    DBMS_OUTPUT.PUT_LINE('====================');
    DBMS_OUTPUT.PUT_LINE('Tests passed: ' || passed);
    DBMS_OUTPUT.PUT_LINE('Tests failed: ' || failed);
    END;
    
    
 FUNCTION test_no_available_copies RETURN BOOLEAN IS
  BEGIN
    setup_reader_adult();
    setup_borrowed_book();
    
    --inner block because we want to catch exceptions locally
    BEGIN
      borrow_book(c_book_unavailable, c_reader_adult);
      ROLLBACK;
      RETURN FALSE;
    EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        RETURN TRUE;
END;
  END;


FUNCTION test_underage_restricted RETURN BOOLEAN IS
BEGIN
    setup_reader_underage();
    setup_book_restricted();

    BEGIN
        borrow_book(c_book_restricted, c_reader_underage);
        ROLLBACK;
        RETURN FALSE;
   EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        RETURN TRUE;
END;
END;

FUNCTION test_reader_with_penalty RETURN BOOLEAN IS
    BEGIN
        setup_reader_with_penalty();
        setup_book_unrestricted();

        BEGIN
            borrow_book(c_book_unrestricted, c_reader_penalty);
            ROLLBACK;
            RETURN FALSE;
        EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        RETURN TRUE;
END;
    END;
    
FUNCTION test_positive_unrestricted RETURN BOOLEAN IS
BEGIN
    setup_reader_adult();
    setup_book_unrestricted();

    BEGIN
        borrow_book(c_book_unrestricted, c_reader_adult);
        ROLLBACK;
        RETURN TRUE;
   EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        DBMS_OUTPUT.PUT_LINE(
                'ERROR in test_positive_restricted_adult: ' || SQLERRM
            );
        RETURN FALSE;
END;
END;
FUNCTION test_positive_restricted_adult RETURN BOOLEAN IS
BEGIN
    setup_reader_adult();
    setup_book_restricted();

    BEGIN
        borrow_book(c_book_restricted, c_reader_adult);
        ROLLBACK;
        RETURN TRUE;
    EXCEPTION
    WHEN OTHERS THEN
    DBMS_OUTPUT.PUT_LINE(
                'ERROR in test_positive_restricted_adult: ' || SQLERRM
            );
        ROLLBACK;
        RETURN FALSE;
END;
END;

FUNCTION test_penalty_added_on_late_return RETURN BOOLEAN IS
    v_penalty_before NUMBER;
    v_penalty_after  NUMBER;
BEGIN
    setup_borrowed_book();
    SELECT penalty INTO v_penalty_before
    FROM readers
    WHERE reader_id = c_reader_underage;
     BEGIN
        return_book(c_borrowed_book);
        SELECT penalty INTO v_penalty_after
        FROM readers
        WHERE reader_id = c_reader_underage;
        ROLLBACK;
        RETURN (v_penalty_after > v_penalty_before);

    EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;
            DBMS_OUTPUT.PUT_LINE('ERROR in test_penalty_added_on_late_return: ' || SQLERRM);
            RETURN FALSE;
    END;
    END;
    
    FUNCTION test_extend_positive RETURN BOOLEAN IS
        v_before DATE;
        v_after  DATE;
    BEGIN
        setup_borrowed_book_not_overdue();
        
        SELECT due_date INTO v_before
        FROM borrowed_books
        WHERE borrowed_id = c_borrowed_book_not_overdue;
        BEGIN
            extend_borrowed_book(c_borrowed_book_not_overdue);
            SELECT due_date INTO v_after
            FROM borrowed_books
            WHERE borrowed_id = c_borrowed_book_not_overdue;
            ROLLBACK;
            RETURN (v_after > v_before);
        EXCEPTION
            WHEN OTHERS THEN
            ROLLBACK;
            RETURN FALSE;
    END;
    END;
    
    FUNCTION test_extend_already_extended RETURN BOOLEAN IS
    BEGIN
        setup_borrowed_book_extended();
        BEGIN
        extend_borrowed_book(c_borrowed_book_extended);
        ROLLBACK;
        RETURN FALSE;
        EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;
            RETURN TRUE;
    END;
    END;
    
    FUNCTION test_extend_after_due_date RETURN BOOLEAN IS
    BEGIN
        setup_borrowed_book();
        BEGIN
        extend_borrowed_book(c_borrowed_book);
        ROLLBACK;
        RETURN FALSE;
        EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;
            RETURN TRUE;
    END;
    END;
END;
/
-----
BEGIN
    borrow_tests.run_all_tests;
END;
/






