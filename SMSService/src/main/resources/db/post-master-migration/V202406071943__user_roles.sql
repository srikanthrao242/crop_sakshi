INSERT INTO person (id, title, first_name, last_name, middle_name, date_of_birth, credentials, dict_gender_id, suffix, dict_education_level_id, person_image, dict_ethnicity_id, dict_race_id, dict_marital_status_id) VALUES ('57c5a5e8-ec40-463d-9391-58274650c8c8', NULL, 'Srikanth', 'Joshi', '', NULL, 'test', NULL, '', NULL, NULL, NULL, NULL, NULL);
INSERT INTO person (id, title, first_name, last_name, middle_name, date_of_birth, credentials, dict_gender_id, suffix, dict_education_level_id, person_image, dict_ethnicity_id, dict_race_id, dict_marital_status_id) VALUES ('f6eb45ff-4626-49fa-b185-234ecabb3bc0', NULL, 'admin', 'user', NULL, NULL, 'MD', NULL, NULL, NULL, null, NULL, null, Null);


INSERT INTO public.users (id, person_id, username, secure, active, hash, locked) VALUES ('794e6853-e9ef-4e63-80e5-29e33bc5afd7', 'f6eb45ff-4626-49fa-b185-234ecabb3bc0', 'admin', 'N7d0njdIXEORd7L1wP+eCGJY7NiX4sde5CUP8YLPE7Y=', 'True',  NULL,  'False');
INSERT INTO public.users (id, person_id, username, secure, active, hash, locked) VALUES ('971f7c85-7706-497c-a63f-c0a5eeb39a1e', '57c5a5e8-ec40-463d-9391-58274650c8c8', 'sjoshi', 'N7d0njdIXEORd7L1wP+eCGJY7NiX4sde5CUP8YLPE7Y=', 'True', NULL, 'False');


INSERT INTO public.contact_email
(id, dict_email_type_id, email, is_primary)
VALUES('1fe0e648-2dd6-4d29-89e0-72b5d2a2114e'::uuid, 'ddedc22a-7181-43cd-8893-c0cbeac9b578'::uuid, 'srikanthrao242@gmail.com', true);

INSERT INTO public.contact_phone
(id, dict_phone_type_id, phone, is_primary)
VALUES('c0d51c1d-115a-4b08-bfdc-317645a1398c'::uuid, '8dd32449-29c4-4603-9c57-0bea636ec752'::uuid, '9676762142', true);

INSERT INTO public.society
(id, title, date_of_registration, active)
VALUES('3bb22867-c723-455e-8625-be258ed33684'::uuid, 'Sri guru Raghavendra residency ', now(), true);

INSERT into public.society_has_users
(society_id, user_role_id, created_date)
VALUES('3bb22867-c723-455e-8625-be258ed33684'::uuid, '794e6853-e9ef-4e63-80e5-29e33bc5afd7':: uuid, now());

INSERT into public.society_has_users
(society_id, user_role_id, created_date)
VALUES('3bb22867-c723-455e-8625-be258ed33684'::uuid, '971f7c85-7706-497c-a63f-c0a5eeb39a1e':: uuid, now());