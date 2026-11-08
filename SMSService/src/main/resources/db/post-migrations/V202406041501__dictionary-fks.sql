-- route_has_permission
ALTER TABLE route_has_permission
    ADD CONSTRAINT fk_route_has_permission_dict_permission FOREIGN KEY (dict_permission_id) REFERENCES dict_permission (id);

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

-- permission_group_has_permission

ALTER TABLE permission_group_has_permission
    ADD CONSTRAINT fk_permission_group_has_permission_dict_permission_group FOREIGN KEY (dict_permission_group_id) REFERENCES dict_permission_group (id);

ALTER TABLE permission_group_has_permission
    ADD CONSTRAINT fk_permission_group_has_permission_dict_permission FOREIGN KEY (dict_permission_id) REFERENCES dict_permission (id);

ALTER TABLE house
    ADD CONSTRAINT fk_house_has_house_group FOREIGN KEY (house_group) REFERENCES dict_house_group_types (id);