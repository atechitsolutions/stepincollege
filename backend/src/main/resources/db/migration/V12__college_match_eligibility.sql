ALTER TABLE college_courses
  ADD COLUMN min_class10_percent DECIMAL(5,2) NULL,
  ADD COLUMN min_class12_percent DECIMAL(5,2) NULL,
  ADD COLUMN allowed_streams VARCHAR(300) NULL,
  ADD COLUMN accepted_exam VARCHAR(80) NULL,
  ADD COLUMN min_exam_score DECIMAL(10,2) NULL;
