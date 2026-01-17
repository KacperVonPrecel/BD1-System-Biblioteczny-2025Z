---borrow tests
CREATE OR REPLACE PACKAGE borrow_tests IS
    FUNCTION test_no_available_copies RETURN BOOLEAN;
    FUNCTION test_underage_restricted RETURN BOOLEAN;
    FUNCTION test_reader_with_penalty RETURN BOOLEAN;
    FUNCTION test_positive_unrestricted RETURN BOOLEAN;
    FUNCTION test_positive_restricted_adult RETURN BOOLEAN;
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
    c_branch_test_id                CONSTANT NUMBER := -8001;
    
    
    --helper procedures for inserting test data
    PROCEDURE setup_reader_adult IS
    BEGIN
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
        DELETE FROM publishers WHERE publisher_id = c_publisher_test_id;
        setup_address_publisher_test();
        INSERT INTO publishers (publisher_id, name, telephone, email, addresses_address_id)
        VALUES (c_publisher_test_id, 'Test Publisher', '123456789', 'test@example.com', c_address_publisher);
    END;
    PROCEDURE setup_language_test IS
    BEGIN
        DELETE FROM languages WHERE language_id = c_language_test_id;
        INSERT INTO languages (language_id, name)
        VALUES (c_language_test_id, 'English');
    END;
    PROCEDURE setup_reader_underage IS
    BEGIN
        DELETE FROM readers WHERE reader_id = c_reader_underage;
        INSERT INTO readers (reader_id, first_name, last_name, birth_date, penalty)
        VALUES (c_reader_underage, 'Marek', 'Duch', SYSDATE, 0);
    END;
    PROCEDURE setup_reader_with_penalty IS
    BEGIN
        DELETE FROM readers WHERE reader_id = c_reader_penalty;
        INSERT INTO readers (reader_id, first_name, last_name, birth_date, penalty)
        VALUES (c_reader_penalty, 'Marek', 'Duch', DATE '1990-01-01', 200);
    END;
    PROCEDURE setup_books_info_restricted IS
    BEGIN
        setup_language_test();
        setup_publisher_test();
        DELETE FROM books_info WHERE isbn = c_books_info_restricted_isbn;
        INSERT INTO books_info (isbn, title, published_date, is_age_restricted, publishers_publisher_id, languages_language_id)
        VALUES (c_books_info_restricted_isbn, 'Restricted Book', DATE '2020-01-01', 'Y', c_publisher_test_id, c_language_test_id);
    END;
    PROCEDURE setup_books_info_unrestricted IS
    BEGIN
        setup_language_test();
        setup_publisher_test();
        DELETE FROM books_info WHERE isbn = c_books_info_unrestricted_isbn;
        INSERT INTO books_info (isbn, title, published_date, is_age_restricted, publishers_publisher_id, languages_language_id)
        VALUES (c_books_info_unrestricted_isbn, 'Unrestricted Book', DATE '2020-01-01', 'N', c_publisher_test_id, c_language_test_id);
    END;
    PROCEDURE setup_book_restricted IS
    BEGIN
        setup_books_info_restricted();
        setup_library_branch_test();
        DELETE FROM books WHERE book_id = c_book_restricted;
        INSERT INTO books (book_id, acquisition_date, library_branches_branch_id, books_info_isbn)
        VALUES (c_book_restricted, SYSDATE, c_branch_test_id , c_books_info_restricted_isbn);
    END;
    PROCEDURE setup_book_unrestricted IS
    BEGIN
        setup_books_info_unrestricted();
        setup_library_branch_test();
        DELETE FROM books WHERE book_id = c_book_unrestricted;
        INSERT INTO books (book_id, acquisition_date, library_branches_branch_id, books_info_isbn)
        VALUES (c_book_unrestricted, SYSDATE, c_branch_test_id , c_books_info_unrestricted_isbn);
    END;
    
    PROCEDURE setup_book_unavailable IS
    BEGIN
    setup_books_info_unrestricted();
    setup_library_branch_test();
        DELETE FROM books WHERE book_id = c_book_unavailable;
        INSERT INTO books (book_id, acquisition_date, library_branches_branch_id, books_info_isbn)
        VALUES (c_book_unavailable, SYSDATE, c_branch_test_id , c_books_info_unrestricted_isbn);
    END;
    PROCEDURE setup_borrowed_book IS
    BEGIN
        setup_reader_underage();
        setup_book_unavailable();
        DELETE FROM borrowed_books WHERE books_book_id = c_book_unavailable AND readers_reader_id = c_reader_underage;
        INSERT INTO borrowed_books (borrowed_id, date_borrowed, due_date, is_due_date_extended, books_book_id, readers_reader_id)
        VALUES (c_borrowed_book , SYSDATE, SYSDATE + 30, 'N', c_book_unavailable, c_reader_underage);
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
END;
/

BEGIN
    borrow_tests.run_all_tests;
END;
/






