-- Remove the known placeholder profile from the public faculty marketplace.
-- Keep its record for audit and later correction; no account or history is deleted.
UPDATE faculty_profiles
SET verification_status='SUSPENDED', availability_status='OFFLINE', verification_notes='Hidden from public directory: placeholder profile content requires verification.'
WHERE LOWER(TRIM(biography)) IN ('qwertyui', 'sample profile', 'demo profile');
