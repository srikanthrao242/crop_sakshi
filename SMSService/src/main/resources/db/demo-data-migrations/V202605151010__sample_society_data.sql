DO $$
DECLARE
    admin_user_id CONSTANT UUID := '794e6853-e9ef-4e63-80e5-29e33bc5afd7';
    resident_user_id CONSTANT UUID := '971f7c85-7706-497c-a63f-c0a5eeb39a1e';

    demo_block_id CONSTANT UUID := '11111111-1111-4111-8111-111111111111';
    ground_floor_id CONSTANT UUID := '22222222-2222-4222-8222-222222222221';
    first_floor_id CONSTANT UUID := '22222222-2222-4222-8222-222222222222';

    house_101_id CONSTANT UUID := '33333333-3333-4333-8333-333333333101';
    house_102_id CONSTANT UUID := '33333333-3333-4333-8333-333333333102';
    house_201_id CONSTANT UUID := '33333333-3333-4333-8333-333333333201';
    house_202_id CONSTANT UUID := '33333333-3333-4333-8333-333333333202';

    block_subscription_security_id CONSTANT UUID := '44444444-4444-4444-8444-444444444401';
    block_subscription_lift_id CONSTANT UUID := '44444444-4444-4444-8444-444444444402';
    house_subscription_fund_id CONSTANT UUID := '44444444-4444-4444-8444-444444444403';

    society_event_expense_id CONSTANT UUID := '55555555-5555-4555-8555-555555555501';
    block_electricity_expense_id CONSTANT UUID := '55555555-5555-4555-8555-555555555502';
    block_cleaning_expense_id CONSTANT UUID := '55555555-5555-4555-8555-555555555503';
    house_101_expense_id CONSTANT UUID := '55555555-5555-4555-8555-555555555504';
    house_201_expense_id CONSTANT UUID := '55555555-5555-4555-8555-555555555505';

    water_settings_id CONSTANT UUID := '66666666-6666-4666-8666-666666666600';
    maintenance_settings_id CONSTANT UUID := '66666666-6666-4666-8666-666666666601';
    water_prev_101_id CONSTANT UUID := '66666666-6666-4666-8666-666666666101';
    water_curr_101_id CONSTANT UUID := '66666666-6666-4666-8666-666666666102';
    water_prev_102_id CONSTANT UUID := '66666666-6666-4666-8666-666666666103';
    water_curr_102_id CONSTANT UUID := '66666666-6666-4666-8666-666666666104';
    water_prev_201_id CONSTANT UUID := '66666666-6666-4666-8666-666666666105';
    water_curr_201_id CONSTANT UUID := '66666666-6666-4666-8666-666666666106';
    water_prev_202_id CONSTANT UUID := '66666666-6666-4666-8666-666666666107';
    water_curr_202_id CONSTANT UUID := '66666666-6666-4666-8666-666666666108';

    billing_prev_101_id CONSTANT UUID := '77777777-7777-4777-8777-777777777101';
    billing_prev_102_id CONSTANT UUID := '77777777-7777-4777-8777-777777777102';
    billing_prev_201_id CONSTANT UUID := '77777777-7777-4777-8777-777777777103';
    billing_prev_202_id CONSTANT UUID := '77777777-7777-4777-8777-777777777104';
    billing_curr_101_id CONSTANT UUID := '77777777-7777-4777-8777-777777777201';
    billing_curr_102_id CONSTANT UUID := '77777777-7777-4777-8777-777777777202';
    billing_curr_201_id CONSTANT UUID := '77777777-7777-4777-8777-777777777203';
    billing_curr_202_id CONSTANT UUID := '77777777-7777-4777-8777-777777777204';

    billing_status_prev_101_id CONSTANT UUID := '88888888-8888-4888-8888-888888888101';
    billing_status_prev_102_id CONSTANT UUID := '88888888-8888-4888-8888-888888888102';
    billing_status_prev_201_id CONSTANT UUID := '88888888-8888-4888-8888-888888888103';
    billing_status_prev_202_id CONSTANT UUID := '88888888-8888-4888-8888-888888888104';
    billing_status_curr_101_id CONSTANT UUID := '88888888-8888-4888-8888-888888888201';
    billing_status_curr_102_id CONSTANT UUID := '88888888-8888-4888-8888-888888888202';
    billing_status_curr_201_id CONSTANT UUID := '88888888-8888-4888-8888-888888888203';
    billing_status_curr_202_id CONSTANT UUID := '88888888-8888-4888-8888-888888888204';

    tx_prev_101_id CONSTANT UUID := '99999999-9999-4999-8999-999999999101';
    tx_prev_102_id CONSTANT UUID := '99999999-9999-4999-8999-999999999102';
    tx_prev_201_id CONSTANT UUID := '99999999-9999-4999-8999-999999999103';
    tx_prev_202_id CONSTANT UUID := '99999999-9999-4999-8999-999999999104';
    tx_curr_101_id CONSTANT UUID := '99999999-9999-4999-8999-999999999201';
    tx_curr_201_id CONSTANT UUID := '99999999-9999-4999-8999-999999999202';

    previous_invoice_id CONSTANT UUID := 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa1';
    current_invoice_id CONSTANT UUID := 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaa2';

    sweep_task_id CONSTANT UUID := 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbb001';
    garden_task_id CONSTANT UUID := 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbb002';
    sweep_assignment_id CONSTANT UUID := 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbb101';
    garden_assignment_id CONSTANT UUID := 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbb102';
    sweep_tracking_id CONSTANT UUID := 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbb201';

    board_meeting_id CONSTANT UUID := 'cccccccc-cccc-4ccc-8ccc-cccccccccc01';
    organizer_participant_id CONSTANT UUID := 'cccccccc-cccc-4ccc-8ccc-cccccccccc11';
    attendee_participant_id CONSTANT UUID := 'cccccccc-cccc-4ccc-8ccc-cccccccccc12';
    proposal_id CONSTANT UUID := 'dddddddd-dddd-4ddd-8ddd-dddddddddd01';
    proposal_comment_id CONSTANT UUID := 'dddddddd-dddd-4ddd-8ddd-dddddddddd11';
    proposal_rating_admin_id CONSTANT UUID := 'dddddddd-dddd-4ddd-8ddd-dddddddddd21';
    proposal_rating_resident_id CONSTANT UUID := 'dddddddd-dddd-4ddd-8ddd-dddddddddd22';

    document_file_id CONSTANT UUID := 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee01';
    document_chunk_id CONSTANT UUID := 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee11';
    document_owner_permission_id CONSTANT UUID := 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee21';
    document_resident_permission_id CONSTANT UUID := 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeee22';

    parking_house_101_id CONSTANT UUID := 'ffffffff-ffff-4fff-8fff-fffffffff101';
    parking_house_102_id CONSTANT UUID := 'ffffffff-ffff-4fff-8fff-fffffffff102';
    block_parking_car_id CONSTANT UUID := 'ffffffff-ffff-4fff-8fff-fffffffff201';
    block_parking_bike_id CONSTANT UUID := 'ffffffff-ffff-4fff-8fff-fffffffff202';
    geofence_id CONSTANT UUID := 'ffffffff-ffff-4fff-8fff-fffffffff301';
    society_bank_id CONSTANT UUID := 'ffffffff-ffff-4fff-8fff-fffffffff401';
    fund_account_row_id CONSTANT UUID := 'ffffffff-ffff-4fff-8fff-fffffffff402';

    rental_current_id CONSTANT UUID := '12121212-1212-4212-8212-121212121201';
    rental_vacant_id CONSTANT UUID := '12121212-1212-4212-8212-121212121202';
    sale_listing_id CONSTANT UUID := '12121212-1212-4212-8212-121212121203';
    owner_history_101_id CONSTANT UUID := '12121212-1212-4212-8212-121212121301';
    owner_history_102_id CONSTANT UUID := '12121212-1212-4212-8212-121212121302';
    owner_history_201_id CONSTANT UUID := '12121212-1212-4212-8212-121212121303';
    owner_history_202_id CONSTANT UUID := '12121212-1212-4212-8212-121212121304';

    notification_admin_id CONSTANT UUID := '13131313-1313-4313-8313-131313131301';
    notification_resident_id CONSTANT UUID := '13131313-1313-4313-8313-131313131302';
    event_notification_id CONSTANT UUID := '13131313-1313-4313-8313-131313131401';
    group_message_id CONSTANT UUID := '14141414-1414-4414-8414-141414141401';
    direct_message_id CONSTANT UUID := '14141414-1414-4414-8414-141414141402';
    chat_attachment_id CONSTANT UUID := '14141414-1414-4414-8414-141414141403';

    current_month INT := EXTRACT(MONTH FROM CURRENT_DATE)::INT;
    current_year INT := EXTRACT(YEAR FROM CURRENT_DATE)::INT;
    previous_date DATE := (CURRENT_DATE - INTERVAL '1 month')::DATE;
    previous_month INT := EXTRACT(MONTH FROM previous_date)::INT;
    previous_year INT := EXTRACT(YEAR FROM previous_date)::INT;

    current_bill_time TIMESTAMP := date_trunc('month', CURRENT_TIMESTAMP) + INTERVAL '5 days';
    previous_bill_time TIMESTAMP := date_trunc('month', CURRENT_TIMESTAMP) - INTERVAL '1 month' + INTERVAL '5 days';
    meeting_start TIMESTAMP := date_trunc('day', CURRENT_TIMESTAMP) + INTERVAL '7 days' + INTERVAL '18 hours';
    meeting_end TIMESTAMP := date_trunc('day', CURRENT_TIMESTAMP) + INTERVAL '7 days' + INTERVAL '20 hours';

    sq_feet_id UUID;
    house_group_mid_id UUID;
    house_group_large_id UUID;
    house_status_owner_id UUID;
    house_status_tenant_id UUID;
    house_status_rent_id UUID;
    house_status_sale_id UUID;
    monthly_type_id UUID;
    one_time_type_id UUID;
    maintenance_category_id UUID;
    watchmen_category_id UUID;
    lift_category_id UUID;
    electricity_category_id UUID;
    cleaning_category_id UUID;
    plumbing_category_id UUID;
    event_category_id UUID;
    block_applies_to_id UUID;
    house_applies_to_id UUID;
    society_applies_to_id UUID;
    car_parking_type_id UUID;
    bike_parking_type_id UUID;
    parking_owner_status_id UUID;
    parking_tenant_status_id UUID;
    work_sweep_id UUID;
    work_gardening_id UUID;
    work_daily_id UUID;
    work_monthly_id UUID;
    work_pending_id UUID;
    work_working_id UUID;
    work_completed_id UUID;
    work_approved_id UUID;
    meeting_video_type_id UUID;
    organizer_role_id UUID;
    attendee_role_id UUID;
    join_confirmed_id UUID;
    join_pending_id UUID;
    doc_completed_status_id UUID;
