-- liquibase formatted sql

-- changeset stashkov:2026-05-02--01-init-all-tables

CREATE TABLE IF NOT EXISTS users (
        id BIGSERIAL PRIMARY KEY,
        email VARCHAR(255) NOT NULL UNIQUE,
        password VARCHAR(255) NOT NULL,
        name VARCHAR(255) NOT NULL,
        city VARCHAR(255),
        registered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
        role VARCHAR(20) NOT NULL DEFAULT 'USER',
        verification_code VARCHAR(255),
        enabled BOOLEAN NOT NULL DEFAULT FALSE
    );


CREATE TABLE IF NOT EXISTS tags (
        id BIGSERIAL PRIMARY KEY,
        name VARCHAR(255) NOT NULL UNIQUE,
        clubs_count INT DEFAULT 0 NOT NULL
    );


CREATE TABLE IF NOT EXISTS clubs (
        id BIGSERIAL PRIMARY KEY,
        name VARCHAR(255) NOT NULL,
        description VARCHAR(2047),
        owner_id BIGINT NOT NULL,
        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
        CONSTRAINT fk_club_owner FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE RESTRICT
    );

CREATE TABLE IF NOT EXISTS club_tags (
        club_id BIGINT NOT NULL,
        tag_id BIGINT NOT NULL,
        PRIMARY KEY (club_id, tag_id),
        CONSTRAINT fk_club_tags_club FOREIGN KEY (club_id) REFERENCES clubs(id) ON DELETE CASCADE,
        CONSTRAINT fk_club_tags_tag FOREIGN KEY (tag_id) REFERENCES tags(id)
    );

CREATE TABLE IF NOT EXISTS club_members (
        id BIGSERIAL PRIMARY KEY,
        user_id BIGINT NOT NULL,
        club_id BIGINT NOT NULL,
        role VARCHAR(20) NOT NULL DEFAULT 'MEMBER',
        joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
        CONSTRAINT fk_cm_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
        CONSTRAINT fk_cm_club FOREIGN KEY (club_id) REFERENCES clubs(id),
        CONSTRAINT unique_user_club UNIQUE (user_id, club_id)
    );

CREATE TABLE IF NOT EXISTS topics (
        id BIGSERIAL PRIMARY KEY,
        club_id BIGINT NOT NULL,
        author_id BIGINT NOT NULL,
        title VARCHAR(255) NOT NULL,
        content VARCHAR(2047),
        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
        CONSTRAINT fk_topic_club FOREIGN KEY (club_id) REFERENCES clubs(id) ON DELETE CASCADE,
        CONSTRAINT fk_topic_author FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS topic_images (
        topic_id BIGINT NOT NULL,
        image_url VARCHAR(2047) NOT NULL,
        CONSTRAINT fk_topic_images_topic FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS comments (
        id BIGSERIAL PRIMARY KEY,
        topic_id BIGINT NOT NULL,
        author_id BIGINT NOT NULL,
        text VARCHAR(2047) NOT NULL,
        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
        CONSTRAINT fk_comment_topic FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE CASCADE,
        CONSTRAINT fk_comment_author FOREIGN KEY (author_id) REFERENCES users(id) ON DELETE CASCADE
    );


CREATE TABLE IF NOT EXISTS events (
        id BIGSERIAL PRIMARY KEY,
        club_id BIGINT NOT NULL,
        title VARCHAR(255) NOT NULL,
        address VARCHAR(255),
        date_time TIMESTAMP NOT NULL,
        max_participants INT,
        status VARCHAR(20) NOT NULL DEFAULT 'PLANNED',
        CONSTRAINT fk_event_club FOREIGN KEY (club_id) REFERENCES clubs(id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS event_registrations (
        id BIGSERIAL PRIMARY KEY,
        user_id BIGINT NOT NULL,
        event_id BIGINT NOT NULL,
        status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
        registered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
        CONSTRAINT fk_er_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
        CONSTRAINT fk_er_event FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE CASCADE,
        CONSTRAINT unique_user_event UNIQUE (user_id, event_id)
    );

CREATE INDEX IF NOT EXISTS idx_clubs_owner_id ON clubs(owner_id);
CREATE INDEX IF NOT EXISTS idx_topics_club_id ON topics(club_id);
CREATE INDEX IF NOT EXISTS idx_topics_author_id ON topics(author_id);
CREATE INDEX IF NOT EXISTS idx_topic_images_topic_id ON topic_images(topic_id);
CREATE INDEX IF NOT EXISTS idx_comments_topic_id ON comments(topic_id);
CREATE INDEX IF NOT EXISTS idx_events_club_id ON events(club_id);
CREATE INDEX IF NOT EXISTS idx_event_registrations_event_id ON event_registrations(event_id);
CREATE INDEX IF NOT EXISTS idx_event_registrations_user_id ON event_registrations(user_id);
CREATE INDEX IF NOT EXISTS idx_club_members_club_id ON club_members(club_id);
CREATE INDEX IF NOT EXISTS idx_club_members_user_id ON club_members(user_id);
CREATE INDEX IF NOT EXISTS idx_tags_clubs_count ON tags (clubs_count DESC);