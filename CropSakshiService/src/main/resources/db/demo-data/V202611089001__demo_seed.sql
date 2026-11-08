-- ===========================================================================
-- DEMO DATA (DEV only). Everything here is synthetic:
--   * geography and parcel polygons are NOT official cadastral data (source = DEMO_SYNTHETIC)
--   * predictions are flagged is_illustrative and come from an experimental "demo" model
--   * people and phone numbers are fictitious
-- Demo officer password for all officer accounts: CropSakshi@2026
-- Demo farmer OTP login: phones +919000000001..3, OTP printed in backend log (DEV mode).
-- ===========================================================================

DO
$$
DECLARE
    v_district UUID := 'd0000000-0000-4000-8000-000000000001';
    v_mandal   UUID := 'd0000000-0000-4000-8000-000000000002';
    v_village  UUID := 'd0000000-0000-4000-8000-000000000003';
    v_kharif   UUID := 'd0000000-0000-4000-8000-000000000010';
    v_rabi     UUID := 'd0000000-0000-4000-8000-000000000011';
    v_model    UUID := 'd0000000-0000-4000-8000-000000000020';
    v_pw       VARCHAR := 'pbkdf2_sha256$120000$8BWoNIAVh+F6Vw++bynDgA==$HPBjGuvMia2f8TqgNUroFWhMG5G6+xUo+JxviVnG0T8=';
    v_src_demo UUID;
    v_geo_ok   UUID;
    v_base_lon DOUBLE PRECISION := 78.8500;
    v_base_lat DOUBLE PRECISION := 18.1000;
    v_dx       DOUBLE PRECISION := 0.00095; -- ~100 m
    v_dy       DOUBLE PRECISION := 0.00090; -- ~100 m
    v_n        INT;
    v_col      INT;
    v_row      INT;
    v_x0       DOUBLE PRECISION;
    v_y0       DOUBLE PRECISION;
    v_w        DOUBLE PRECISION;
    v_survey   VARCHAR;
    v_sub      VARCHAR;
    v_crop     VARCHAR;
    v_status   VARCHAR;
    v_conf     NUMERIC;
    v_parcel   UUID;
    v_user     UUID;
    v_person   UUID;
    v_farmer   UUID;
    v_booking  UUID;
    v_aeo      UUID := 'e0000000-0000-4000-8000-000000000005';
    v_mao      UUID := 'e0000000-0000-4000-8000-000000000004';
    v_ver      UUID;
    v_pred     UUID;
