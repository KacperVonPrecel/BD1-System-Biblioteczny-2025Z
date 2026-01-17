CREATE OR REPLACE PACKAGE books_tests IS
    FUNCTION test_quality_control_output RETURN BOOLEAN;
    FUNCTION test_quality_control_total RETURN BOOLEAN;
    FUNCTION test_isbn_prefix_total RETURN BOOLEAN;
    PROCEDURE run_all_tests;
END;
/

CREATE OR REPLACE PACKAGE BODY books_tests 
IS
    c_book_old_1      CONSTANT VARCHAR2(20) := '-1001';
    c_book_old_2      CONSTANT VARCHAR2(20) := '-1002';
    c_book_new        CONSTANT VARCHAR2(20) := '-1003';

    c_books_info_test CONSTANT VARCHAR2(20) := '-1100';

    PROCEDURE setup_books_info 
    IS
    BEGIN
        DELETE FROM books_info WHERE isbn = c_books_info_test;

        INSERT INTO books_info (isbn, title, published_date, is_age_restricted,
                                publishers_publisher_id, languages_language_id)
        VALUES (c_books_info_test, 'Test Book', DATE '2010-01-01', 'N', 1, 1);
    END;

    PROCEDURE setup_books 
    IS
    BEGIN
        setup_books_info();

        DELETE FROM books WHERE book_id IN (c_book_old_1, c_book_old_2, c_book_new);

        INSERT INTO books (book_id, acquisition_date, library_branches_branch_id, books_info_isbn)
        VALUES (c_book_old_1, ADD_MONTHS(SYSDATE, -72), 1, c_books_info_test);

        INSERT INTO books (book_id, acquisition_date, library_branches_branch_id, books_info_isbn)
        VALUES (c_book_old_2, ADD_MONTHS(SYSDATE, -80), 1, c_books_info_test);

        INSERT INTO books (book_id, acquisition_date, library_branches_branch_id, books_info_isbn)
        VALUES (c_book_new, SYSDATE, 1, c_books_info_test);
    END;

    FUNCTION test_quality_control_output 
    RETURN BOOLEAN 
    IS
    BEGIN
        setup_books();

        BEGIN
            books_quality_control;
        EXCEPTION
            WHEN OTHERS THEN
                ROLLBACK;
                RETURN FALSE;
        END;

        ROLLBACK;
        RETURN TRUE;
    END;

    FUNCTION test_quality_control_total 
    RETURN BOOLEAN 
    IS
        v_before_setup  NUMBER;
        v_after_setup   NUMBER;
    BEGIN
        v_before_setup := books_quality_control_total;

        setup_books();

        v_after_setup := books_quality_control_total;

        ROLLBACK;
        RETURN ((v_after_setup - v_before_setup) = 2);
    END;

    FUNCTION test_quality_control_total_empty 
    RETURN BOOLEAN 
    IS
        v_result NUMBER;
    BEGIN
        DELETE FROM books WHERE book_id IN (c_book_old_1, c_book_old_2, c_book_new);

        v_result := books_quality_control_total;

        ROLLBACK;
        RETURN (v_result = 0);
    END;


    FUNCTION test_isbn_prefix_total 
    RETURN BOOLEAN 
    IS
        v_result NUMBER;
    BEGIN
        setup_books();

        v_result := books_isbn_prefix_total(SUBSTR(c_books_info_test, 1, 2));

        ROLLBACK;
        RETURN (v_result = 3);
    END;

    PROCEDURE run_all_tests 
    IS
    BEGIN
        dbms_output.put_line('--- BOOKS TESTS ---');

        dbms_output.put_line('Test 1 (quality control procedure): ' ||
            CASE WHEN test_quality_control_output THEN 'PASSED' ELSE 'FAILED' END);

        dbms_output.put_line('Test 2 (quality control total): ' ||
            CASE WHEN test_quality_control_total THEN 'PASSED' ELSE 'FAILED' END);

        dbms_output.put_line('Test 3 (quality control total empty): ' ||
            CASE WHEN test_quality_control_total THEN 'PASSED' ELSE 'FAILED' END);

        dbms_output.put_line('Test 4 (ISBN prefix total): ' ||
            CASE WHEN test_isbn_prefix_total THEN 'PASSED' ELSE 'FAILED' END);
    END;
END;
/

BEGIN
    books_tests.run_all_tests;
END;
/