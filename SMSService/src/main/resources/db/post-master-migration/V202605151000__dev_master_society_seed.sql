INSERT INTO contact_address (
    id,
    dict_address_type_id,
    street1,
    street2,
    city,
    dict_state_id,
    zip_code,
    dict_country_id,
    is_primary
)
SELECT
    '2f9819b2-e984-4dfd-a0f0-d4b0a1f2d901'::uuid,
    dat.id,
    'Sri Guru Raghavendra Residency, Block A',
    'Kukatpally Housing Board',
    'Hyderabad',
    ds.id,
    '500085',
    dc.id,
    true
FROM dict_address_type dat
JOIN dict_states ds
    ON ds.code = 'TS'
JOIN dict_countries dc
    ON dc.code = 'IN'
WHERE dat.code = 'WM_WORK_ADDRESS';

INSERT INTO society_has_contact_address (society_id, contact_address_id, start_date, end_date)
VALUES (
    '3bb22867-c723-455e-8625-be258ed33684'::uuid,
    '2f9819b2-e984-4dfd-a0f0-d4b0a1f2d901'::uuid,
    NOW(),
    NULL
);

INSERT INTO society_has_contact_phone (society_id, contact_phone_id, start_date, end_date)
VALUES (
    '3bb22867-c723-455e-8625-be258ed33684'::uuid,
    'c0d51c1d-115a-4b08-bfdc-317645a1398c'::uuid,
    NOW(),
    NULL
);

INSERT INTO society_has_contact_email (society_id, contact_email_id, start_date, end_date)
VALUES (
    '3bb22867-c723-455e-8625-be258ed33684'::uuid,
    '1fe0e648-2dd6-4d29-89e0-72b5d2a2114e'::uuid,
    NOW(),
    NULL
);

INSERT INTO maintenance_pdf (
    id,
    society_id,
    html_content,
    parameters,
    sql_query,
    pdf_type_id,
    created_date
)
SELECT
    '7bd9d6f9-27ef-431d-a86f-79c47eddd001'::uuid,
    '3bb22867-c723-455e-8625-be258ed33684'::uuid,
    $html$
    <html>
      <head>
        <style>
          body { font-family: Arial, sans-serif; font-size: 12px; color: #1f2937; }
          table { width: 100%; border-collapse: collapse; margin-top: 16px; }
          th, td { border: 1px solid #d1d5db; padding: 8px; text-align: left; }
          th { background: #f3f4f6; }
          .title { font-size: 22px; font-weight: bold; margin-bottom: 8px; }
          .subtitle { color: #4b5563; margin-bottom: 16px; }
        </style>
      </head>
      <body>
        <div class="title">Monthly Maintenance Snapshot</div>
        <div class="subtitle">Sri Guru Raghavendra Residency</div>
        <table>
          <thead>
            <tr>
              <th>House</th>
              <th>Owner</th>
              <th>Area</th>
              <th>Rate</th>
              <th>Total</th>
            </tr>
          </thead>
          <tbody>
            @rows@
          </tbody>
        </table>
      </body>
    </html>
    $html$,
    '{"rows":"<tr><td>@number@</td><td>@owner_user@</td><td>@area@ @dict_area_units_display_name@</td><td>@cost@</td><td>@total_cost@</td></tr>"}'::jsonb,
    $sql$
    SELECT
        h.number,
        COALESCE(h.owner_user, '') AS owner_user,
        COALESCE(h.area, '0') AS area,
        COALESCE(h.dict_area_units_display_name, '') AS dict_area_units_display_name,
        COALESCE(hm.cost::text, '0') AS cost,
        COALESCE(hm.total_cost::text, '0') AS total_cost
    FROM v_house_maintenance hm
    JOIN v_house h
        ON h.id = hm.house_id
    WHERE hm.month = EXTRACT(MONTH FROM CURRENT_DATE)::int
      AND hm.year = EXTRACT(YEAR FROM CURRENT_DATE)::int
    ORDER BY h.number
    $sql$,
    dpt.id,
    NOW()
FROM dict_pdf_types dpt
WHERE dpt.code = 'Monthly Maintenance';
