CREATE TABLE university (
  id BIGSERIAL PRIMARY KEY,
  name TEXT NOT NULL,
  aliases TEXT[],
  code TEXT,
  province TEXT,
  city TEXT,
  ownership TEXT,
  type TEXT,
  double_first_class BOOLEAN DEFAULT FALSE,
  is_985 BOOLEAN DEFAULT FALSE,
  is_211 BOOLEAN DEFAULT FALSE,
  website TEXT,
  badges TEXT[]
);

CREATE TABLE college (
  id BIGSERIAL PRIMARY KEY,
  university_id BIGINT NOT NULL REFERENCES university(id),
  name TEXT NOT NULL,
  alias TEXT,
  website TEXT
);

CREATE TABLE major (
  id BIGSERIAL PRIMARY KEY,
  moe_code TEXT,
  name_std TEXT NOT NULL,
  discipline_category TEXT,
  sub_category TEXT,
  degree_level TEXT,
  years INT
);

CREATE TABLE college_major (
  id BIGSERIAL PRIMARY KEY,
  college_id BIGINT NOT NULL REFERENCES college(id),
  major_id BIGINT NOT NULL REFERENCES major(id),
  name_local TEXT,
  degree_awarded TEXT,
  remarks TEXT
);

CREATE TABLE scoreline_province (
  id BIGSERIAL PRIMARY KEY,
  province TEXT NOT NULL,
  year INT NOT NULL,
  subject_track TEXT NOT NULL,
  batch TEXT NOT NULL,
  control_score INT,
  control_rank INT
);

CREATE TABLE admission_group (
  id BIGSERIAL PRIMARY KEY,
  university_id BIGINT NOT NULL REFERENCES university(id),
  province TEXT NOT NULL,
  year INT NOT NULL,
  group_code TEXT NOT NULL,
  group_name TEXT,
  subject_requirements JSONB,
  remarks TEXT
);

CREATE TABLE group_offer (
  id BIGSERIAL PRIMARY KEY,
  admission_group_id BIGINT NOT NULL REFERENCES admission_group(id),
  college_major_id BIGINT NOT NULL REFERENCES college_major(id),
  tuition INT,
  plan_quota INT
);

CREATE TABLE cutoff (
  id BIGSERIAL PRIMARY KEY,
  college_major_id BIGINT NOT NULL REFERENCES college_major(id),
  province TEXT NOT NULL,
  year INT NOT NULL,
  subject_track TEXT NOT NULL,
  batch TEXT,
  min_score INT,
  min_rank INT,
  avg_score INT,
  max_score INT,
  min_score_diff_to_control INT,
  admitted_count INT,
  source_url TEXT,
  source_hash TEXT,
  collected_at TIMESTAMPTZ DEFAULT now(),
  note TEXT
);

CREATE TABLE cutoff_group (
  id BIGSERIAL PRIMARY KEY,
  admission_group_id BIGINT NOT NULL REFERENCES admission_group(id),
  province TEXT NOT NULL,
  year INT NOT NULL,
  subject_track TEXT NOT NULL,
  batch TEXT,
  min_score INT,
  min_rank INT,
  avg_score INT,
  max_score INT
);

CREATE TABLE feature_tag (
  id BIGSERIAL PRIMARY KEY,
  name TEXT NOT NULL UNIQUE
);

CREATE TABLE college_major_tag (
  id BIGSERIAL PRIMARY KEY,
  college_major_id BIGINT NOT NULL REFERENCES college_major(id),
  tag_id BIGINT NOT NULL REFERENCES feature_tag(id)
);

CREATE TABLE data_lineage (
  id BIGSERIAL PRIMARY KEY,
  table_name TEXT NOT NULL,
  row_id BIGINT NOT NULL,
  source_url TEXT,
  snapshot_at TIMESTAMPTZ DEFAULT now(),
  checksum TEXT
);

CREATE INDEX idx_university_name ON university(name);
CREATE INDEX idx_college_university_id ON college(university_id);
CREATE INDEX idx_college_major_college_id ON college_major(college_id);
CREATE INDEX idx_college_major_major_id ON college_major(major_id);
CREATE INDEX idx_scoreline_province ON scoreline_province(province, year, subject_track);
CREATE INDEX idx_admission_group ON admission_group(university_id, province, year);
CREATE INDEX idx_cutoff_lookup ON cutoff(province, year, subject_track, college_major_id);
CREATE INDEX idx_cutoff_group_lookup ON cutoff_group(province, year, subject_track, admission_group_id);
