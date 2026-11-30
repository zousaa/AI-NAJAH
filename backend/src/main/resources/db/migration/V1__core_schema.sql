-- Najah AI Hub : schéma cœur (phase 0)
-- Multi-tenant par colonne organization_id + Row Level Security (ADR-004).
-- Le catalogue (compétences, items) et la maîtrise sont globaux : la maîtrise suit l'élève.

CREATE EXTENSION IF NOT EXISTS vector;

-- ---------------------------------------------------------------- identity
CREATE TABLE organizations (
    id          uuid PRIMARY KEY,
    type        varchar(16)  NOT NULL CHECK (type IN ('SCHOOL', 'CENTER', 'TEACHER', 'NAJAH_DIRECT')),
    name        varchar(255) NOT NULL,
    city        varchar(120),
    created_at  timestamptz  NOT NULL DEFAULT now()
);

CREATE TABLE users (
    id                uuid PRIMARY KEY,
    keycloak_subject  varchar(64)  NOT NULL UNIQUE,
    display_name      varchar(255) NOT NULL,
    locale            varchar(8)   NOT NULL DEFAULT 'fr',
    created_at        timestamptz  NOT NULL DEFAULT now(),
    deleted_at        timestamptz
);

CREATE TABLE parent_links (
    parent_id     uuid NOT NULL REFERENCES users (id),
    student_id    uuid NOT NULL REFERENCES users (id),
    consent_at    timestamptz,
    PRIMARY KEY (parent_id, student_id)
);

CREATE TABLE memberships (
    user_id          uuid        NOT NULL REFERENCES users (id),
    organization_id  uuid        NOT NULL REFERENCES organizations (id),
    role             varchar(24) NOT NULL CHECK (role IN ('ADMIN', 'COORDINATOR', 'TEACHER', 'STUDENT', 'PARENT')),
    created_at       timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, organization_id, role)
);

-- ---------------------------------------------------------------- catalog
CREATE TABLE skills (
    id        uuid PRIMARY KEY,
    code      varchar(64)  NOT NULL UNIQUE,        -- ex. 2BAC-PC-PHY-RC-03
    level     varchar(16)  NOT NULL,               -- 1AC .. 2BAC
    track     varchar(16),                         -- PC, SVT, SM, SE ...
    subject   varchar(32)  NOT NULL,
    chapter   varchar(255) NOT NULL,
    label_fr  varchar(512) NOT NULL,
    label_ar  varchar(512)
);

CREATE TABLE skill_prerequisites (
    skill_id         uuid NOT NULL REFERENCES skills (id),
    prerequisite_id  uuid NOT NULL REFERENCES skills (id),
    PRIMARY KEY (skill_id, prerequisite_id),
    CHECK (skill_id <> prerequisite_id)
);

-- Format d'item inspiré d'OATutor : énoncé, étapes guidées, indices gradués, réponse attendue.
CREATE TABLE items (
    id          uuid PRIMARY KEY,
    skill_id    uuid        NOT NULL REFERENCES skills (id),
    language    varchar(8)  NOT NULL,
    payload     jsonb       NOT NULL,
    status      varchar(16) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'VALIDATED', 'RETIRED')),
    embedding   vector(1024),
    created_at  timestamptz NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------- classes
CREATE TABLE school_classes (
    id               uuid PRIMARY KEY,
    organization_id  uuid         NOT NULL REFERENCES organizations (id),
    kind             varchar(16)  NOT NULL CHECK (kind IN ('REAL', 'VIRTUAL')),
    name             varchar(255) NOT NULL,
    teacher_id       uuid REFERENCES users (id),
    seat_limit       integer      NOT NULL CHECK (seat_limit >= 0),
    created_at       timestamptz  NOT NULL
);

