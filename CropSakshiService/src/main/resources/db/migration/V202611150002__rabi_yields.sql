-- Rabi (Yasangi) procurement yields and harvest windows, so a Rabi season gets tonnes like Kharif does.
-- Harvest days count from the Rabi season start (1 Oct, Telangana Rabi calendar; FLOWS 12.3).
--
-- Sources (state averages, not crop-cutting experiments, so is_assumption stays true):
--  * Paddy, maize: Government of Telangana, Socio Economic Outlook 2025, 2024-25 2nd advance estimates
--    (paddy 2,166 kg/acre, maize 2,405 kg/acre) - an all-season state average, the same figure Kharif uses.
--  * Bengal gram: PJTAU Agricultural Market Intelligence Centre, "Pre-harvest price forecasting of bengalgram price in
--    Telangana using ARIMA" (ICAR e-pubs, TJRP): Telangana productivity 1,769 kg/ha.
--  * Groundnut: ICRISAT bulletin (oar.icrisat.org/12177), Telangana Rabi 2021-22 survey mean 1,754 kg/ha (pods);
--    a 3-district sample, the best season-specific figure found; replace with the DES table when available.
--  * Chilli: PJTAU chilli outlook May 2025, 1,813 kg/acre dry (as Kharif).
-- Harvest windows (crop-calendar planning assumptions): Rabi paddy transplanted Dec-Jan, harvested Apr-May; maize sown
-- Oct-Nov, harvested Feb-Mar; groundnut sown Nov-Dec, harvested Mar-Apr; bengal gram sown Oct-Nov, harvested Jan-Feb;
-- chilli pickings Jan-May.
INSERT INTO crop_yield_norm (dict_crop_id, dict_season_type_id, yield_t_per_ha, produce, source, is_assumption,
                             harvest_earliest_day, harvest_typical_day, harvest_latest_day)
SELECT c.id, s.id, v.y, v.produce, v.src, true, v.e, v.t, v.l
FROM (VALUES ('PADDY', 5.352, 'Paddy (grain)', 'Telangana Socio Economic Outlook 2025: state avg 2024-25 (2nd adv. est.), 2,166 kg/acre', 160, 195, 235),
             ('MAIZE', 5.943, 'Maize (grain)', 'Telangana Socio Economic Outlook 2025: state avg 2024-25 (2nd adv. est.), 2,405 kg/acre', 120, 150, 175),
             ('GROUNDNUT', 1.754, 'Groundnut (pods)', 'ICRISAT bulletin: Telangana Rabi 2021-22 survey mean, 1,754 kg/ha (3 districts)', 150, 170, 200),
             ('BENGALGRAM', 1.769, 'Bengal gram (grain)', 'PJTAU AMIC (ICAR e-pubs TJRP): Telangana productivity 1,769 kg/ha', 100, 125, 150),
             ('CHILLI', 4.480, 'Chilli (dry)', 'PJTAU Market Intelligence chilli outlook May 2025: Telangana 2024-25, 1,813 kg/acre dry', 95, 150, 230))
         AS v(crop, y, produce, src, e, t, l)
         JOIN dict_crop c ON c.code = v.crop
         JOIN dict_season_type s ON s.code = 'RABI'
ON CONFLICT DO NOTHING;