BEGIN
    SELECT id INTO sq_feet_id FROM dict_area_units WHERE code = 'SQ_FEET';
    SELECT id INTO house_group_mid_id FROM dict_house_group_types WHERE code = '501_TO_1000';
    SELECT id INTO house_group_large_id FROM dict_house_group_types WHERE code = '1001_TO_1500';
    SELECT id INTO house_status_owner_id FROM dict_house_status WHERE code = 'OCCUPIED_BY_OWNER';
    SELECT id INTO house_status_tenant_id FROM dict_house_status WHERE code = 'OCCUPIED_BY_TENANT';
    SELECT id INTO house_status_rent_id FROM dict_house_status WHERE code = 'VACANT_FOR_RENT';
    SELECT id INTO house_status_sale_id FROM dict_house_status WHERE code = 'VACANT_FOR_SALE';

    SELECT id INTO monthly_type_id FROM dict_expenses_types WHERE code = 'MONTHLY';
    SELECT id INTO one_time_type_id FROM dict_expenses_types WHERE code = 'ONE_TIME';
    SELECT id INTO maintenance_category_id FROM dict_expenses_category_types WHERE code = 'MAINTENANCE';
    SELECT id INTO watchmen_category_id FROM dict_expenses_category_types WHERE code = 'WATCHMEN';
    SELECT id INTO lift_category_id FROM dict_expenses_category_types WHERE code = 'LIFT';
    SELECT id INTO electricity_category_id FROM dict_expenses_category_types WHERE code = 'ELECTRICITY';
    SELECT id INTO cleaning_category_id FROM dict_expenses_category_types WHERE code = 'CLEANING';
    SELECT id INTO plumbing_category_id FROM dict_expenses_category_types WHERE code = 'PLUMBING';
    SELECT id INTO event_category_id FROM dict_expenses_category_types WHERE code = 'EVENT';

    SELECT id INTO block_applies_to_id FROM dict_applies_to_types WHERE code = 'BLOCK';
    SELECT id INTO house_applies_to_id FROM dict_applies_to_types WHERE code = 'HOUSE';
    SELECT id INTO society_applies_to_id FROM dict_applies_to_types WHERE code = 'SOCIETY';

    SELECT id INTO car_parking_type_id FROM dict_parking_types WHERE code = 'CAR';
    SELECT id INTO bike_parking_type_id FROM dict_parking_types WHERE code = 'BIKE';
    SELECT id INTO parking_owner_status_id FROM dict_parking_status WHERE code = 'OCCUPIED_BY_OWNER';
    SELECT id INTO parking_tenant_status_id FROM dict_parking_status WHERE code = 'OCCUPIED_BY_TENANT';

    SELECT id INTO work_sweep_id FROM dict_work_types WHERE code = 'WM_WORK_SWEEP';
    SELECT id INTO work_gardening_id FROM dict_work_types WHERE code = 'WM_WORK_GARDENING';
    SELECT id INTO work_daily_id FROM dict_work_duration WHERE code = 'WM_WORK_DAILY';
    SELECT id INTO work_monthly_id FROM dict_work_duration WHERE code = 'WM_WORK_MONTHLY';
    SELECT id INTO work_pending_id FROM dict_work_status WHERE code = 'WM_WORK_PENDING';
    SELECT id INTO work_working_id FROM dict_work_status WHERE code = 'WM_WORK_WORKING';
    SELECT id INTO work_completed_id FROM dict_work_status WHERE code = 'WM_WORK_COMPLETED';
    SELECT id INTO work_approved_id FROM dict_work_approval_status WHERE code = 'WM_WORK_APPROVED';

    SELECT id INTO meeting_video_type_id FROM dict_meeting_type WHERE code = 'WM_VIDEO';
    SELECT id INTO organizer_role_id FROM dict_meeting_participant_role WHERE code = 'WM_ORGANIZER';
    SELECT id INTO attendee_role_id FROM dict_meeting_participant_role WHERE code = 'WM_ATTENDEE';
    SELECT id INTO join_confirmed_id FROM dict_participant_join_status WHERE code = 'WM_CONFIRMED';
    SELECT id INTO join_pending_id FROM dict_participant_join_status WHERE code = 'WM_PENDING';
    SELECT id INTO doc_completed_status_id FROM dict_document_status_type WHERE code = 'WM_DOC_COMPLETED';

    INSERT INTO blocks (id, name, number_of_houses, number_of_floors, area, area_units, active, created_date)
    VALUES (
        demo_block_id,
        'Block A',
        4,
        2,
        '2400',
        sq_feet_id,
        true,
        NOW()
    );

    INSERT INTO floors (id, number, block_id, active, created_date)
    VALUES
        (ground_floor_id, 1, demo_block_id, true, NOW()),
        (first_floor_id, 2, demo_block_id, true, NOW());

    INSERT INTO house (
        id,
        name,
        number,
        house_group,
        floor,
        area,
        area_units,
        block_id,
        occupied_by,
        owner_id,
        active,
        created_date,
        dict_house_status_id
    )
    VALUES
        (
            house_101_id,
            'A-101 Owner Residence',
            101,
            house_group_mid_id,
            ground_floor_id,
            '900',
            sq_feet_id,
            demo_block_id,
            admin_user_id,
            admin_user_id,
            true,
            NOW(),
            house_status_owner_id
        ),
        (
            house_102_id,
            'A-102 Rental Flat',
            102,
            house_group_large_id,
            ground_floor_id,
            '1100',
            sq_feet_id,
            demo_block_id,
            resident_user_id,
            admin_user_id,
            true,
            NOW(),
            house_status_tenant_id
        ),
        (
            house_201_id,
            'A-201 Vacant For Rent',
            201,
            house_group_large_id,
            first_floor_id,
            '1300',
            sq_feet_id,
            demo_block_id,
            NULL,
            resident_user_id,
            true,
            NOW(),
            house_status_rent_id
        ),
        (
            house_202_id,
            'A-202 Vacant For Sale',
            202,
            house_group_large_id,
            first_floor_id,
            '1500',
            sq_feet_id,
            demo_block_id,
            NULL,
            resident_user_id,
            true,
            NOW(),
            house_status_sale_id
        );

    INSERT INTO house_ownership_history (id, house_id, owner_id, start_date, end_date)
    VALUES
        (owner_history_101_id, house_101_id, admin_user_id, NOW() - INTERVAL '2 years', NULL),
        (owner_history_102_id, house_102_id, admin_user_id, NOW() - INTERVAL '18 months', NULL),
        (owner_history_201_id, house_201_id, resident_user_id, NOW() - INTERVAL '1 year', NULL),
        (owner_history_202_id, house_202_id, resident_user_id, NOW() - INTERVAL '1 year', NULL);

    INSERT INTO house_rental_details (
        id,
        house_id,
        rental_price,
        available_from,
        lease_start_date,
        lease_end_date,
        security_deposit,
        tenant_id,
        created_date
    )
    VALUES
        (
            rental_current_id,
            house_102_id,
            18500.00,
            NOW() - INTERVAL '30 days',
            NOW() - INTERVAL '30 days',
            NOW() + INTERVAL '11 months',
            37000.00,
            resident_user_id,
            NOW()
        ),
        (
            rental_vacant_id,
            house_201_id,
            21000.00,
            NOW() + INTERVAL '15 days',
            NOW() + INTERVAL '15 days',
            NOW() + INTERVAL '12 months',
            42000.00,
            NULL,
            NOW()
        );

    INSERT INTO house_sales_details (
        id,
        house_id,
        available_from,
        sale_price,
        buyer_id,
        sale_date,
        created_date
    )
    VALUES
        (
            sale_listing_id,
            house_202_id,
            NOW() + INTERVAL '10 days',
            7800000.00,
            NULL,
            NULL,
            NOW()
        );

    INSERT INTO subscriptions (
        id,
        display_name,
        description,
        subscription_category,
        subscription_type,
        amount,
        active,
        valid_start,
        valid_end,
        created_date
    )
    VALUES
        (
            block_subscription_security_id,
            'Security Services',
            'Monthly watchman subscription for the block',
            watchmen_category_id,
            monthly_type_id,
            6000.00,
            true,
            CURRENT_DATE - 90,
            CURRENT_DATE + 365,
            NOW()
        ),
        (
            block_subscription_lift_id,
            'Lift AMC',
            'Lift maintenance contract',
            lift_category_id,
            monthly_type_id,
            2000.00,
            true,
            CURRENT_DATE - 90,
            CURRENT_DATE + 365,
            NOW()
        ),
        (
            house_subscription_fund_id,
            'Sinking Fund',
            'Per house monthly maintenance contribution',
            maintenance_category_id,
            monthly_type_id,
            500.00,
            true,
            CURRENT_DATE - 90,
            CURRENT_DATE + 365,
            NOW()
        );

    INSERT INTO block_has_subscriptions (subscriptions_id, block_id, distribute)
    VALUES
        (block_subscription_security_id, demo_block_id, false),
        (block_subscription_lift_id, demo_block_id, false);

    INSERT INTO house_has_subscriptions (subscriptions_id, house_id)
    VALUES
        (house_subscription_fund_id, house_101_id),
        (house_subscription_fund_id, house_102_id),
        (house_subscription_fund_id, house_201_id),
        (house_subscription_fund_id, house_202_id);

    INSERT INTO expenses (
        id,
        description,
        expenses_category,
        expenses_type,
        applies_to,
        block_id,
        house_id,
        amount,
        active,
        spend_date,
        created_date
    )
    VALUES
        (
            society_event_expense_id,
            'Ganesh festival decorations',
            event_category_id,
            one_time_type_id,
            society_applies_to_id,
            NULL,
            NULL,
            5000.00,
            true,
            CURRENT_DATE - 2,
            NOW()
        ),
        (
            block_electricity_expense_id,
            'Common area electricity bill',
            electricity_category_id,
            monthly_type_id,
            block_applies_to_id,
            demo_block_id,
            NULL,
            1500.00,
            true,
            CURRENT_DATE - 3,
            NOW()
        ),
        (
            block_cleaning_expense_id,
            'Cleaning supplies and lobby upkeep',
            cleaning_category_id,
            monthly_type_id,
            block_applies_to_id,
            demo_block_id,
            NULL,
            800.00,
            true,
            CURRENT_DATE - 1,
            NOW()
        ),
        (
            house_101_expense_id,
            'Kitchen plumbing repair',
            plumbing_category_id,
            one_time_type_id,
            house_applies_to_id,
            demo_block_id,
            house_101_id,
            150.00,
            true,
            CURRENT_DATE - 4,
            NOW()
        ),
        (
            house_201_expense_id,
            'Bedroom electrical fitting',
            electricity_category_id,
            one_time_type_id,
            house_applies_to_id,
            demo_block_id,
            house_201_id,
            200.00,
            true,
            CURRENT_DATE - 5,
            NOW()
        );

    INSERT INTO water_readings_settings (
        id,
        block_id,
        house_id,
        month,
        year,
        cost_per_ml,
        updated_at,
        created_at
    )
    VALUES (
        water_settings_id,
        demo_block_id,
        NULL,
        current_month,
        current_year,
        0.05,
        NOW(),
        NOW()
    );

    INSERT INTO house_maintenance_settings (
        id,
        block_id,
        house_id,
        month,
        year,
        cost,
        dict_area_unit_id,
        updated_at,
        created_at
    )
    VALUES (
        maintenance_settings_id,
        demo_block_id,
        NULL,
        current_month,
        current_year,
        2.00,
        sq_feet_id,
        NOW(),
        NOW()
    );

    INSERT INTO water_readings (id, house_id, month, year, reading, override_reading, cost_per_ml, updated_at, create_at)
    VALUES
        (water_prev_101_id, house_101_id, previous_month, previous_year, 10000.00, NULL, NULL, previous_bill_time, previous_bill_time),
        (water_curr_101_id, house_101_id, current_month, current_year, 10600.00, NULL, NULL, current_bill_time, current_bill_time),
        (water_prev_102_id, house_102_id, previous_month, previous_year, 12000.00, NULL, NULL, previous_bill_time, previous_bill_time),
        (water_curr_102_id, house_102_id, current_month, current_year, 12800.00, NULL, NULL, current_bill_time, current_bill_time),
        (water_prev_201_id, house_201_id, previous_month, previous_year, 9000.00, NULL, NULL, previous_bill_time, previous_bill_time),
        (water_curr_201_id, house_201_id, current_month, current_year, 9500.00, NULL, NULL, current_bill_time, current_bill_time),
        (water_prev_202_id, house_202_id, previous_month, previous_year, 15000.00, NULL, NULL, previous_bill_time, previous_bill_time),
        (water_curr_202_id, house_202_id, current_month, current_year, 15700.00, NULL, NULL, current_bill_time, current_bill_time);

    INSERT INTO block_has_parking (id, block_id, parking_type, number_of_parking, active, updated_date, created_date)
    VALUES
        (block_parking_car_id, demo_block_id, car_parking_type_id, 6, true, NOW(), NOW()),
        (block_parking_bike_id, demo_block_id, bike_parking_type_id, 8, true, NOW(), NOW());

    INSERT INTO parking (
        id,
        house_id,
        parking_slot,
        parking_type,
        vehicle_number,
        owner_id,
        occupied_by,
        status,
        active,
        updated_date,
        created_date
    )
    VALUES
        (
            parking_house_101_id,
            house_101_id,
            'A-01',
            car_parking_type_id,
            'TS09AB1234',
            admin_user_id,
            admin_user_id,
            parking_owner_status_id,
            true,
            NOW(),
            NOW()
        ),
        (
            parking_house_102_id,
            house_102_id,
            'A-02',
            bike_parking_type_id,
            'TS10CD5678',
            admin_user_id,
            resident_user_id,
            parking_tenant_status_id,
            true,
            NOW(),
            NOW()
        );

    INSERT INTO billing (id, description, house_id, total_bill, year, month, date_time)
    VALUES
        (billing_prev_101_id, 'Monthly maintenance - ' || to_char(previous_bill_time, 'Mon YYYY'), house_101_id, 2330.00, previous_year, previous_month, previous_bill_time),
        (billing_prev_102_id, 'Monthly maintenance - ' || to_char(previous_bill_time, 'Mon YYYY'), house_102_id, 2680.00, previous_year, previous_month, previous_bill_time),
        (billing_prev_201_id, 'Monthly maintenance - ' || to_char(previous_bill_time, 'Mon YYYY'), house_201_id, 3210.00, previous_year, previous_month, previous_bill_time),
        (billing_prev_202_id, 'Monthly maintenance - ' || to_char(previous_bill_time, 'Mon YYYY'), house_202_id, 3460.00, previous_year, previous_month, previous_bill_time),
        (billing_curr_101_id, 'Monthly maintenance - ' || to_char(current_bill_time, 'Mon YYYY'), house_101_id, 2480.00, current_year, current_month, current_bill_time),
        (billing_curr_102_id, 'Monthly maintenance - ' || to_char(current_bill_time, 'Mon YYYY'), house_102_id, 2740.00, current_year, current_month, current_bill_time),
        (billing_curr_201_id, 'Monthly maintenance - ' || to_char(current_bill_time, 'Mon YYYY'), house_201_id, 3325.00, current_year, current_month, current_bill_time),
        (billing_curr_202_id, 'Monthly maintenance - ' || to_char(current_bill_time, 'Mon YYYY'), house_202_id, 3535.00, current_year, current_month, current_bill_time);

    INSERT INTO billing_status (
        id,
        billing_id,
        description,
        remaining_payment,
        total_received_payment,
        last_received_payment,
        updated_date_time
    )
    VALUES
        (billing_status_prev_101_id, billing_prev_101_id, 'Previous cycle settlement', 500.00, 1830.00, 1830.00, previous_bill_time + INTERVAL '20 days'),
        (billing_status_prev_102_id, billing_prev_102_id, 'Previous cycle settlement', 680.00, 2000.00, 2000.00, previous_bill_time + INTERVAL '20 days'),
        (billing_status_prev_201_id, billing_prev_201_id, 'Previous cycle settlement', 710.00, 2500.00, 2500.00, previous_bill_time + INTERVAL '20 days'),
        (billing_status_prev_202_id, billing_prev_202_id, 'Previous cycle settlement', 460.00, 3000.00, 3000.00, previous_bill_time + INTERVAL '20 days'),
        (billing_status_curr_101_id, billing_curr_101_id, 'Current cycle settlement', 980.00, 3830.00, 2000.00, current_bill_time + INTERVAL '18 days'),
        (billing_status_curr_102_id, billing_curr_102_id, 'Current cycle settlement', 3420.00, 2000.00, 2000.00, current_bill_time + INTERVAL '18 days'),
        (billing_status_curr_201_id, billing_curr_201_id, 'Current cycle settlement', 2535.00, 4000.00, 1500.00, current_bill_time + INTERVAL '18 days'),
        (billing_status_curr_202_id, billing_curr_202_id, 'Current cycle settlement', 3995.00, 3000.00, 3000.00, current_bill_time + INTERVAL '18 days');

    INSERT INTO transaction (
        id,
        billing_id,
        description,
        received,
        status,
        order_id,
        payment_id,
        pay_signature,
        payout_id,
        date_time
    )
    VALUES
        (tx_prev_101_id, billing_prev_101_id, 'Razorpay payment capture', 1830.00, 'captured', 'order_prev_101', 'pay_prev_101', 'demo-signature', NULL, previous_bill_time + INTERVAL '10 days'),
        (tx_prev_102_id, billing_prev_102_id, 'Razorpay payment capture', 2000.00, 'captured', 'order_prev_102', 'pay_prev_102', 'demo-signature', NULL, previous_bill_time + INTERVAL '11 days'),
        (tx_prev_201_id, billing_prev_201_id, 'Razorpay payment capture', 2500.00, 'captured', 'order_prev_201', 'pay_prev_201', 'demo-signature', NULL, previous_bill_time + INTERVAL '12 days'),
        (tx_prev_202_id, billing_prev_202_id, 'Razorpay payment capture', 3000.00, 'captured', 'order_prev_202', 'pay_prev_202', 'demo-signature', NULL, previous_bill_time + INTERVAL '13 days'),
        (tx_curr_101_id, billing_curr_101_id, 'Razorpay payment capture', 2000.00, 'captured', 'order_curr_101', 'pay_curr_101', 'demo-signature', NULL, current_bill_time + INTERVAL '10 days'),
        (tx_curr_201_id, billing_curr_201_id, 'Razorpay payment capture', 1500.00, 'captured', 'order_curr_201', 'pay_curr_201', 'demo-signature', NULL, current_bill_time + INTERVAL '12 days');

    INSERT INTO invoices (
        id,
        total_monthly_expenses,
        total_monthly_bill,
        last_received_amount,
        year,
        month,
        remaining_amount,
        block_id,
        date_time,
        active
    )
    VALUES
        (previous_invoice_id, 8000.00, 11680.00, 9330.00, previous_year, previous_month, 2350.00, demo_block_id, previous_bill_time + INTERVAL '25 days', false),
        (current_invoice_id, 10300.00, 12080.00, 3500.00, current_year, current_month, 10930.00, demo_block_id, current_bill_time + INTERVAL '20 days', true);

    INSERT INTO user_task (
        id,
        type_of_work,
        display_name,
        description,
        dict_work_duration,
        block_id,
        active,
        created_at
    )
    VALUES
        (
            sweep_task_id,
            work_sweep_id,
            'Sweep ground floor lobby',
            'Daily sweeping and dry waste collection for the ground floor lobby.',
            work_daily_id,
            demo_block_id,
            true,
            NOW()
        ),
        (
            garden_task_id,
            work_gardening_id,
            'Trim courtyard plants',
            'Monthly pruning and watering schedule for the central courtyard.',
            work_monthly_id,
            demo_block_id,
            true,
            NOW()
        );

    INSERT INTO task_assignment (
        id,
        task_id,
        user_id,
        start_date,
        end_date,
        dict_work_status_id,
        approved_by,
        block_id,
        active,
        created_at
    )
    VALUES
        (
            sweep_assignment_id,
            sweep_task_id,
            resident_user_id,
            NOW() - INTERVAL '2 days',
            NOW() - INTERVAL '1 day',
            work_completed_id,
            admin_user_id,
            demo_block_id,
            true,
            NOW() - INTERVAL '2 days'
        ),
        (
            garden_assignment_id,
            garden_task_id,
            admin_user_id,
            NOW() + INTERVAL '2 days',
            NULL,
            work_pending_id,
            admin_user_id,
            demo_block_id,
            true,
            NOW()
        );

    INSERT INTO task_tracking (
        id,
        task_assignment_id,
        user_id,
        start_date,
        end_date,
        dict_work_status_id,
        dict_work_approval_status_id,
        approved_by,
        block_id,
        active,
        created_at
    )
    VALUES (
        sweep_tracking_id,
        sweep_assignment_id,
        resident_user_id,
        NOW() - INTERVAL '2 days',
        NOW() - INTERVAL '1 day',
        work_completed_id,
        work_approved_id,
        admin_user_id,
        demo_block_id,
        true,
        NOW() - INTERVAL '2 days'
    );

    INSERT INTO chat_group_members (group_id, user_id)
    VALUES
        (resident_user_id, admin_user_id),
        (resident_user_id, resident_user_id);

    INSERT INTO chat_messages (
        id,
        sender_id,
        recipient_id,
        group_id,
        reply_to_id,
        content,
        content_type,
        timestamp
    )
    VALUES
        (
            group_message_id,
            admin_user_id,
            NULL,
            resident_user_id,
            NULL,
            'Monthly board meeting is scheduled for next week. Please review the agenda.',
            'text',
            NOW() - INTERVAL '6 hours'
        ),
        (
            direct_message_id,
            resident_user_id,
            admin_user_id,
            NULL,
            group_message_id,
            'I have attached the parking request note and bill receipt.',
            'text',
            NOW() - INTERVAL '2 hours'
        );

    INSERT INTO chat_attachments (id, message_id, file_content, file_type)
    VALUES (
        chat_attachment_id,
        direct_message_id,
        'parking-request-note.txt',
        'text/plain'
    );

    INSERT INTO notifications (id, user_id, message, is_read, created_at)
    VALUES
        (notification_admin_id, admin_user_id, 'Two maintenance payments were captured this month.', false, NOW() - INTERVAL '1 day'),
        (notification_resident_id, resident_user_id, 'Your house task has been approved by the society admin.', false, NOW() - INTERVAL '12 hours');

    INSERT INTO schedulers (
        id,
        name,
        description,
        created_by,
        meeting_type_id,
        recurrence_rule,
        recurrence_start,
        recurrence_end,
        start_date_time,
        end_date_time,
        created_date
    )
    VALUES (
        board_meeting_id,
        'Monthly board meeting',
        'Review recurring expenses, pending bills, and maintenance issues.',
        admin_user_id,
        meeting_video_type_id,
        'FREQ=MONTHLY;COUNT=6',
        meeting_start,
        meeting_start + INTERVAL '180 days',
        meeting_start,
        meeting_end,
        NOW()
    );

    INSERT INTO participants (
        id,
        meeting_id,
        user_id,
        dict_meeting_participant_role_id,
        dict_participant_join_status_id,
        joined_at,
        created_date
    )
    VALUES
        (
            organizer_participant_id,
            board_meeting_id,
            admin_user_id,
            organizer_role_id,
            join_confirmed_id,
            NOW(),
            NOW()
        ),
        (
            attendee_participant_id,
            board_meeting_id,
            resident_user_id,
            attendee_role_id,
            join_pending_id,
            NULL,
            NOW()
        );

    INSERT INTO proposals (id, meeting_id, title, created_by, description, created_date)
    VALUES (
        proposal_id,
        board_meeting_id,
        'Install solar-powered corridor lights',
        resident_user_id,
        'Proposal to replace corridor fixtures with solar-backed emergency lighting.',
        NOW()
    );

    INSERT INTO proposals_comments (id, proposal_id, content, commented_by, created_at)
    VALUES (
        proposal_comment_id,
        proposal_id,
        'Please include a vendor quote comparison before the next meeting.',
        admin_user_id,
        NOW()
    );

    INSERT INTO proposals_ratings (id, proposal_id, score, rated_by, created_at)
    VALUES
        (proposal_rating_admin_id, proposal_id, 4, admin_user_id, NOW()),
        (proposal_rating_resident_id, proposal_id, 5, resident_user_id, NOW());

    INSERT INTO event_notification (
        id,
        user_role_id,
        reference_id,
        created_date,
        updated_date,
        active,
        display_message,
        reason,
        due_date,
        inactive_date,
        image
    )
    VALUES (
        event_notification_id,
        resident_user_id,
        board_meeting_id,
        NOW(),
        NOW(),
        true,
        'Board meeting starts next week. Agenda and proposal votes are available.',
        'UPCOMING_MEETING',
        meeting_start,
        NULL,
        NULL
    );

    INSERT INTO files (
        file_id,
        file_name,
        displayName,
        title,
        active,
        status,
        owner_id,
        total_chunks,
        created_at
    )
    VALUES (
        document_file_id,
        'society-guidelines.pdf',
        'Society Guidelines',
        'Resident Society Guidelines',
        true,
        doc_completed_status_id,
        admin_user_id,
        1,
        NOW()
    );

    INSERT INTO file_chunks (chunk_id, file_id, chunk_number, chunk_data)
    VALUES (
        document_chunk_id,
        document_file_id,
        0,
        convert_to('Sample society document for local development and UI smoke testing.', 'UTF8')
    );

    INSERT INTO file_permissions (permission_id, file_id, user_id, access_level)
    VALUES
        (document_owner_permission_id, document_file_id, admin_user_id, 'read_write'),
        (document_resident_permission_id, document_file_id, resident_user_id, 'read');

    INSERT INTO geo_fence (id, created_at, updated_at, created_by, updated_by, geo, active)
    VALUES (
        geofence_id,
        NOW(),
        NOW(),
        admin_user_id,
        admin_user_id,
        ST_GeomFromText('POLYGON((78.3845 17.4830, 78.3900 17.4830, 78.3900 17.4880, 78.3845 17.4880, 78.3845 17.4830))'),
        true
    );

    INSERT INTO society_bank_account (
        id,
        bank_name,
        account_number_encrypted,
        ifsc_encrypted,
        added_by,
        updated_by,
        created_at,
        updated_at
    )
    VALUES (
        society_bank_id,
        'HDFC Bank',
        decode('xFjeeJRw4duN1l2+FIlLpVc/uAHcpgdzUIGhjBL1pZQ=', 'base64'),
        decode('U/dJL9yK2hv5KQlQgccl4g==', 'base64'),
        admin_user_id,
        admin_user_id,
        NOW(),
        NOW()
    );

    INSERT INTO account_holder_details (
        id,
        name,
        contact,
        type,
        account_type,
        reference_id,
        razor_contact_id,
        fund_account_id,
        notes,
        created_at
    )
    VALUES (
        fund_account_row_id,
        'Sri Guru Raghavendra Residency',
        '9676762142',
        'bank_account',
        'bank_account',
        society_bank_id::text,
        'cont_demo_society',
        'fa_demo_society',
        '{"environment":"demo"}'::jsonb,
        NOW()
    );
END $$;