CREATE TABLE enrollments (
    id               uuid PRIMARY KEY,
    organization_id  uuid        NOT NULL REFERENCES organizations (id),
    class_id         uuid        NOT NULL REFERENCES school_classes (id),
    student_id       uuid        NOT NULL REFERENCES users (id),
    status           varchar(24) NOT NULL CHECK (status IN ('PENDING_PAYMENT', 'ACTIVE', 'ENDED')),
    payer            varchar(16) NOT NULL CHECK (payer IN ('ORGANIZATION', 'PARENT', 'NONE')),
    created_at       timestamptz NOT NULL
);

CREATE INDEX enrollments_class_status_idx ON enrollments (class_id, status);
CREATE INDEX enrollments_student_idx ON enrollments (student_id);

-- ---------------------------------------------------------------- learning
CREATE TABLE attempts (
    id           uuid PRIMARY KEY,
    student_id   uuid        NOT NULL REFERENCES users (id),
    item_id      uuid        NOT NULL REFERENCES items (id),
    correct      boolean     NOT NULL,
    hints_used   smallint    NOT NULL DEFAULT 0,
    duration_ms  integer,
    created_at   timestamptz NOT NULL DEFAULT now()
);
-- À partitionner par mois quand le volume l'exigera (environ 300 réponses par élève et par mois en période d'examen).

CREATE TABLE mastery (
    student_id   uuid             NOT NULL REFERENCES users (id),
    skill_id     uuid             NOT NULL REFERENCES skills (id),
    p_known      double precision NOT NULL CHECK (p_known BETWEEN 0 AND 1),
    next_review  timestamptz,
    updated_at   timestamptz      NOT NULL DEFAULT now(),
    PRIMARY KEY (student_id, skill_id)
);

CREATE TABLE bkt_parameters (
    skill_id      uuid PRIMARY KEY REFERENCES skills (id),
    p_init        double precision NOT NULL,
    p_learn       double precision NOT NULL,
    p_slip        double precision NOT NULL,
    p_guess       double precision NOT NULL,
    fitted_at     timestamptz      NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------- teachers
CREATE TABLE teacher_profiles (
    user_id          uuid PRIMARY KEY REFERENCES users (id),
    organization_id  uuid         REFERENCES organizations (id),
    tier             varchar(16)  NOT NULL DEFAULT 'DECOUVERTE' CHECK (tier IN ('DECOUVERTE', 'PRO', 'EXPERT')),
    verified_at      timestamptz,
    score            numeric(2, 1),
    rating_count     integer      NOT NULL DEFAULT 0
);

-- ---------------------------------------------------------------- billing
CREATE TABLE subscriptions (
    id            uuid PRIMARY KEY,
    payer_id      uuid        NOT NULL REFERENCES users (id),
    plan_code     varchar(32) NOT NULL,
    target_type   varchar(16) NOT NULL CHECK (target_type IN ('STUDENT', 'CLASS', 'ORGANIZATION', 'TEACHER')),
    target_id     uuid        NOT NULL,
    status        varchar(16) NOT NULL,
    period_start  date        NOT NULL,
    period_end    date
);

-- ---------------------------------------------------------------- Row Level Security
-- L'application positionne SET LOCAL najah.org_ids = '<uuid>,<uuid>' au début de chaque transaction.
-- TODO : rôle applicatif distinct du propriétaire des tables, puis FORCE ROW LEVEL SECURITY.
ALTER TABLE school_classes ENABLE ROW LEVEL SECURITY;
ALTER TABLE enrollments ENABLE ROW LEVEL SECURITY;

CREATE POLICY school_classes_by_org ON school_classes
    USING (organization_id::text = ANY (string_to_array(current_setting('najah.org_ids', true), ',')));

CREATE POLICY enrollments_by_org ON enrollments
    USING (organization_id::text = ANY (string_to_array(current_setting('najah.org_ids', true), ',')));

-- Organisation unique qui porte les classes virtuelles Najah (ADR-005)
INSERT INTO organizations (id, type, name, city)
VALUES ('00000000-0000-0000-0000-000000000001', 'NAJAH_DIRECT', 'Najah Direct', 'Casablanca');
