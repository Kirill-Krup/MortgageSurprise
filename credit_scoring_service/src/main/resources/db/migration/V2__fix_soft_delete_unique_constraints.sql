-- V2: Replace full-table UNIQUE constraints with partial unique indexes on active rules
-- so that @SoftDelete (is_active = false) does not block recreating rules with the same values.

ALTER TABLE age_rules DROP CONSTRAINT IF EXISTS uq_age_range_per_rule;
CREATE UNIQUE INDEX IF NOT EXISTS uq_age_range_per_rule_active
    ON age_rules (rule_type, min_age, max_age)
    WHERE is_active = true;

ALTER TABLE gender_rules DROP CONSTRAINT IF EXISTS uq_gender_rules_name_per_type;
CREATE UNIQUE INDEX IF NOT EXISTS uq_gender_rules_name_per_type_active
    ON gender_rules (rule_type, name)
    WHERE is_active = true;

ALTER TABLE country_rules DROP CONSTRAINT IF EXISTS uq_country_rules_code_per_type;
CREATE UNIQUE INDEX IF NOT EXISTS uq_country_rules_code_per_type_active
    ON country_rules (rule_type, country_code)
    WHERE is_active = true;

ALTER TABLE city_rules DROP CONSTRAINT IF EXISTS uq_city_rules_name_per_type;
CREATE UNIQUE INDEX IF NOT EXISTS uq_city_rules_name_per_type_active
    ON city_rules (rule_type, city_name)
    WHERE is_active = true;
