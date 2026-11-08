create view v_society_has_contact_address as
	select
	shca.society_id ,
	ca.id as contact_addres_id,
	ca.street1,
	ca.street2,
	ca.city ,
	ca.zip_code,
	ca.is_primary,
	dat.id as dict_address_type_id,
	dat.code as dict_address_type_code,
	dat.description as dict_address_type_description,
	dat.display_name as dict_address_type_display_name,
	dict_st.id as state_id,
	dict_st.code as state_code,
	dict_st.display_name as state_display_name,
	dict_ct.id as country_id,
	dict_ct.code as country_code,
	dict_ct.display_name as country_display_name
from
	society_has_contact_address shca
left join contact_address ca on
	shca.contact_address_id = ca.id
left join dict_address_type dat on
	dat.id = ca.dict_address_type_id
left join dict_states dict_st on
		dict_st.id = ca.dict_state_id
left join dict_countries dict_ct on
		dict_ct.id = ca.dict_country_id;

create view v_society_has_contact_email as
select
	shce.society_id,
	ce.id as email_id,
	ce.email as email,
	ce.is_primary,
	det.id as dict_email_type_id,
	det.code as dict_email_type_code,
	det.description as dict_email_type_description,
	det.display_name as dict_email_type_display_name
from
	society_has_contact_email shce
join contact_email ce
on
	shce.contact_email_id = ce.id
join dict_email_type det on
	det.id = ce.dict_email_type_id;

create view v_society_has_contact_phone as
select
	shcp.society_id,
	cp.id as phone_id,
	cp.phone as phone,
	cp.is_primary,
	dpt.id as dict_phone_type_id,
	dpt.code as dict_phone_type_code,
	dpt.description as dict_phone_type_description,
	dpt.display_name as dict_phone_type_display_name
from
	society_has_contact_phone shcp
join contact_phone cp
on
	shcp.contact_phone_id = cp.id
join dict_phone_type dpt on
	dpt.id = cp.dict_phone_type_id ;

create view v_society as
select
	s.*,
	sca.contact_addres_id,
	sca.street1,
	sca.street2,
	sca.city,
	sca.zip_code,
	sca.dict_address_type_id,
	sca.dict_address_type_code,
	sca.dict_address_type_description,
	sca.dict_address_type_display_name,
	sca.state_id,
	sca.state_code,
	sca.state_display_name,
	sca.country_id,
	sca.country_code,
	sca.country_display_name,
	vshcp.phone_id,
	vshcp.phone,
	vshcp.dict_phone_type_id,
	vshcp.dict_phone_type_code,
	vshcp.dict_phone_type_description,
	vshcp.dict_phone_type_display_name,
	vshce.email_id,
	vshce.email,
	vshce.dict_email_type_id,
	vshce.dict_email_type_code,
	vshce.dict_email_type_description,
	vshce.dict_email_type_display_name
from
	society s
left join v_society_has_contact_address sca on
	s.id = sca.society_id
left join v_society_has_contact_email vshce on
	vshce.society_id = s.id
left join v_society_has_contact_phone vshcp on
	vshcp.society_id = s.id ;



CREATE VIEW v_user as
SELECT pr.id                                                               user_role_id
     , p.id                                                                person_id
     , pr.username
     , ce.email
     , cp.phone
     , pr.active
     , p.title
     , p.first_name
     , p.middle_name
     , p.last_name
     , p.suffix
     , p.credentials
     , gender.id                                                           dict_gender_id
     , gender.description                                                  gender_description
     , gender.display_name                                                 gender_display_name
     , gender.code                                                         gender_code
     , education.id                                                        dict_education_level_id
     , education.description                                               education_level_description
     , education.display_name                                              education_level_display_name
     , education.code                                                      education_level_code
     , ethnicity.id                                                        dict_ethnicity_id
     , ethnicity.display_name                                              ethnicity_display_name
     , ethnicity.description                                               ethnicity_description
     , ethnicity.code                                                      ethnicity_code
     , race.id                                                             dict_race_id
     , race.display_name                                                   race_display_name
     , race.description                                                    race_description
     , race.code                                                           race_code
     , marital.id                                                          dict_marital_status_id
     , marital.display_name                                                marital_status_display_name
     , marital.description                                                 marital_status_description
     , marital.code                                                        marital_status_code
     , p.date_of_birth
     , add.street1
     , add.street2
     , add.city
     , dstate.id                                                           dict_state_id
     , dstate.code                                                         dict_state_code
     , dstate.display_name                                                 dict_state_display_name
     , add.zip_code
     , dcountry.id                                                         dict_country_id
     , dcountry.code                                                       dict_country_code
     , dcountry.display_name                                               dict_country_display_name
     , pr.locked

