"""Spectral indices and Sentinel-2 L2A pixel quality. Pure numpy, unit-tested without network access."""
from __future__ import annotations

import numpy as np

# Sentinel-2 Scene Classification Layer classes we trust for crop analysis:
# 4 = vegetation, 5 = not vegetated (bare soil), 6 = water (flooded paddy must stay in!).
# Excluded: 0 no data, 1 saturated, 2 dark/topographic shadow, 3 cloud shadow, 7 unclassified,
# 8/9 cloud medium/high probability, 10 thin cirrus, 11 snow.
SCL_VALID = (4, 5, 6)
SCL_WATER = 6


def reflectance(dn: np.ndarray, scale: float = 1e-4, offset: float = 0.0) -> np.ndarray:
    """Digital numbers -> surface reflectance. DN 0 (no-data) and non-physical values (<= 0) become NaN."""
    out = dn.astype(np.float32) * np.float32(scale) + np.float32(offset)
    out[(dn == 0) | (out <= 0)] = np.nan
    return out


def _normalised_difference(a: np.ndarray, b: np.ndarray) -> np.ndarray:
    with np.errstate(divide="ignore", invalid="ignore"):
        nd = (a - b) / (a + b)
    nd[~np.isfinite(nd)] = np.nan
    return np.clip(nd, -1.0, 1.0)


def ndvi(red: np.ndarray, nir: np.ndarray) -> np.ndarray:
    return _normalised_difference(nir, red)


def ndwi(green: np.ndarray, nir: np.ndarray) -> np.ndarray:
    """McFeeters NDWI (open water positive)."""
    return _normalised_difference(green, nir)


def lswi(nir: np.ndarray, swir16: np.ndarray) -> np.ndarray:
    """Land Surface Water Index: canopy/soil moisture; LSWI >= NDVI early in the season flags paddy flooding."""
    return _normalised_difference(nir, swir16)


def evi(blue: np.ndarray, red: np.ndarray, nir: np.ndarray) -> np.ndarray:
    with np.errstate(divide="ignore", invalid="ignore"):
        e = 2.5 * (nir - red) / (nir + 6.0 * red - 7.5 * blue + 1.0)
    e[~np.isfinite(e)] = np.nan
    return np.clip(e, -1.0, 1.0)


def valid_mask(scl: np.ndarray, *bands: np.ndarray) -> np.ndarray:
    """Pixels with a trusted SCL class and finite reflectance in every band."""
    ok = np.isin(scl, SCL_VALID)
    for b in bands:
        ok &= np.isfinite(b)
    return ok
