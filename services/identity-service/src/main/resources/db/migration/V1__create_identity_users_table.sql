CREATE TABLE identity_user
(
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    email VARCHAR(254) NOT NULL,

    password_hash VARCHAR(255) NOT NULL,

    account_status VARCHAR(30) NOT NULL
        DEFAULT 'PENDING_VERIFICATION',

    email_verified BOOLEAN NOT NULL
        DEFAULT FALSE,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_identity_user_email
        CHECK (LENGTH(TRIM(email)) > 0),

    CONSTRAINT chk_identity_user_status
        CHECK (
            account_status IN (
                'PENDING_VERIFICATION',
                'ACTIVE',
                'LOCKED',
                'SUSPENDED',
                'CLOSED'
            )
        )
);

CREATE UNIQUE INDEX uk_identity_user_email
    ON identity_user (LOWER(email));