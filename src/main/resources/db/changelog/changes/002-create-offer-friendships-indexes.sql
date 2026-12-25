--liquibase formatted sql

--changeset offer_friendships:002
CREATE INDEX idx_offer_friendships_incoming
    ON offer_friendships (to_user_id, status, created_at DESC);

CREATE INDEX idx_offer_friendships_outgoing
    ON offer_friendships (from_user_id, status, created_at DESC);

CREATE UNIQUE INDEX ux_offer_friendships_from_to
    ON offer_friendships (from_user_id, to_user_id);

--rollback DROP INDEX idx_offer_friendships_outgoing;
--rollback DROP INDEX idx_offer_friendships_incoming;
--rollback DROP INDEX ux_offer_friendships_from_to;