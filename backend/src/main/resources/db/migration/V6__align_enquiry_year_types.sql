-- The JPA entity maps both year columns as Integer.
ALTER TABLE enquiries
  MODIFY passing_year INT NULL,
  MODIFY preferred_admission_year INT NULL;
