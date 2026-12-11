-- These fields are mapped as Java strings and must use VARCHAR columns for JPA validation.
ALTER TABLE colleges
  MODIFY ownership VARCHAR(255) NULL,
  MODIFY verification_status VARCHAR(255) NOT NULL DEFAULT 'UNVERIFIED',
  MODIFY admission_status VARCHAR(255) NOT NULL DEFAULT 'UNKNOWN';

ALTER TABLE enquiries
  MODIFY status VARCHAR(255) NOT NULL DEFAULT 'NEW';
