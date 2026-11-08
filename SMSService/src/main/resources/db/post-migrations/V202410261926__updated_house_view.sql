drop view if exists v_house_has_subscriptions;
drop view if exists v_house_maintenance;
drop view if exists v_house;


create view v_house as
select
	h.*,
	f.number as floor_number,
	dau.display_name as dict_area_units_display_name,
	b.name as block_name,
	ur.username as occupied_by_user,
	ur2.username as owner_user,
	dhs.display_name as dict_house_status_display_name,
	dhs.description as dict_house_status_description,
	dhs.code as dict_house_status_code
from
	house h
join dict_house_status dhs on dhs.id = h.dict_house_status_id
left join floors f on
	h.floor = f.id
	and h.block_id = f.block_id
left join dict_area_units dau on
	dau.id = h.area_units
left join blocks b on
	b.id = h.block_id
left join user_role ur on
	ur.id = h.occupied_by
left join user_role ur2 on
	ur2.id = h.owner_id ;

create view v_house_has_subscriptions as
select
	vs.*,
	vh.id as house_id,
	vh.number as house_number
from
	v_subscriptions vs
join house_has_subscriptions hhs on
	vs.id = hhs.subscriptions_id
join v_house vh on
	vh.id = hhs.house_id;


create view v_house_maintenance as
select hm.id,
h.block_id as block_id,
h.id as house_id,
hm.month,
hm.year,
hm.dict_area_unit_id,
dau.display_name as h_m_area_units_display_name,
h.area_units,
h.dict_area_units_display_name,
h.area,
COALESCE (hm.cost, 1)  cost,
hm.created_at,
hm.updated_at,
(CASE
  WHEN h.dict_area_units_display_name = 'Sq Feet' and dau.code = 'SQ_FEET' THEN (COALESCE (hm.cost, 1) * coalesce(cast(h.area as double precision), 0))
  WHEN h.dict_area_units_display_name = 'Sq Yard' and dau.code = 'SQ_YARDS' THEN (COALESCE (hm.cost, 1) * coalesce(cast(h.area as double precision), 0))
  WHEN h.dict_area_units_display_name = 'Sq Yard' and dau.code = 'SQ_FEET' THEN (COALESCE (hm.cost, 1) * coalesce(cast(h.area as double precision), 0) * 9)
  WHEN h.dict_area_units_display_name = 'Sq Feet' and dau.code = 'SQ_YARDS' THEN (COALESCE (hm.cost, 1) * coalesce(cast(h.area as double precision), 0) / 9)
  else 0
end) as total_cost
from house_maintenance_settings hm
join blocks b on b.id = hm.block_id
join v_house h on h.block_id = b.id
join dict_area_units dau on dau.id = hm.dict_area_unit_id;

