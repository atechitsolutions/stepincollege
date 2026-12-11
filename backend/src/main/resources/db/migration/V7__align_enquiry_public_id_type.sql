-- The public enquiry identifier is a Java String and should use VARCHAR.
ALTER TABLE enquiries
  MODIFY public_id VARCHAR(16) NOT NULL;
