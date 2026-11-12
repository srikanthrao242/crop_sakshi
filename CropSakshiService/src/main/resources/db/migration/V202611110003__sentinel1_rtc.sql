-- Field-level radar: the ML ingest now reads Sentinel-1 RTC (terrain-corrected gamma0, Microsoft Planetary Computer) per
-- parcel and stores VV / VH backscatter in dB in parcel_feature.vv_mean_db / vh_mean_db (the columns already exist).
-- phenology.py has always looked for source code S1_RTC; the dictionary only had S1_GRD, which no code ever wrote.
SELECT cs_add_dictionary('CS_SATELLITE_SOURCE', 'S1_RTC', 'Sentinel-1 RTC (radar)', 'సెంటినెల్-1 రాడార్', 3);
