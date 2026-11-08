create view v_user_role_permissions as
select u.id            user_role_id,
       pg.id           permission_group_id,
       pg.code         permission_group_code,
       pg.display_name permission_group_display_name,
       p.id            permission_id,
       p.code          permission_code,
       p.display_name  permission_display_name
from user_role u
         join dict_permission_group pg on u.dict_permission_group_id = pg.id
         join permission_group_has_permission pghp on pg.id = pghp.dict_permission_group_id
         join dict_permission p on pghp.dict_permission_id = p.id;

create view v_expenses as
select
	exp.*,
	exp_cat_type.code as dict_expenses_category_type_code,
	exp_cat_type.description as dict_expenses_category_type_description,
	exp_cat_type.display_name as dict_expenses_category_type_display_name,
	exp_type.code as dict_expenses_type_code,
	exp_type.description as dict_expenses_type_description,
	exp_type.display_name as dict_expenses_type_display_name,
	app_to.code as applies_to_code,
	app_to.description as applies_to_description,
	app_to.display_name as applies_to_display_name,
	h.number as house_number,
	b.name as block_name,
	date_part('month', exp.spend_date) as month,
	date_part('year', exp.spend_date) as year
from
	expenses exp
join dict_expenses_category_types exp_cat_type on
	exp_cat_type.id = exp.expenses_category
join dict_expenses_types exp_type on
	exp_type.id = exp.expenses_type
join dict_applies_to_types app_to on
	app_to.id = exp.applies_to
left join house h on
    h.id = exp.house_id
left join blocks b on
    b.id = exp.block_id;


create view v_house as
select
	h.*,
	f.number as floor_number,
	dau.display_name as dict_area_units_display_name,
	b.name as block_name,
	ur.username as occupied_by_user,
	ur2.username as owner_user
from
	house h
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

create view v_subscriptions as
select
	sub.*,
	exp_cat_type.code as dict_subscription_category_type_code,
	exp_cat_type.description as dict_subscription_category_type_description,
	exp_cat_type.display_name as dict_subscription_category_type_display_name,
	exp_type.code as dict_subscription_type_code,
	exp_type.description as dict_subscription_type_description,
	exp_type.display_name as dict_subscription_type_display_name,
	date_part('month', sub.valid_start) as start_month,
	date_part('year', sub.valid_start) as start_year,
	date_part('month', sub.valid_end) as end_month,
	date_part('year', sub.valid_end) as end_year
from
	subscriptions sub
join dict_expenses_category_types exp_cat_type on
	exp_cat_type.id = sub.subscription_category
join dict_expenses_types exp_type on
	exp_type.id = sub.subscription_type;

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

create view v_block_has_subscriptions as
select
	vs.*,
	hhs.block_id
from
	v_subscriptions vs
join block_has_subscriptions hhs on
	vs.id = hhs.subscriptions_id;

create view v_billing as
select
	*
from
	(
	select
		b.*,
		row_number() over (partition by b.house_id,
		b."month" ,
		b."year"
	order by
		b.date_time desc) as rn
	from
		billing b
	order by
		b.date_time desc) billing
where
	billing.rn = 1;

create view v_last_billing as
select
	billing.*,
	bs.remaining_payment,
	bs.total_received_payment,
	bs.last_received_payment
from
	(
	select
		b.*,
		row_number() over (partition by b.house_id,
		b."month" ,
		b."year"
	order by
		b.date_time desc) as rn
	from
		billing b
	order by
		b.date_time desc) billing
	join billing_status bs
	on billing.id = bs.billing_id
where
	billing.rn = 1;

