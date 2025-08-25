-- Suppression sécurisée des tables

--Copie exacte de la bd mise a part que insert_ts n'est plus NOT NULL car
--Ceci est gerer par le trigger et non pas par l'application
DROP TABLE IF EXISTS comment CASCADE;
DROP TABLE IF EXISTS book_author CASCADE;
DROP TABLE IF EXISTS book CASCADE;
DROP TABLE IF EXISTS author CASCADE;
DROP TABLE IF EXISTS publisher CASCADE;

-- Table des auteurs
CREATE TABLE author (
        author_id SERIAL PRIMARY KEY,
        first_name VARCHAR(100) NOT NULL,
        last_name VARCHAR(100) NOT NULL,
        email VARCHAR(150) UNIQUE,
        date_of_birth DATE,
        inserted_ts TIMESTAMP ,
        updated_ts TIMESTAMP
);

-- Table des éditeurs
CREATE TABLE publisher (
                           publisher_id SERIAL PRIMARY KEY,
                           name VARCHAR(150) NOT NULL,
                           inserted_ts TIMESTAMP,
                           updated_ts TIMESTAMP
);

-- Table des livres
CREATE TABLE book (
                      book_id SERIAL PRIMARY KEY,
                      title VARCHAR(255) NOT NULL,
                      description TEXT,
                      nb_pages INTEGER,
                      isbn VARCHAR(20) UNIQUE,
                      price NUMERIC(10, 2),
                      publication_date DATE,
                      publisher_id INTEGER REFERENCES publisher(publisher_id) ON DELETE SET NULL,
                      inserted_ts TIMESTAMP,
                      updated_ts TIMESTAMP
);

-- Table d'association livre-auteur
CREATE TABLE book_author (
                             book_id INTEGER REFERENCES book(book_id) ON DELETE CASCADE,
                             author_id INTEGER REFERENCES author(author_id) ON DELETE CASCADE,
                             inserted_ts TIMESTAMP,
                             updated_ts TIMESTAMP,
                             PRIMARY KEY (book_id, author_id)
);

-- Table des commentaires
CREATE TABLE comment (
                         comment_id SERIAL PRIMARY KEY,
                         book_id INTEGER REFERENCES book(book_id) ON DELETE CASCADE,
                         comment TEXT,
                         stars INTEGER CHECK (stars BETWEEN 0 AND 5),
                         hide BOOLEAN DEFAULT FALSE,
                         inserted_ts TIMESTAMP ,
                         updated_ts TIMESTAMP
);

ALTER TABLE comment ALTER COLUMN comment_id RESTART WITH 1;
ALTER TABLE book_author ALTER COLUMN book_id RESTART WITH 1;
ALTER TABLE book ALTER COLUMN book_id RESTART WITH 1;
ALTER TABLE author ALTER COLUMN author_id RESTART WITH 1;
ALTER TABLE publisher ALTER COLUMN publisher_id RESTART WITH 1;

-- === Publishers ===
INSERT INTO publisher (name, inserted_ts) VALUES
    ('Éditeur Actif A'      , CURRENT_TIMESTAMP),
    ('Éditeur Actif B'      , CURRENT_TIMESTAMP),
    ('Éditeur Sans Livres'  , CURRENT_TIMESTAMP);

-- === Authors ===
INSERT INTO author (first_name, last_name, email, date_of_birth, inserted_ts) VALUES
    ('Alice'               , 'Dupuis' , 'alice@email.com' , '1980-01-01' , CURRENT_TIMESTAMP),
    ('Bob'                 , 'Martin' , NULL              , '1975-03-15' , CURRENT_TIMESTAMP),          -- 🔍 email NULL
    ('Clara'               , 'Dupuis' , 'clara@email.com' , NULL         , CURRENT_TIMESTAMP),          -- 🔍 date NULL
    ('David'               , 'Lemoine', NULL              , NULL         , CURRENT_TIMESTAMP),
    ('Auteur Sans Livre'   , 'Isolé'  , NULL              , NULL         , CURRENT_TIMESTAMP);          -- 🔍 Aucun livre

-- === Books ===
INSERT INTO book (title, description, nb_pages, isbn, price, publication_date, publisher_id, inserted_ts) VALUES
    ('Livre avec un auteur et un commentaire'      , 'Test simple'   , 150, '9780000000001', 10.0, '2020-01-01', 1, CURRENT_TIMESTAMP),
    ('Livre avec deux auteurs'                     , 'Test co-écriture', 200, '9780000000002', 15.0, '2021-02-02', 1, CURRENT_TIMESTAMP),
    ('Livre avec trois auteurs et trois commentaires', 'Cas complexe', 300, '9780000000003', 20.0, '2022-03-03', 2, CURRENT_TIMESTAMP),
    ('Livre sans commentaire'                      , 'Pas de feedback', 100, '9780000000004', 8.0 , '2023-04-04', 2, CURRENT_TIMESTAMP),
    ('Livre sans auteur'                           , 'Erreur volontaire', 120, '9780000000005', 9.0 , '2024-05-05', 1, CURRENT_TIMESTAMP); -- 🔍 Pas de book_author

-- === Book-Author associations ===
INSERT INTO book_author (book_id, author_id, inserted_ts) VALUES
    (1, 1, CURRENT_TIMESTAMP),                        -- 1 auteur
    (2, 1, CURRENT_TIMESTAMP), (2, 2, CURRENT_TIMESTAMP),                -- 2 auteurs
    (3, 1, CURRENT_TIMESTAMP), (3, 2, CURRENT_TIMESTAMP), (3, 3, CURRENT_TIMESTAMP); -- 3 auteurs
-- Book 4 → pas d’auteur
-- Book 5 → pas d’auteur

-- === Comments ===
INSERT INTO comment (book_id, comment, stars, hide, inserted_ts) VALUES
    (1, 'Super lecture !'         , 5, FALSE, CURRENT_TIMESTAMP),              -- 1 commentaire
    (3, 'Excellent ouvrage.'      , 5, FALSE, CURRENT_TIMESTAMP),
    (3, 'Un peu long.'            , 3, FALSE, CURRENT_TIMESTAMP),
    (3, 'Trop de co-auteurs !'    , 2, TRUE , CURRENT_TIMESTAMP),         -- 3 commentaires
    (2, 'Coécriture bien menée.'  , 4, FALSE, CURRENT_TIMESTAMP),
    (4, 'Pas de commentaire.'     , 4, FALSE, CURRENT_TIMESTAMP);
