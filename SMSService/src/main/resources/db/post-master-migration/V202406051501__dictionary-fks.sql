-- person
ALTER TABLE person
    ADD CONSTRAINT fk_person_dict_gender FOREIGN KEY (dict_gender_id) REFERENCES dict_gender (id);

-- contact_address

ALTER TABLE contact_address
    ADD CONSTRAINT fk_contact_address_dict_address_type FOREIGN KEY (dict_address_type_id) REFERENCES dict_address_type (id);

ALTER TABLE contact_address
    ADD CONSTRAINT fk_contact_address_dict_state FOREIGN KEY (dict_state_id) REFERENCES dict_states (id);

ALTER TABLE contact_address
    ADD CONSTRAINT fk_contact_address_dict_country FOREIGN KEY (dict_country_id) REFERENCES dict_countries (id);

-- contact_phone

ALTER TABLE contact_phone
    ADD CONSTRAINT fk_contact_phone_dict_phone_type FOREIGN KEY (dict_phone_type_id) REFERENCES dict_phone_type (id);

-- contact_email

ALTER TABLE contact_email
    ADD CONSTRAINT fk_contact_email_dict_email_type FOREIGN KEY (dict_email_type_id) REFERENCES dict_email_type (id);