create view v_water_readings as
WITH LatestWaterReadingSettings AS (
    SELECT
        block_id,
        cost_per_ml,
        month,
        year,
        house_id,
        updated_at,
        ROW_NUMBER() OVER (PARTITION BY block_id, month, year, house_id ORDER BY updated_at DESC) AS rn
    FROM
        water_readings_settings
)
SELECT DISTINCT
    wr1.id,
    h.number,
    wr1.house_id,
    h.block_id,
    COALESCE(wr2.cost_per_ml, 0) AS cost_per_ml,
    COALESCE(lwrs.cost_per_ml, 0) AS global_cost_per_ml,
    wr1.month,
    wr1.year,
    wr1.create_at,
    wr1.updated_at,
    wr1.override_reading is not null as is_override,
    COALESCE(wr1.override_reading, wr1.reading) AS reading,
    COALESCE(wr2.override_reading, wr2.reading, 0) AS previous_reading,
    (COALESCE(wr1.override_reading, wr1.reading) - COALESCE(wr2.override_reading, wr2.reading, 0)) AS consumption,
    ((COALESCE(wr1.override_reading, wr1.reading) - COALESCE(wr2.override_reading, wr2.reading, 0)) * COALESCE(wr2.cost_per_ml, lwrs.cost_per_ml, 0)) AS water_bill
FROM
    water_readings wr1
JOIN house h ON h.id = wr1.house_id
JOIN blocks b ON b.id = h.block_id
LEFT JOIN water_readings wr2 ON wr1.house_id = wr2.house_id
    AND (
        -- If the current month is January, match the previous reading to December of the previous year
        (wr1.month = 1 AND wr2.month = 12 AND wr1.year = wr2.year + 1)
        OR
        -- Otherwise, match the previous reading from the same year, one month earlier
        (wr1.month > 1 AND wr1.month = wr2.month + 1 AND wr1.year = wr2.year)
    )
LEFT JOIN LatestWaterReadingSettings lwrs ON lwrs.block_id = h.block_id AND lwrs.month = wr1.month AND lwrs.year = wr1.year AND lwrs.rn = 1
ORDER BY
    h.number,   -- Order by house number
    wr1.year,   -- First by year
    wr1.month;  -- Then by month within each year;


create view v_monthly_subscriptions as
select
	h.id house_id,
	sum(s.amount) monthly_sum
from
	house_has_subscriptions hhs
join house h on
	h.id = hhs.house_id
join subscriptions s on
	s.id = hhs.subscriptions_id
join dict_expenses_types det on
	det.id = s.subscription_type
	and det.code = 'MONTHLY'
where
	s.active = true
	and s.valid_start <= now()
	and s.valid_end >= now()
group by
	h.id;

create view v_user_tasks as
select
	ta.id,
	ut.id as task_id,
	ta.user_id,
	ta.start_date,
	ta.end_date,
	dws.id as dict_work_status_id,
	dws.display_name as dict_work_status_display_name,
	dws.description as dict_work_status_description,
	ta.approved_by,
	ta.active,
	ta.created_at,
	ut.display_name,
	ut.description,
	dwd.id as work_type_id,
	dwd.display_name as work_type_display_name,
	dwd.description as work_type_description,
	dwt.id as work_duration_id,
	dwt.display_name as work_duration_display_name,
	dwt.description as work_duration_description,
	ur.id as assigned_user_id,
	ur.username as assigned_user,
	ur2.id as approver_user_id,
	ur2.username as approver_user,
	dwa.id as work_approval_status_id,
	dwa.display_name as work_approval_status_display_name,
	dwa.description as work_approval_status_description,
	tt.id as task_tracking_id,
	ut.block_id
from
	user_task ut
left join task_assignment ta on
	ta.task_id = ut.id
left join dict_work_types dwt on
	dwt.id = ut.type_of_work
left join dict_work_duration dwd on
	dwd.id = ut.dict_work_duration
left join user_role ur on
	ur.id = ta.user_id
left join user_role ur2 on
	ur2.id = ta.approved_by
left join task_tracking tt
	on tt.task_assignment_id = ta.id
left join dict_work_approval_status dwa
	on dwa.id = tt.dict_work_approval_status_id
left join dict_work_status dws
	on dws.id = ta.dict_work_status_id;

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