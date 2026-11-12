"""Spectral indices and Sentinel-2 L2A pixel quality. Pure numpy, unit-tested without network access."""
from __future__ import annotations

import numpy as np

# Sentinel-2 Scene Classification Layer classes we trust for crop analysis:
# 4 = vegetation, 5 = not vegetated (bare soil), 6 = water (flooded paddy must stay in!).
# Excluded: 0 no data, 1 saturated, 2 dark/topographic shadow, 3 cloud shadow, 7 unclassified,
# 8/9 cloud medium/high probability, 10 thin cirrus, 11 snow.
SCL_VALID = (4, 5, 6)
SCL_WATER = 6


# HLS v2 Fmask bits: 0 cirrus, 1 cloud, 2 adjacent to cloud/shadow, 3 cloud shadow, 4 snow/ice, 5 water; 255 = fill.
FMASK_FILL = 255


def fmask_to_scl(fmask: np.ndarray) -> np.ndarray:
    """Translate HLS Fmask bit flags into the Sentinel-2 SCL classes the rest of the pipeline understands:
    fill -> 0 (no data), cirrus/cloud/adjacent -> 9 (cloud), shadow -> 3, snow -> 11, water -> 6, else 4 (clear)."""
    f = fmask.astype(np.int32)
    out = np.full(f.shape, 4, dtype=np.uint8)
    out[(f & 0b100000) != 0] = SCL_WATER
    out[(f & 0b010000) != 0] = 11
    out[(f & 0b001000) != 0] = 3
    out[(f & 0b000111) != 0] = 9
    out[f == FMASK_FILL] = 0
    return out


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
