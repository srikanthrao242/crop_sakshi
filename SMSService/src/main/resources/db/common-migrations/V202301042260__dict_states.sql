INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('ce9da36d-efda-4791-8900-190a3e8d542c', 'WM_STATES', 'State', 'State', true, 'dict_states');

create table dict_states
(
    id UUID primary key,
    CONSTRAINT dictionary_type_dict_states CHECK (dictionary_type_id = 'ce9da36d-efda-4791-8900-190a3e8d542c')
)
    INHERITS (dictionary);

INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('521de7f8-8176-4c0f-b213-26bc3c1c1126', 'AP', 'Andhra Pradesh ', 'Andhra Pradesh ', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('65d78349-81ac-4e98-a7f8-08cbdf1c0221', 'AR', 'Arunachal Pradesh ', 'Arunachal Pradesh ', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('c3c56add-2cbe-435b-84c5-f58951d6476b', 'AS', 'Assam', 'Assam', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('6c6007bb-2e58-4d1f-97fb-7c1dee10e88f', 'BR', 'Bihar', 'Bihar', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('335c3503-fb33-423a-b5cc-386a8fa7f9b1', 'CG', 'Chhattisgarh', 'Chhattisgarh', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('33320ea0-ed7b-40cf-b186-2109793697de', 'GA', 'Goa', 'Goa', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('05d94311-f1e9-4f66-a8c6-e480c9cca614', 'GJ', 'Gujarat', 'Gujarat', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('6d689a62-21d7-40bc-997e-2bd296633092', 'HR', 'Haryana', 'Haryana', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('855662f4-21b7-4e48-89c0-9d92133b8076', 'HP', 'Himachal Pradesh', 'Himachal Pradesh', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('3ca26397-2939-42e7-821f-aeb4e328185e', 'JK', 'Jammu and Kashmir', 'Jammu and Kashmir', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('4994a557-5a2e-4c60-863d-e8292398a644', 'JH', 'Jharkhand', 'Jharkhand', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('e04bca52-feac-47cf-91a8-8a3393f19595', 'KA', 'Karnataka', 'Karnataka', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('0dad3167-960a-4a49-a061-ad259d589676', 'KL', 'Kerala', 'Kerala', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('50291e71-ebac-4b13-83fb-3ad823f2d6e5', 'MP', 'Madhya Pradesh', 'Madhya Pradesh', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('7b7264d8-0460-48ab-920e-3bdd8e8eb974', 'MH', 'Maharashtra', 'Maharashtra', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('96717b5d-72b5-43c0-ad51-eb94e869d565', 'MN', 'Manipur', 'Manipur', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('bd7890a3-6b10-4a0f-9bbb-30644c45d479', 'ML', 'Meghalaya', 'Meghalaya', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('e206422c-b329-4537-970d-33e1030b059d', 'MZ', 'Mizoram', 'Mizoram', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('47d47990-2ae6-45ef-94f0-9fdc404bda64', 'NL', 'Nagaland', 'Nagaland', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('389dcb9d-76bd-4cf2-8884-4446b6881c45', 'OR', 'Orissa', 'Orissa', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('596412dc-21dc-4fcb-8a81-3f672fdb3b2a', 'PB', 'Punjab', 'Punjab', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('22283023-eabd-42ab-9e1e-41bb9b041f90', 'RJ', 'Rajasthan', 'Rajasthan', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('80bc12e7-1fe1-4021-bebf-6ba379849828', 'SK', 'Sikkim', 'Sikkim', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('a1d4a334-e11d-4a98-9a17-0c26a27b12dc', 'TN', 'Tamil Nadu', 'Tamil Nadu', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('1ca81aa3-2ff7-4eed-a8e7-7787c7ef91f9', 'TS', 'Telangana', 'Telangana', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('6b6d5e21-5fa3-4ce9-a035-2581a042f268', 'TR', 'Tripura ', 'Tripura ', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('f5020d57-c134-4d2d-928b-6cdfd1329d59', 'UK', 'Uttarakhand', 'Uttarakhand', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('22e7deae-d2ab-4e90-a22a-c43ba686b9b3', 'UP', 'Uttar Pradesh ', 'Uttar Pradesh ', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('d887ac50-cbb6-4bd3-8143-7db778dc58dd', 'WB', 'West Bengal ', 'West Bengal ', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('6d0eed3c-9f92-4154-8c1c-b41edf58efdb', 'TR', 'Tripura', 'Tripura', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('97d6f9e5-4db9-4788-802b-b611798482e4', 'AN', 'Andaman and Nicobar Islands', 'Andaman and Nicobar Islands', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('1ae140be-34b6-4de2-a77a-5c0f87a97b30', 'CH', 'Chandigarh', 'Chandigarh', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('33a4a684-7651-4db2-be3c-0932881fb780', 'DH', 'Dadra and Nagar Haveli ', 'Dadra and Nagar Haveli ', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('af088a86-4520-4fe5-af40-3b166988ea27', 'DD', 'Daman and Diu', 'Daman and Diu', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('71bda7ee-a279-4172-8cf8-cd1fb5f75b19', 'DL', 'Delhi', 'Delhi', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('6c312099-7078-4943-8b54-bbd5ff4546c1', 'LD', 'Lakshadweep ', 'LouiLakshadweepsiana ', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');
INSERT INTO public.dict_states (id, code, description, display_name, dictionary_type_id, active) VALUES ('095cd9ef-d6d0-4ea6-a9b8-1b7e0e487032', 'PY', 'Pondicherry', 'Pondicherry', 'ce9da36d-efda-4791-8900-190a3e8d542c', 'True');