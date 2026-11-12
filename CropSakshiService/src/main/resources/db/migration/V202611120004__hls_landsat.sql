-- Landsat 8/9 through NASA's Harmonized Landsat Sentinel-2 (HLS v2.0, harmonised to Sentinel-2) fills monsoon gaps in the
-- optical series: Kokkirala had no clear Sentinel-2 image 28 Jun - 10 Aug 2026, Landsat passed on 15 Jul at ~10 % cloud.
SELECT cs_add_dictionary('CS_SATELLITE_SOURCE', 'HLS_L30', 'Landsat 8/9 (HLS, harmonised to Sentinel-2)', 'ల్యాండ్‌శాట్ 8/9', 4);
