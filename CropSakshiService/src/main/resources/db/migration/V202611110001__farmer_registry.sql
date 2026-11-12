-- Step 4 of the deployment walkthrough: the farmer registry.
-- Revenue gives the list of who holds which survey number (pattadar passbook / RoR-1B extract). We store:
--   farmer            the person (phone = OTP login), passbook number, last 4 digits of Aadhaar only
--   farmer_land_link  farmer <-> survey-number parcel, with tenure (owner / joint owner / tenant) and area held
-- New columns are nullable so the generated Slick rows stay source compatible.

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000020', 'CS_TENURE', 'Land tenure', 'భూమి హక్కు రకం', 'dict_tenure');
SELECT cs_add_dictionary('CS_TENURE', 'OWNER', 'Owner (pattadar)', 'పట్టాదారు', 1);
SELECT cs_add_dictionary('CS_TENURE', 'JOINT_OWNER', 'Joint owner', 'ఉమ్మడి పట్టాదారు', 2);
SELECT cs_add_dictionary('CS_TENURE', 'TENANT', 'Tenant (kaulu rythu)', 'కౌలు రైతు', 3);

ALTER TABLE farmer
    ADD COLUMN passbook_number VARCHAR(40),
    ADD COLUMN aadhaar_last4   CHAR(4) CHECK (aadhaar_last4 ~ '^[0-9]{4}$'),
    ADD COLUMN source_reference VARCHAR(200),
    ADD COLUMN updated_at      TIMESTAMPTZ;
CREATE UNIQUE INDEX unq_farmer_passbook ON farmer (upper(passbook_number)) WHERE passbook_number IS NOT NULL;
CREATE INDEX idx_farmer_village ON farmer (village_id);

ALTER TABLE farmer_land_link
    ADD COLUMN dict_tenure_id   UUID REFERENCES dict_tenure (id),
    ADD COLUMN area_held_ha     NUMERIC(10, 4) CHECK (area_held_ha IS NULL OR area_held_ha > 0),
    ADD COLUMN source_reference VARCHAR(200),
    ADD COLUMN updated_at       TIMESTAMPTZ;
ALTER TABLE farmer_land_link
    ADD CONSTRAINT chk_farmer_land_link_share CHECK (share_fraction IS NULL OR (share_fraction > 0 AND share_fraction <= 1));
-- One current link per farmer and parcel; ended links (valid_to set) are kept as history.
CREATE UNIQUE INDEX unq_farmer_land_link_current ON farmer_land_link (farmer_id, parcel_id) WHERE valid_to IS NULL;

SELECT cs_add_dictionary('CS_PERMISSION', code, name, NULL, ord::int)
FROM (VALUES ('CS_VIEW_FARMER', 'View farmers in area', 37),
             ('CS_EDIT_FARMER', 'Import / add / edit farmers', 38)) AS p(code, name, ord);

SELECT cs_grant('CS_SYS_ADMIN', ARRAY ['CS_VIEW_FARMER', 'CS_EDIT_FARMER', 'CS_EDIT_FARMER_LINK']);
SELECT cs_grant('CS_STATE_ADMIN', ARRAY ['CS_VIEW_FARMER', 'CS_EDIT_FARMER', 'CS_EDIT_FARMER_LINK']);
SELECT cs_grant('CS_REVENUE_OFFICER', ARRAY ['CS_VIEW_FARMER', 'CS_EDIT_FARMER']);
SELECT cs_grant('CS_DISTRICT_OFFICER', ARRAY ['CS_VIEW_FARMER']);
SELECT cs_grant('CS_MANDAL_OFFICER', ARRAY ['CS_VIEW_FARMER']);
SELECT cs_grant('CS_FIELD_OFFICER', ARRAY ['CS_VIEW_FARMER']);
