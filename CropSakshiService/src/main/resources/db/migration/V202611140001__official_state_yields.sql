-- Procurement yields: replace the round planning numbers with Telangana's official state-average yields, and add the
-- other Kharif crops of the demo area (redgram, soybean, chilli) so every crop gets tonnes.
--
-- Sources (kg per acre converted at 1 acre = 0.404686 ha):
--  * Government of Telangana, Socio Economic Outlook 2025 (Planning Dept), 2024-25 second advance estimates:
--    paddy 2,166 kg/acre, maize 2,405, cotton 628 (kapas), soybean 735.
--  * Socio Economic Outlook 2023, 2022-23: redgram 357 kg/acre (the 2025 outlook says redgram fell in 2024-25 but
--    gives no number).
--  * PJTAU Agricultural Market Intelligence Centre, chilli outlook (May 2025): Telangana 2024-25 dry chilli 1,813 kg/acre.
-- These are STATE averages, not district or mandal crop-cutting-experiment yields, so is_assumption stays true.
-- Harvest windows of the new crops (days after a 1 June season start) are crop-calendar planning assumptions:
--   redgram: Nov .. late Jan (long duration), typically mid Dec; soybean: late Aug .. end Oct, typically end Sep;
--   chilli (transplanted Aug-Sep): first pickings late Nov .. Mar, typically mid Jan.

UPDATE crop_yield_norm n
SET yield_t_per_ha = v.y, source = v.src
FROM (VALUES ('PADDY', 5.352, 'Telangana Socio Economic Outlook 2025: state avg 2024-25 (2nd adv. est.), 2,166 kg/acre'),
             ('MAIZE', 5.943, 'Telangana Socio Economic Outlook 2025: state avg 2024-25 (2nd adv. est.), 2,405 kg/acre'),
             ('COTTON', 1.552, 'Telangana Socio Economic Outlook 2025: state avg 2024-25 (2nd adv. est.), 628 kg/acre kapas'))
         AS v(crop, y, src)
         JOIN dict_crop c ON c.code = v.crop
         JOIN dict_season_type s ON s.code = 'KHARIF'
WHERE n.dict_crop_id = c.id AND n.dict_season_type_id = s.id AND n.district_id IS NULL;

INSERT INTO crop_yield_norm (dict_crop_id, dict_season_type_id, yield_t_per_ha, produce, source, is_assumption,
                             harvest_earliest_day, harvest_typical_day, harvest_latest_day)
SELECT c.id, s.id, v.y, v.produce, v.src, true, v.e, v.t, v.l
FROM (VALUES ('SOYBEAN', 1.816, 'Soybean (grain)', 'Telangana Socio Economic Outlook 2025: state avg 2024-25 (2nd adv. est.), 735 kg/acre', 90, 121, 152),
             ('REDGRAM', 0.882, 'Redgram (grain)', 'Telangana Socio Economic Outlook 2023: state avg 2022-23, 357 kg/acre', 153, 197, 240),
             ('CHILLI', 4.480, 'Chilli (dry)', 'PJTAU Market Intelligence chilli outlook May 2025: Telangana 2024-25, 1,813 kg/acre dry', 175, 228, 300))
         AS v(crop, y, produce, src, e, t, l)
         JOIN dict_crop c ON c.code = v.crop
         JOIN dict_season_type s ON s.code = 'KHARIF'
ON CONFLICT DO NOTHING;