from users pr
         join person p on pr.person_id = p.id
         left join dict_gender gender on gender.id = p.dict_gender_id
         left join dict_education_level education on education.id = p.dict_education_level_id
         left join dict_ethnicity ethnicity on ethnicity.id = p.dict_ethnicity_id
         left join dict_race race on race.id = p.dict_race_id
         left join dict_marital_status marital on marital.id = p.dict_marital_status_id
         left join person_has_contact_address pha on p.id = pha.person_id and (select is_primary
                                                                               from contact_address ca2
                                                                               where ca2.id = pha.contact_address_id) =
                                                                              true
         left join contact_address add on pha.contact_address_id = add.id and add.is_primary = true
         left join dict_states dstate on dstate.id = add.dict_state_id
         left join dict_countries dcountry on dcountry.id = add.dict_country_id
         left join person_has_contact_email phe on phe.person_id = p.id and (select is_primary
                                                                             from contact_email ce2
                                                                             where ce2.id = phe.contact_email_id) = true
         left join contact_email ce on phe.contact_email_id = ce.id and ce.is_primary = true
         left join person_has_contact_phone php on php.person_id = p.id and (select is_primary
                                                                             from contact_phone ca2
                                                                             where ca2.id = php.contact_phone_id) = true
         left join contact_phone cp on php.contact_phone_id = cp.id and cp.is_primary = true;

create view v_user_role_has_contact_address as
select
	ur.id as user_role_id,
	pa.person_id,
	ca.id as contact_addres_id,
	ca.street1,
	ca.street2,
	ca.city ,
	ca.zip_code,
	ca.is_primary,
	dat.id as dict_address_type_id,
	dat.code as dict_address_type_code,
	dat.description as dict_address_type_description,
	dat.display_name as dict_address_type_display_name,
	dict_st.id as state_id,
	dict_st.code as state_code,
	dict_st.display_name as state_display_name,
	dict_ct.id as country_id,
	dict_ct.code as country_code,
	dict_ct.display_name as country_display_name
from
	person_has_contact_address pa
join users ur on
	ur.person_id = pa.person_id
join contact_address ca on
	ca.id = pa.contact_address_id
join dict_address_type dat on
	dat.id = ca.dict_address_type_id
left join dict_states dict_st on
		dict_st.id = ca.dict_state_id
left join dict_countries dict_ct on
		dict_ct.id = ca.dict_country_id;

create view v_user_role_has_contact_email as
select
	ur.id as user_role_id,
	ur.person_id,
	ce.id as email_id,
	ce.email as email,
	ce.is_primary,
	det.id as dict_email_type_id,
	det.code as dict_email_type_code,
	det.description as dict_email_type_description,
	det.display_name as dict_email_type_display_name
from
	users ur
join person_has_contact_email phce on phce.person_id = ur.person_id
join contact_email ce on phce.contact_email_id = ce.id
join dict_email_type det on det.id = ce.dict_email_type_id;

create view v_user_role_has_contact_phone as
select
	ur.id as user_role_id,
	ur.person_id,
	cp.id as phone_id,
	cp.phone as phone,
	cp.is_primary,
	dpt.id as dict_phone_type_id,
	dpt.code as dict_phone_type_code,
	dpt.description as dict_phone_type_description,
	dpt.display_name as dict_phone_type_display_name
from
	users ur
join person_has_contact_phone phcp on phcp.person_id = ur.person_id
join contact_phone cp on phcp.contact_phone_id  = cp.id
join dict_phone_type dpt on dpt.id = cp.dict_phone_type_id ;