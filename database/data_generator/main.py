from faker import Faker
from pathlib import Path
import random
import csv
from datetime import datetime, timedelta


def write_csv(filename, rows, header):
    with Path.open(filename, "w", newline="", encoding="utf-8") as f:
        writer = csv.writer(f)
        writer.writerow(header)
        writer.writerows(rows)


fake = Faker()

addresses = []
for i in range(1, 51):
    addresses.append([
        i,
        fake.street_name(),
        fake.postcode(),
        fake.city()
    ])

write_csv("addresses.csv", addresses, ["address_id", "street", "postal_code", "city"])

authors = []
for i in range(1, 31):
    authors.append([i, fake.first_name(), fake.last_name()])

write_csv("authors.csv", authors, ["author_id", "first_name", "last_name"])

languages = []
for i in range(1, 11):
    languages.append([i, fake.language_name()])

write_csv("languages.csv", languages, ["language_id", "name"])

readers = []
for i in range(1, 101):
    readers.append([
        i,
        fake.first_name(),
        fake.last_name(),
        fake.date_of_birth(minimum_age=10, maximum_age=90),
        random.randint(0, 200)
    ])

write_csv("readers.csv", readers, ["reader_id", "first_name", "last_name",
                                   "birth_date", "penalty"])

branches = []
for i in range(1, 6):
    branches.append([i, fake.company(), random.randint(1, 50)])

write_csv("branches.csv", branches, ["branch_id", "name", "addresses_address_id"])

publishers = []
for i in range(1, 21):
    publishers.append([
        i,
        fake.company(),
        fake.phone_number(),
        fake.company_email(),
        random.randint(1, 50)
    ])

write_csv("publishers.csv", publishers, ["publisher_id", "name", "telephone",
                                         "email", "addresses_address_id"])

books_info = []
for _ in range(1, 201):
    isbn = fake.isbn13()
    books_info.append([
        isbn,
        fake.sentence(nb_words=3),
        fake.date_between(start_date="-70y", end_date="today"),
        random.choice(["Y", "N"]),
        random.randint(1, 20),
        random.randint(1, 10)
    ])

write_csv("books_info.csv", books_info, ["isbn", "title", "published_date",
                                         "is_age_restricted", "publishers_publisher_id",
                                         "languages_language_id"])

books = []
for i in range(1, 501):
    books.append([
        i,
        fake.date_between(start_date="-10y", end_date="today"),
        random.randint(1, 5),
        random.choice(books_info)[0]
    ])

write_csv("books.csv", books, ["book_id", "acquisition_date",
                               "library_branches_branch_id", "books_info_isbn"])

book_authors = []
for _ in range(400):
    book_authors.append([
        random.randint(1, 30),
        random.choice(books_info)[0]
    ])

write_csv("book_authors.csv", book_authors, ["authors_author_id", "books_info_isbn"])

book_categories = []
for _ in range(400):
    book_categories.append([
        random.randint(1, 10),
        random.choice(books_info)[0]
    ])

write_csv("book_categories.csv", book_categories, ["category_id", "books_info_isbn"])

borrowed = []
for i in range(1, 201):
    borrowed.append([
        i,
        fake.date_between(start_date="-100d", end_date="today"),
        fake.date_between(start_date="today", end_date="+30d"),
        random.choice(["Y", "N"]),
        random.randint(1, 500),
        random.randint(1, 100)
    ])

write_csv("borrowed.csv", borrowed, ["borrowed_id", "date_borrowed", "due_date",
                                     "is_due_date_extended", "books_book_id",
                                     "readers_reader_id"])

borrowed_hist = []
for i in range(1, 301):
    borrowed_hist.append([
        i,
        fake.date_between(start_date="-500d", end_date="-100d"),
        fake.date_between(start_date="-100d", end_date="today"),
        random.randint(1, 100),
        random.randint(1, 500)
    ])

write_csv("borrowed_history.csv", borrowed_hist, ["borrowed_history_id",
                                                  "date_borrowed", "date_returned",
                                                  "readers_reader_id", "books_book_id"])
