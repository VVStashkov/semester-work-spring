-- liquibase formatted sql

-- changeset stashkov:2026-05-17--04-add-tags-triggers splitStatements:false dbms:postgresql

CREATE OR REPLACE FUNCTION increment_tag_clubs_count()
    RETURNS TRIGGER AS $$
BEGIN
    UPDATE tags SET clubs_count = clubs_count + 1 WHERE id = NEW.tag_id;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_club_tags_insert
    AFTER INSERT ON club_tags
    FOR EACH ROW
EXECUTE FUNCTION increment_tag_clubs_count();


CREATE OR REPLACE FUNCTION decrement_tag_clubs_count()
    RETURNS TRIGGER AS $$
BEGIN
    UPDATE tags SET clubs_count = clubs_count - 1 WHERE id = OLD.tag_id;
    RETURN OLD;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_club_tags_delete
    AFTER DELETE ON club_tags
    FOR EACH ROW
EXECUTE FUNCTION decrement_tag_clubs_count();