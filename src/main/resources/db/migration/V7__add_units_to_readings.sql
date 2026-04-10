-- Feature 12: Unit Conversion - Metadata persistence
ALTER TABLE sensor_readings ADD COLUMN original_unit VARCHAR(16);
ALTER TABLE sensor_readings ADD COLUMN canonical_unit VARCHAR(16);
