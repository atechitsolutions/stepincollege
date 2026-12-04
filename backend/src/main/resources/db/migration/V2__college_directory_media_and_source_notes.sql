ALTER TABLE colleges
  ADD COLUMN college_category VARCHAR(120) NULL,
  ADD COLUMN place_area VARCHAR(300) NULL,
  ADD COLUMN rank_note VARCHAR(300) NULL,
  ADD COLUMN entrance_exam VARCHAR(500) NULL,
  ADD COLUMN main_courses VARCHAR(1000) NULL,
  ADD COLUMN data_note VARCHAR(1000) NULL,
  ADD COLUMN campus_image_url VARCHAR(1000) NULL,
  ADD COLUMN image_source_url VARCHAR(1000) NULL;

-- Directory rows from the user-supplied Jaipur list are loaded by the local profile
-- from data/jaipur-colleges.csv. User-provided rows retain UNVERIFIED status.