BEGIN
    SELECT id INTO v_src_demo FROM dict_parcel_source WHERE code = 'DEMO_SYNTHETIC';
    SELECT id INTO v_geo_ok FROM dict_geometry_status WHERE code = 'VALID';

    -- Geography -------------------------------------------------------------
    INSERT INTO district (id, lgd_code, name, name_te, is_demo)
    VALUES (v_district, 'DEMO-D1', 'Demo District', 'డెమో జిల్లా', true);
    INSERT INTO mandal (id, district_id, lgd_code, name, name_te, is_demo)
    VALUES (v_mandal, v_district, 'DEMO-M1', 'Demo Mandal', 'డెమో మండలం', true);
    INSERT INTO village (id, mandal_id, lgd_code, name, name_te, is_demo, geom)
    VALUES (v_village, v_mandal, 'DEMO-V1', 'Demo Village (synthetic)', 'డెమో గ్రామం (కృత్రిమ)', true,
            ST_Multi(ST_MakeEnvelope(v_base_lon - 0.0005, v_base_lat - 0.0005,
                                     v_base_lon + 8 * v_dx + 0.0005, v_base_lat + 5 * v_dy + 0.0005, 4326)));

    -- Seasons ---------------------------------------------------------------
    INSERT INTO crop_season (id, dict_season_type_id, agri_year, start_date, end_date, booking_open, active)
    SELECT v_kharif, id, '2026-27', '2026-06-01', '2026-11-30', true, true FROM dict_season_type WHERE code = 'KHARIF';
    INSERT INTO crop_season (id, dict_season_type_id, agri_year, start_date, end_date, booking_open, active)
    SELECT v_rabi, id, '2026-27', '2026-11-15', '2027-03-31', true, true FROM dict_season_type WHERE code = 'RABI';

    -- Experimental model placeholder (no accuracy claimed) -------------------
    INSERT INTO model_version (id, name, version, algorithm, crop_classes, training_data, metrics, is_experimental)
    VALUES (v_model, 'cropsakshi-demo', '0.0.1', 'ILLUSTRATIVE_RULES', ARRAY ['PADDY','COTTON','MAIZE','REDGRAM'],
            'None - illustrative output for UI demo only',
            '{"note":"No validated metrics. Do not cite accuracy."}', true);

    -- 40 synthetic parcels in an 8 x 5 grid with varied widths ---------------
    FOR v_n IN 1..40
        LOOP
            v_col := (v_n - 1) % 8;
            v_row := (v_n - 1) / 8;
            v_w := v_dx * (0.55 + 0.4 * abs(sin(v_n)));              -- 0.55..0.95 of a cell wide
            v_x0 := v_base_lon + v_col * v_dx + 0.00003;
            v_y0 := v_base_lat + v_row * v_dy + 0.00003;
            v_survey := (100 + v_n)::text;
            v_sub := '';
            IF v_n IN (13, 14) THEN
                v_survey := '113';
                v_sub := CASE WHEN v_n = 13 THEN '1' ELSE '2' END;
            END IF;

            INSERT INTO land_parcel (id, village_id, survey_number, subdivision, geom, recorded_area_ha,
                                     dict_parcel_source_id, dict_geometry_status_id, source_reference)
            VALUES (('f0000000-0000-4000-8000-' || lpad(v_n::text, 12, '0'))::uuid, v_village, v_survey, v_sub,
                    ST_Multi(ST_MakeEnvelope(v_x0, v_y0, v_x0 + v_w, v_y0 + v_dy - 0.00006, 4326)),
                    NULL, v_src_demo, v_geo_ok, 'DEMO grid parcel ' || v_n);
        END LOOP;

    -- Illustrative predictions for the first 32 parcels (Kharif) -------------
    FOR v_n IN 1..32
        LOOP
            v_parcel := ('f0000000-0000-4000-8000-' || lpad(v_n::text, 12, '0'))::uuid;
            v_crop := (ARRAY ['PADDY','COTTON','MAIZE','PADDY','REDGRAM'])[(v_n % 5) + 1];
            IF v_n % 7 = 0 THEN
                v_status := 'INSUFFICIENT_DATA';
                v_crop := NULL;
                v_conf := NULL;
            ELSIF v_n % 7 = 3 THEN
                v_status := 'NEEDS_REVIEW';
                v_conf := 0.48;
            ELSE
                v_status := 'PREDICTED';
                v_conf := round((0.70 + 0.23 * abs(cos(v_n)))::numeric, 2);
            END IF;

            INSERT INTO crop_prediction (parcel_id, season_id, model_version_id, dict_crop_id, confidence,
                                         dict_prediction_status_id, status_reason, evidence_cutoff,
                                         observation_count, valid_pixel_count, is_illustrative)
            SELECT v_parcel, v_kharif, v_model, c.id, v_conf, s.id,
                   CASE v_status
                       WHEN 'INSUFFICIENT_DATA' THEN 'Too few cloud-free observations (illustrative)'
                       WHEN 'NEEDS_REVIEW' THEN 'Top two classes close (illustrative)'
                       END,
                   DATE '2026-09-15', CASE WHEN v_status = 'INSUFFICIENT_DATA' THEN 2 ELSE 9 END,
                   CASE WHEN v_status = 'INSUFFICIENT_DATA' THEN 14 ELSE 80 END, true
            FROM dict_prediction_status s
                     LEFT JOIN dict_crop c ON c.code = v_crop
            WHERE s.code = v_status;
        END LOOP;

    -- Officer / admin accounts ----------------------------------------------
    INSERT INTO person (id, full_name, full_name_te, email, preferred_language)
    VALUES ('c0000000-0000-4000-8000-000000000001', 'System Admin', 'సిస్టమ్ అడ్మిన్', 'admin@cropsakshi.local', 'en'),
           ('c0000000-0000-4000-8000-000000000002', 'State Admin (Demo)', 'రాష్ట్ర అడ్మిన్', NULL, 'en'),
           ('c0000000-0000-4000-8000-000000000003', 'District Officer (Demo)', 'జిల్లా అధికారి', NULL, 'en'),
           ('c0000000-0000-4000-8000-000000000004', 'Mandal AO (Demo)', 'మండల వ్యవసాయ అధికారి', NULL, 'te'),
           ('c0000000-0000-4000-8000-000000000005', 'Field Officer AEO (Demo)', 'క్షేత్ర అధికారి', NULL, 'te'),
           ('c0000000-0000-4000-8000-000000000006', 'Revenue Officer (Demo)', 'రెవెన్యూ అధికారి', NULL, 'en'),
           ('c0000000-0000-4000-8000-000000000007', 'ML Operator (Demo)', 'డేటా ఆపరేటర్', NULL, 'en');

    INSERT INTO user_role (id, username, password_hash, dict_permission_group_id, person_id)
    SELECT u.id::uuid, u.username, v_pw, g.id, u.person::uuid
    FROM (VALUES ('e0000000-0000-4000-8000-000000000001', 'admin', 'CS_SYS_ADMIN', 'c0000000-0000-4000-8000-000000000001'),
                 ('e0000000-0000-4000-8000-000000000002', 'state.admin', 'CS_STATE_ADMIN', 'c0000000-0000-4000-8000-000000000002'),
                 ('e0000000-0000-4000-8000-000000000003', 'dao.demo', 'CS_DISTRICT_OFFICER', 'c0000000-0000-4000-8000-000000000003'),
                 ('e0000000-0000-4000-8000-000000000004', 'mao.demo', 'CS_MANDAL_OFFICER', 'c0000000-0000-4000-8000-000000000004'),
                 ('e0000000-0000-4000-8000-000000000005', 'aeo.demo', 'CS_FIELD_OFFICER', 'c0000000-0000-4000-8000-000000000005'),
                 ('e0000000-0000-4000-8000-000000000006', 'revenue.demo', 'CS_REVENUE_OFFICER', 'c0000000-0000-4000-8000-000000000006'),
                 ('e0000000-0000-4000-8000-000000000007', 'ml.operator', 'CS_SYS_OPERATOR', 'c0000000-0000-4000-8000-000000000007'))
             AS u(id, username, grp, person)
             JOIN dict_permission_group g ON g.code = u.grp;

    INSERT INTO user_geo_scope (user_role_id, dict_geo_level_id, district_id, mandal_id, village_id)
    SELECT s.uid::uuid, l.id, s.d::uuid, s.m::uuid, s.v::uuid
    FROM (VALUES ('e0000000-0000-4000-8000-000000000001', 'STATE', NULL, NULL, NULL),
                 ('e0000000-0000-4000-8000-000000000002', 'STATE', NULL, NULL, NULL),
                 ('e0000000-0000-4000-8000-000000000003', 'DISTRICT', v_district::text, NULL, NULL),
                 ('e0000000-0000-4000-8000-000000000004', 'MANDAL', NULL, v_mandal::text, NULL),
                 ('e0000000-0000-4000-8000-000000000005', 'VILLAGE', NULL, NULL, v_village::text),
                 ('e0000000-0000-4000-8000-000000000006', 'MANDAL', NULL, v_mandal::text, NULL),
                 ('e0000000-0000-4000-8000-000000000007', 'STATE', NULL, NULL, NULL)) AS s(uid, lvl, d, m, v)
             JOIN dict_geo_level l ON l.code = s.lvl;

    -- Farmers (phone OTP login, no password) ---------------------------------
    FOR v_n IN 1..3
        LOOP
            v_person := ('c0000000-0000-4000-8000-0000000001' || lpad(v_n::text, 2, '0'))::uuid;
            v_user := ('e0000000-0000-4000-8000-0000000001' || lpad(v_n::text, 2, '0'))::uuid;
            v_farmer := ('b0000000-0000-4000-8000-0000000001' || lpad(v_n::text, 2, '0'))::uuid;
            INSERT INTO person (id, full_name, full_name_te, phone, preferred_language)
            VALUES (v_person,
                    (ARRAY ['Demo Farmer Ramesh','Demo Farmer Lakshmi','Demo Farmer Srinivas'])[v_n],
                    (ARRAY ['డెమో రైతు రమేష్','డెమో రైతు లక్ష్మి','డెమో రైతు శ్రీనివాస్'])[v_n],
                    '+91900000000' || v_n, 'te');
            INSERT INTO user_role (id, username, password_hash, dict_permission_group_id, person_id)
            SELECT v_user, 'farmer.' || v_n, NULL, id, v_person FROM dict_permission_group WHERE code = 'CS_FARMER';
            INSERT INTO farmer (id, person_id, user_role_id, village_id, is_demo)
            VALUES (v_farmer, v_person, v_user, v_village, true);
        END LOOP;

    -- Links: farmer1 -> parcels 1,2,3 ; farmer2 -> 4,5 ; farmer3 -> 6,7
    INSERT INTO farmer_land_link (farmer_id, parcel_id, dict_link_source_id, verified_by)
    SELECT ('b0000000-0000-4000-8000-0000000001' || lpad(l.f::text, 2, '0'))::uuid,
           ('f0000000-0000-4000-8000-' || lpad(l.p::text, 12, '0'))::uuid,
           src.id, v_mao
    FROM (VALUES (1, 1), (1, 2), (1, 3), (2, 4), (2, 5), (3, 6), (3, 7)) AS l(f, p)
             JOIN dict_link_source src ON src.code = 'DEMO';

    -- Farmer 1 reports crops: parcel 1 paddy; parcel 2 cotton + red gram intercrop
    v_booking := uuid_generate_v4();
    INSERT INTO crop_booking (id, parcel_id, season_id, farmer_id, reported_by, sowing_date, dict_irrigation_id)
    SELECT v_booking, 'f0000000-0000-4000-8000-000000000001', v_kharif, 'b0000000-0000-4000-8000-000000000101',
           'e0000000-0000-4000-8000-000000000101', DATE '2026-07-02', id
    FROM dict_irrigation WHERE code = 'BOREWELL';
    INSERT INTO crop_booking_item (crop_booking_id, dict_crop_id, area_ha)
    SELECT v_booking, id, 0.6 FROM dict_crop WHERE code = 'PADDY';

    v_booking := uuid_generate_v4();
    INSERT INTO crop_booking (id, parcel_id, season_id, farmer_id, reported_by, sowing_date, dict_irrigation_id)
    SELECT v_booking, 'f0000000-0000-4000-8000-000000000002', v_kharif, 'b0000000-0000-4000-8000-000000000101',
           'e0000000-0000-4000-8000-000000000101', DATE '2026-06-20', id
    FROM dict_irrigation WHERE code = 'RAINFED';
    INSERT INTO crop_booking_item (crop_booking_id, dict_crop_id, area_ha, is_intercrop)
    SELECT v_booking, id, CASE code WHEN 'COTTON' THEN 0.5 ELSE 0.15 END, code = 'REDGRAM'
    FROM dict_crop WHERE code IN ('COTTON', 'REDGRAM');

    -- Farmer 1 confirms prediction on parcel 1
    SELECT id INTO v_pred FROM v_latest_prediction
    WHERE parcel_id = 'f0000000-0000-4000-8000-000000000001' AND season_id = v_kharif;
    INSERT INTO crop_verification (parcel_id, season_id, prediction_id, dict_evidence_source_id,
                                   dict_verification_decision_id, dict_crop_id, verified_by, captured_at)
    SELECT 'f0000000-0000-4000-8000-000000000001', v_kharif, v_pred, es.id, dd.id, c.id,
           'e0000000-0000-4000-8000-000000000101', now() - interval '3 days'
    FROM dict_evidence_source es, dict_verification_decision dd, dict_crop c
    WHERE es.code = 'FARMER' AND dd.code = 'CONFIRMED'
      AND c.code = (SELECT crop_code FROM v_latest_prediction WHERE id = v_pred);

    -- Farmer 2 disagrees on parcel 4 (prediction says red gram, farmer says cotton) -> dispute task
    SELECT id INTO v_pred FROM v_latest_prediction
    WHERE parcel_id = 'f0000000-0000-4000-8000-000000000004' AND season_id = v_kharif;
    v_ver := uuid_generate_v4();
    INSERT INTO crop_verification (id, parcel_id, season_id, prediction_id, dict_evidence_source_id,
                                   dict_verification_decision_id, dict_crop_id, verified_by, notes, captured_at)
    SELECT v_ver, 'f0000000-0000-4000-8000-000000000004', v_kharif, v_pred, es.id, dd.id, c.id,
           'e0000000-0000-4000-8000-000000000102', 'Sown cotton in first week of July', now() - interval '2 days'
    FROM dict_evidence_source es, dict_verification_decision dd, dict_crop c
    WHERE es.code = 'FARMER' AND dd.code = 'CORRECTED' AND c.code = 'COTTON';

    INSERT INTO inspection_task (parcel_id, season_id, dict_task_reason_id, dict_task_status_id, prediction_id,
                                 trigger_verification_id, assigned_to, assigned_by, due_date, priority)
    SELECT 'f0000000-0000-4000-8000-000000000004', v_kharif, r.id, s.id, v_pred, v_ver, v_aeo, v_mao,
           current_date + 3, 1
    FROM dict_task_reason r, dict_task_status s
    WHERE r.code = 'DISPUTE' AND s.code = 'ASSIGNED';

    -- Low-confidence parcels (status NEEDS_REVIEW) -> open review tasks
    INSERT INTO inspection_task (parcel_id, season_id, dict_task_reason_id, dict_task_status_id, prediction_id,
                                 assigned_to, assigned_by, due_date, priority)
    SELECT lp.parcel_id, v_kharif, r.id, s.id, lp.id, v_aeo, v_mao, current_date + 5, 2
    FROM v_latest_prediction lp, dict_task_reason r, dict_task_status s
    WHERE lp.season_id = v_kharif AND lp.status_code = 'NEEDS_REVIEW'
      AND r.code = 'LOW_CONFIDENCE' AND s.code = 'ASSIGNED';

    -- Illustrative stress alerts
    INSERT INTO crop_stress_alert (parcel_id, season_id, metric, observed_value, expected_value, z_score,
                                   comparison_basis, dict_alert_status_id, is_illustrative)
    SELECT ('f0000000-0000-4000-8000-' || lpad(a.n::text, 12, '0'))::uuid, v_kharif, 'NDVI', a.obs, a.exp, a.z,
           'Nearby parcels with same crop and sowing window (illustrative)', st.id, true
    FROM (VALUES (10, 0.41, 0.68, -2.7), (22, 0.47, 0.66, -2.1)) AS a(n, obs, exp, z),
         dict_alert_status st
    WHERE st.code = 'NEW';
END
$$;
