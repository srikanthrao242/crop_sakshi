# CropSakshi Python code flow — a guided walkthrough

This document follows **one real run** of the Python ML service from the command you type to the crop answer saved in
the database. Each step shows the actual code (trimmed a little; `...` marks skipped lines), what it does in plain
words, and the Python ideas it uses.

Read [`ML_BASICS.md`](ML_BASICS.md) first if terms such as NDVI, band, cloud mask, feature or model are new to you.

All files are in `CropSakshiML/cropsakshi_ml/`. Line counts are small: the whole service is about 1,300 lines.

---

## 0. The map: who calls whom

```
python -m cropsakshi_ml run --season <id>
│
└─ __main__.py  main()                         read the command, build Settings + CropSakshiClient
   │
   ├─ pipeline.ingest()                        STEP A: images → numbers per field per date
   │   ├─ client.parcels()                     ask the backend which fields to process
   │   ├─ pipeline.clusters()                  group nearby fields into "sites"
   │   └─ for each site:
   │       ├─ stac.search_scenes()             which Sentinel-2 images exist here?
   │       └─ for each image (4 in parallel):
   │           ├─ extract.extract_scene()
   │           │   ├─ extract.read_stack()     download only the small window, all bands
   │           │   ├─ extract.parcel_masks()   which pixels belong to which field
   │           │   └─ extract.parcel_stats()   NDVI etc. per field  (uses indices.py)
   │           ├─ client.upsert_observation()  save "which image" in the database
   │           └─ client.write_features()      save the numbers in the database
   │
   └─ pipeline.predict()                       STEP B: numbers → crop answer per field
       ├─ classify.load_model()                trained model if one exists, else rules
       ├─ client.series()                      read back every field's numbers
       └─ for each field:
           ├─ phenology.compute()              season curve → features
           └─ classify.decide()                features → crop + status (honesty rules)
               ├─ model.predict_proba()
               └─ phenology.harvest_date()
       └─ client.write_predictions()           save answers; backend opens inspection tasks
```

Both steps are wrapped in a **job** (`pipeline._job`), so every run appears on the web page *Administration →
Processing jobs* with its result or its error.

---

## 1. Starting the program — `__main__.py`

You type:

```sh
cd CropSakshiML
export CS_ML_PASSWORD=CropSakshi@2026
.venv/bin/python -m cropsakshi_ml run --season d0000000-0000-4000-8000-000000000010
```

`python -m cropsakshi_ml` runs the file `cropsakshi_ml/__main__.py`.

```python
def main(argv=None) -> int:
    ap = argparse.ArgumentParser(prog="cropsakshi_ml")
    sub = ap.add_subparsers(dest="cmd", required=True)
    for name in ("ingest", "predict", "run"):
        p = sub.add_parser(name)
        p.add_argument("--season", required=True)
        p.add_argument("--village", action="append")
        p.add_argument("--cutoff", type=date.fromisoformat)
        p.add_argument("--reprocess", action="store_true")
    ...
    args = ap.parse_args(argv)
    settings = Settings()
    client = CropSakshiClient(settings.api_url, settings.username, settings.require_password())
    try:
        out = {}
        if args.cmd in ("ingest", "run"):
            out["ingest"] = pipeline.ingest(settings, client, args.season, args.village, args.cutoff, args.reprocess)
        if args.cmd in ("predict", "run"):
            out["predict"] = pipeline.predict(settings, client, args.season, args.village, args.cutoff)
    finally:
        client.close()
    print(json.dumps(out, indent=2, default=str))
```

What happens:

1. **argparse** reads the words you typed. `run` means "do ingest, then predict". `--season` is required.
   `--village` can be given several times (`action="append"` collects them into a list); leave it out to process every
   village your login may see.
2. `Settings()` reads configuration from environment variables (next section).
3. A `CropSakshiClient` is created to talk to the backend.
4. `ingest` then `predict` run; their summaries are printed as JSON at the end.
5. `try ... finally` guarantees `client.close()` runs even if something crashes.

> **Python idea — subcommands.** `ingest`, `predict`, `run`, `train` and `serve` are like separate programs sharing
> one entry point, the same way `git commit` and `git push` share `git`.

---

## 2. Settings — `config.py`

```python
@dataclass(frozen=True)
class Settings:
    api_url: str = field(default_factory=lambda: _env("CS_API_URL", "http://localhost:9100"))
    username: str = field(default_factory=lambda: _env("CS_ML_USER", "ml.operator"))
    password: str | None = field(default_factory=lambda: _env("CS_ML_PASSWORD"))
    stac_url: str = field(default_factory=lambda: _env("CS_STAC_URL", "https://earth-search.aws.element84.com/v1"))
    max_scene_cloud_pct: float = field(default_factory=lambda: float(_env("CS_MAX_SCENE_CLOUD", "70")))
    workers: int = field(default_factory=lambda: int(_env("CS_ML_WORKERS", "4")))
    ...
```

- Every setting comes from an **environment variable** with a sensible default. No password is written in the code;
  you supply it with `export CS_ML_PASSWORD=...`.
- `max_scene_cloud_pct = 70`: images that are more than 70% cloudy over their whole tile are not even considered.
- `workers = 4`: four images are processed at the same time.

> **Python idea — dataclass.** `@dataclass` writes the boring parts of a class (constructor, printing) for you.
> `frozen=True` makes the object read-only after creation, so settings cannot change by accident mid-run.
> `default_factory=lambda: ...` means "compute the default when the object is created", so the environment is read
> at that moment.

---

## 3. Talking to the backend — `client.py`

The Python service **never opens the database**. It calls the same HTTP API as the web and mobile apps.

```python
def _raw(self, path, payload, *, auth=True, envelope=None):
    headers = {"X-AUTH-TOKEN": self._token} if auth and self._token else {}
    response = self._http.post(f"/{path}", json=envelope or {"payload": payload}, headers=headers)
    body = response.json()
    if response.status_code >= 400:
        raise ApiError(response.status_code, body)
    return body if envelope else body["payload"]

def post(self, path, payload):
    if self._token is None:
        self.login()
    try:
        return self._raw(path, payload)
    except ApiError as e:
        if e.status != 401:
            raise
        self._renew()            # session expired: refresh the token once, then retry
        return self._raw(path, payload)
```

- Every request is `POST /<route>` with body `{"payload": ...}` and the login token in the `X-AUTH-TOKEN` header.
- On the first call it logs in as `ml.operator`. If the backend answers **401** (session expired), it refreshes the
  token and retries once.
- Small helper methods give readable names to routes: `client.parcels()` → `ml/parcels`,
  `client.write_features()` → `ml/features/write`, `client.write_predictions()` → `prediction/write`, and so on.

Why this matters: because the ML service logs in like a person, the backend applies the same **permissions, area
scope and audit log** to it.

---

## 4. STEP A — `pipeline.ingest()`: from images to numbers

### 4.1 Decide the date range and wrap everything in a job

```python
def ingest(settings, client, season_id, village_ids, until=None, reprocess=False):
    season = _season(client, season_id)
    start = date.fromisoformat(season["startDate"]) - timedelta(days=PRE_SEASON_DAYS)   # 30 days before
    end = min(date.fromisoformat(season["endDate"]), until or date.today())
    ...
    def body() -> dict:
        ...                                   # the real work, shown below
    return _job(client, "FEATURE_EXTRACTION", params, body)
```

- The image search starts **30 days before the season** so we see the bare field before sowing.
- It ends at the season end or today, whichever is earlier.
- `_job()` tells the backend "a job started", runs `body()`, then reports success with the result, or failure with
  the error text:

```python
def _job(client, type_code, params, body):
    job = client.start_job(type_code, params)
    try:
        result = body()
    except Exception as e:
        client.finish_job(job["id"], False, error=f"{type(e).__name__}: {e}\n...")
        raise
    client.finish_job(job["id"], True, result=result)
    return result | {"jobId": job["id"]}
```

> **Python idea — passing a function.** `body` is a function handed to `_job` as a value. `_job` decides *when* to
> call it, so the start/finish bookkeeping is written once and reused by ingest, predict and the pilot.
> `result | {...}` merges two dictionaries.

### 4.2 Which fields, and which are already done?

```python
parcels = client.parcels(village_ids)
done = set() if reprocess else {(f["sceneId"], f["parcelId"])
                                for f in client.series(season_id, [p["id"] for p in parcels])}
sites = clusters(parcels)
```

- `parcels`: a list of fields, each with an `id` and its boundary as **GeoJSON** (a standard text format for shapes).
- `done`: every (image, field) pair already stored. A re-run skips these, so it only processes new images. This is
  why a crashed run can simply be started again.
- `clusters()` groups fields that are close together:

```python
CLUSTER_DEG = 0.05   # about 5 km

def clusters(parcels):
    groups = defaultdict(list)
    for p in parcels:
        c = shape(p["geojson"]).representative_point()
        groups[(int(c.x // CLUSTER_DEG), int(c.y // CLUSTER_DEG))].append(p)
    return list(groups.values())
```

  Each field's point is dropped into a 5 km grid square; fields in the same square form one **site**. Without this,
  fields in Adilabad and Khammam would force us to download a window covering half the state.

> **Python idea — set and defaultdict.** A `set` answers "have I seen this?" instantly. `defaultdict(list)` creates
> an empty list the first time a key is used, so `.append()` always works. `//` is whole-number division.

### 4.3 For each site: find images, process them in parallel

```python
for n, site in enumerate(sites, 1):
    aoi = _aoi(site)                                             # bounding box of the site's fields
    geoms = [ParcelGeom(p["id"], p["geojson"]) for p in site]
    try:
        scenes = stac.search_scenes(settings.stac_url, settings.stac_collection, aoi, start, end,
                                    settings.max_scene_cloud_pct)
    except Exception as e:
        log.warning("site %d search failed: %s", n, e)            # skip this site; a re-run resumes
        failed_sites.append(n)
        continue
    todo = [s for s in scenes if any((s.scene_id, p.parcel_id) not in done for p in geoms)]
    with ThreadPoolExecutor(max_workers=settings.workers) as pool:
        futures = {pool.submit(extract_scene, s, geoms, aoi): s for s in todo}
        for fut in as_completed(futures):
            scene = futures[fut]
            try:
                rows = fut.result()
            except Exception as e:                               # one bad image must not sink the season
                failed.append(scene.scene_id)
                continue
            observations[scene.scene_id] = client.upsert_observation({...scene id, date, cloud %, link...})
            written += client.write_features([r | {"observationId": observations[scene.scene_id]} for r in rows])
```

- **AOI** (area of interest) = the smallest rectangle around the site's fields.
- `todo` keeps only images that still have at least one unprocessed field.
- `ThreadPoolExecutor` runs `extract_scene` for **4 images at the same time**. Most of the time is spent waiting
  for downloads, so doing four at once is roughly four times faster.
- `as_completed` hands back each result as soon as it finishes, in whatever order.
- For each finished image: save **which image** it was (`upsert_observation`), then save the **per-field numbers**
  (`write_features`), linked to that image.
- Errors are caught per site and per image and logged; the run carries on.

> **Python idea — list comprehension.** `[s for s in scenes if ...]` builds a new list in one line: "every `s` in
> `scenes` that passes the test". `any(...)` is True if at least one item is True.

---

## 5. Finding images — `stac.py`

```python
def search_scenes(stac_url, collection, aoi, start, end, max_cloud_pct):
    def run():
        client = Client.open(stac_url)
        search = client.search(collections=[collection], bbox=list(aoi),
                               datetime=f"{start.isoformat()}/{end.isoformat()}",
                               query={"eo:cloud_cover": {"lt": max_cloud_pct}}, max_items=500)
        return list(search.items())
    scenes = []
    for item in with_retry(run):
        if any(b not in item.assets for b in BANDS):
            continue
        scenes.append(Scene(scene_id=item.id, acquired_at=item.datetime, cloud_cover_pct=...,
                            bands={b: _band(item.assets[b], _offset_not_needed(item.properties)) for b in BANDS}, ...))
    return pick_per_day(scenes, aoi)
```

- The search asks the free **Earth Search** catalogue: "Sentinel-2 L2A images touching this rectangle, between these
  dates, less than 70% cloudy".
- Each result (`item`) has **assets**: links to one file per band. We need six: blue, green, red, nir, swir16 and
  scl (the cloud mask). Items missing any are skipped.
- `with_retry(run)` tries up to 4 times, waiting 5, 10, then 20 seconds between tries, because public servers
  sometimes drop connections.
- `pick_per_day()`: neighbouring satellite tiles overlap, so one pass can appear twice. It keeps one image per day,
  preferring the tile that fully covers our area, then the least cloudy.

**The offset trap (a real bug we fixed).** Raw pixel values are whole numbers ("digital numbers"). To get
reflectance we multiply by a **scale** (0.0001) and add an **offset**. Newer images list an offset of −0.1, but Earth
Search has often already applied it. Applying it twice made red light negative and NDVI stuck at 1.0 everywhere.
`_offset_not_needed()` checks the catalogue's flag and the image's processing version and sets the offset to 0 when
it is already applied:

```python
def _offset_not_needed(props):
    if props.get("earthsearch:boa_offset_applied"):
        return True
    return float(props.get("s2:processing_baseline") or "0") < 4.0   # older images never had an offset
```

---

## 6. Reading pixels for each field — `extract.py`

`extract_scene()` does three things for one image: read the window, find each field's pixels, compute numbers.

### 6.1 `read_stack()` — download only the small window

```python
with rasterio.open(scene.bands["nir"].href) as ref:
    to_crs = Transformer.from_crs("EPSG:4326", ref.crs, always_xy=True)
    xs, ys = to_crs.transform([aoi[0], aoi[2], aoi[0], aoi[2]], [aoi[1], aoi[1], aoi[3], aoi[3]])
    win = from_bounds(min(xs) - 20, min(ys) - 20, max(xs) + 20, max(ys) + 20, ref.transform)
    ...
dn = {b: load(scene.bands[b], Resampling.nearest) for b in ("blue", "green", "red", "nir", "swir16", "scl")}
refl = {b: indices.reflectance(dn[b], scene.bands[b].scale, scene.bands[b].offset) for b in (...)}
```

- Our rectangle is in latitude/longitude (**EPSG:4326**). The image uses metres in its own map projection (for
  Telangana, **UTM zone 44N**). `Transformer` converts our corners into the image's coordinates.
- `from_bounds` turns that rectangle (plus 20 m margin) into a **window**: "rows 5,120 to 5,180, columns 830 to
  910". Because the files are **COGs**, rasterio downloads only those pixels over HTTP, not the 100+ MB file.
- Every band is read onto the same 10 m grid. The 20 m bands (swir16, scl) are stretched with `nearest`
  resampling, which copies each value rather than blending classes like "cloud" and "water".
- `indices.reflectance()` converts digital numbers to reflectance and turns "no data" (0) into **NaN**
  ("not a number"), so it is ignored in averages.

### 6.2 `parcel_masks()` — which pixels belong to which field

```python
EDGE_BUFFER_M = -10.0      # shrink one 10 m pixel inwards

geom = shapely.transform(shape(p.geojson), to_crs)          # field outline in the image's metres
inner = geom.buffer(EDGE_BUFFER_M)                            # shrink by 10 m
use = inner if not inner.is_empty else geom                   # tiny field? use the full outline
mask = geometry_mask([mapping(use)], out_shape=shape_hw, transform=transform, invert=True)
```

- A **mask** is a True/False grid the same size as the image window: True where the pixel is inside the field.
- The outline is shrunk by 10 m first, because edge pixels mix the field with bunds, roads and the neighbour's crop.
- A field too small to survive shrinking falls back to its full outline (and is flagged `edgeBufferSkipped`).

### 6.3 `parcel_stats()` — the numbers for one field

```python
nd = indices.ndvi(stack.red, stack.nir)
interior = int(mask.sum())
ok = mask & indices.valid_mask(stack.scl, stack.red, stack.nir, stack.green, stack.swir16, stack.blue)
valid = int(ok.sum())
cloud_fraction = 1.0 - valid / interior if interior else 1.0
...
v = nd[ok]
return {
    "qualityOk": valid >= MIN_VALID_PIXELS and cloud_fraction <= MAX_CLOUD_FRACTION,   # >= 4 pixels, <= 30% cloud
    "ndviMedian": _r4(np.nanmedian(v)),
    "ndviMean": ..., "ndviP10": ..., "ndviP90": ..., "ndviStd": ...,
    "extra": {"lswiMean": _r4(np.nanmean(lw)), "waterFraction": round(water, 4)},
    ...
}
```

- `ok` = inside the field **and** clear (cloud-mask class 4 vegetation, 5 bare soil or 6 water) **and** valid in
  every band.
- `nd[ok]` picks just those pixels' NDVI values.
- We keep the **median**, because one odd pixel (a tree, a shed) barely moves it, whereas it would drag the mean.
- `qualityOk` is False when fewer than 4 clear pixels remain or more than 30% of the field is cloudy. Such rows are
  stored for transparency but ignored later.
- `waterFraction`: the share of clear pixels the cloud mask labelled as water, a possible sign of a flooded paddy.

> **Python idea — numpy masks.** `mask.sum()` counts the Trues. `a & b` combines two True/False grids pixel by
> pixel. `array[mask]` returns only the values where the mask is True. That is how a whole field is processed
> without writing a loop over pixels.

### 6.4 The formulas — `indices.py`

```python
SCL_VALID = (4, 5, 6)         # vegetation, bare soil, water. Excludes cloud, shadow, cirrus, snow, no-data.

def _normalised_difference(a, b):
    nd = (a - b) / (a + b)
    nd[~np.isfinite(nd)] = np.nan             # division by zero → NaN
    return np.clip(nd, -1.0, 1.0)

def ndvi(red, nir):    return _normalised_difference(nir, red)
def lswi(nir, swir16): return _normalised_difference(nir, swir16)
```

NDVI and LSWI are the same "normalised difference" formula applied to different bands. Water (class 6) is
deliberately kept as "clear": a flooded paddy field is exactly what we want to see.

---

## 7. STEP B — `pipeline.predict()`: from numbers to a crop answer

```python
def predict(settings, client, season_id, village_ids, cutoff=None, model=None):
    season = _season(client, season_id)
    start, end = date.fromisoformat(season["startDate"]), date.fromisoformat(season["endDate"])
    cutoff = min(cutoff or date.today(), end)
    model = model or classify.load_model(settings.model_dir)
    client.register_model({...name, version, isExperimental...})

    def body():
        parcels = client.parcels(village_ids)
        by_parcel = defaultdict(list)
        for f in client.series(season_id, [p["id"] for p in parcels]):
            by_parcel[f["parcelId"]].append(f)
        records = [classify.decide(model, compute(by_parcel.get(p["id"], []), start, end, cutoff),
                                   parcel_id=p["id"], season_id=season_id, cutoff=cutoff,
                                   is_illustrative=bool(p["isDemo"]))
                   for p in parcels]
        res = client.write_predictions(records)
        ...
    return _job(client, "PREDICTION", params, body)
```

- **cutoff**: "use only images up to this date". It lets us ask "what would we have said on 15 August?" — the
  basis for the "ready within weeks of sowing" claim.
- `load_model()` uses the newest trained model in `CropSakshiML/models/` if one exists, otherwise the rules model.
- The model is **registered** with the backend so every prediction records which model and version produced it.
- `client.series()` reads back everything stored in Step A; `by_parcel` groups it per field.
- For each field: `compute()` (phenology) then `decide()` (crop + status). One line, one list of records.
- `write_predictions()` saves them. The backend opens **inspection tasks** for `NEEDS_REVIEW` and
  `INSUFFICIENT_DATA` answers.

---

## 8. The season curve — `phenology.compute()`

Input: every stored row for **one** field. Output: a `Phenology` object holding ~18 features and a yes/no
"sufficient".

```python
for s in series:
    if s.get("sourceCode") == "S1_RTC":                       # radar row
        radar.append((day, float(s["vvMeanDb"])))
        continue
    if not s.get("qualityOk") or s.get("ndviMedian") is None:  # cloudy / unusable optical row
        continue
    pts.append(Point(day, float(s["ndviMedian"]), extra.get("lswiMean"), extra.get("waterFraction"), ...))
pts.sort(key=lambda p: p.day)
```

Each usable image becomes a `Point(day, ndvi, lswi, water)`, where `day` counts days since the season start
(1 June = day 0). Then the features:

| Feature | How it is computed | Meaning |
| --- | --- | --- |
| `ndvi_max`, `ndvi_max_day` | highest NDVI and its day | how green, and when |
| `ndvi_early` / `mid` / `late` | average NDVI in days 0–60 / 61–120 / 121+ | Jun–Jul / Aug–Sep / Oct–Nov |
| `green_days` | NDVI joined day by day (`np.interp`), days ≥ 0.45 counted | season length |
| `greenup_day` | first day NDVI ≥ 0.35 | when the crop came up |
| `flood_score` | largest (LSWI − NDVI) in days −15 to 90 while NDVI < 0.5 | water showing through a sparse crop |
| `water_max` | largest water fraction in days −15 to 90 | flooded field signs |
| `s1_min_vv_db`, `s1_vv_rise_db` | darkest radar reading by day 110, and the rise within 75 days after | radar flooding then growth |

```python
days = np.arange(in_season[0].day, in_season[-1].day + 1)
daily = np.interp(days, [p.day for p in in_season], nd)       # fill the gaps between images with straight lines
feats["green_days"] = float(np.sum(daily >= GREEN_NDVI))
```

`np.interp` joins the dots: with images on day 70 (0.55) and day 100 (0.72), day 85 gets 0.635. Then we simply count
the days above 0.45.

**When it refuses to guess:**

```python
if season_days < MIN_SEASON_DAYS:            # fewer than 75 days of season seen
    reason = f"Only {season_days} days of the season observed (need 75)"
elif len(in_season) < MIN_OBS:               # fewer than 3 clear images
    reason = f"{len(in_season)} cloud-free observations (need 3)"
elif not mid and not late:
    reason = "No cloud-free observation after July"
```

Any reason → `sufficient = False` → the field will be stored as `INSUFFICIENT_DATA` with that reason, never a guess.

---

## 9. From features to a crop — `classify.py`

### 9.1 The rules model, explained through one helper

```python
def _s(x, centre, width):
    """~0 well below centre, ~1 well above. Missing value = 0.5 (no evidence either way)."""
    if x is None or math.isnan(x):
        return 0.5
    return 1.0 / (1.0 + math.exp(-(x - centre) / width))
```

`_s` is a **soft yes/no**. Instead of a hard rule "NDVI above 0.55 → yes", it returns a value between 0 and 1 that
rises smoothly around the centre. For `_s(ndvi_late, 0.45, 0.05)`:

| ndvi_late | 0.35 | 0.40 | 0.45 | 0.50 | 0.55 | 0.70 |
| --- | --- | --- | --- | --- | --- | --- |
| `_s` | 0.12 | 0.27 | 0.50 | 0.73 | 0.88 | 0.99 |

The rules then combine these soft answers by multiplying ("and") and subtracting from 1 ("not"):

```python
fallow  = _s(-f["ndvi_max"], -0.38, 0.04)                 # never got green (peak below ~0.38)
veg     = 1.0 - fallow
flooded = max(optical_and_radar_flood_evidence) or 0.5    # simplified
paddy   = veg * flooded * _s(f["ndvi_max"], 0.55, 0.05)   # green AND flooded early
upland  = veg * (1.0 - flooded)                           # green AND NOT flooded
long_season = _s(f["green_days"], 100, 12)
green_late  = _s(f["ndvi_late"], 0.45, 0.05)
cotton  = upland * green_late * (0.5 + 0.5 * long_season)           # still green in Oct–Nov, long season
maize   = upland * (1 - green_late) * _s(f["ndvi_max"], 0.55, 0.05) * (0.5 + 0.5 * (1 - long_season))
other   = upland * 0.25 + veg * 0.05
total   = paddy + cotton + maize + fallow + other
return {crop: value / total for crop, value in raw.items()}          # scale so they add up to 1
```

Dividing by the total turns the scores into **probabilities** that add up to 100%.

### 9.2 A worked example (real output of the code)

A made-up cotton-like field with 7 clear images (days after 1 June, NDVI, LSWI):
(5, 0.18, 0.02), (40, 0.30, 0.05), (70, 0.55, 0.20), (100, 0.72, 0.30), (125, 0.78, 0.28), (150, 0.70, 0.22),
(170, 0.62, 0.18). Running the real `compute()` and `RulesModel` gives:

| Feature | Value | Why |
| --- | --- | --- |
| `ndvi_max` / `ndvi_max_day` | 0.78 / day 125 | greenest image, early October |
| `ndvi_early` / `mid` / `late` | 0.24 / 0.635 / 0.70 | still very green after day 120 |
| `green_days` | 113 | days ≥ 0.45 after joining the dots |
| `greenup_day` | 46 | NDVI passed 0.35 in mid-July |
| `flood_score` | −0.16 | LSWI never exceeded NDVI early: no water |
| `water_max` | 0.0 | no water pixels |

| Crop | Probability |
| --- | --- |
| Cotton | 72.5% |
| Other | 25.2% |
| Paddy | 1.9% |
| Maize | 0.3% |
| Fallow | 0.0% |

Result stored: `PROVISIONAL COTTON, confidence 0.7253, expected harvest 2026-12-03`, with the reason
*"Experimental phenology rules: peak NDVI 0.78 on day 125, 113 green days; 7 clear scenes; harvest expected
~2026-12-03"*. It is PROVISIONAL, not PREDICTED, because the rules model is experimental.

### 9.3 `decide()` — the honesty layer

```python
PREDICT_MIN_CONFIDENCE = 0.60
PREDICT_MIN_MARGIN = 0.15

def decide(model, ph, *, parcel_id, season_id, cutoff, is_illustrative):
    if not ph.sufficient:
        return base | {"cropCode": None, "statusCode": "INSUFFICIENT_DATA", "statusReason": ph.reason}
    probs = model.predict_proba(ph)
    ranked = sorted(probs.items(), key=lambda kv: kv[1], reverse=True)
    (top, p1), p2 = ranked[0], ranked[1][1]
    if model.meta.experimental:
        status = "PROVISIONAL"
    elif p1 >= PREDICT_MIN_CONFIDENCE and p1 - p2 >= PREDICT_MIN_MARGIN:
        status = "PREDICTED"
    else:
        status = "NEEDS_REVIEW"
    harvest, observed = harvest_date(ph, top)
    return base | {"cropCode": top, "confidence": round(p1, 4), "probabilities": {...},
                   "statusCode": status, "statusReason": reason, "expectedHarvestDate": ...}
```

- Not enough data → **no crop at all**.
- Experimental model → **PROVISIONAL** whatever its confidence.
- Trusted model → **PREDICTED** only if the top crop is ≥ 60% **and** at least 15 points ahead of the second.
  (60% vs 50% is too close to call.)
- Otherwise **NEEDS_REVIEW** → an officer is asked to inspect.

### 9.4 Expected harvest date — `phenology.harvest_date()`

```python
DAYS_PEAK_TO_HARVEST = {"PADDY": 35, "MAIZE": 40, "COTTON": 60, "REDGRAM": 60}

threshold = peak - 0.5 * max(peak - base, 0.2)          # half-way down from the peak
for prev, cur in zip(pts[i_peak:], pts[i_peak + 1:]):    # walk forward from the peak
    if cur.ndvi < threshold:
        return start + timedelta(days=(prev.day + cur.day) // 2), True      # observed drop
return start + timedelta(days=pts[i_peak].day + DAYS_PEAK_TO_HARVEST.get(crop, 40)), False   # estimate
```

If an image after the peak shows NDVI fallen below half-way, the harvest is placed between that image and the one
before (**observed**). Otherwise it is estimated as peak date + typical days for that crop. In the example: no drop
yet (0.62 is above the 0.48 threshold), so 125 + 60 days from 1 June = 3 December. Procurement planning adds up
these dates per week.

---

## 10. Training a real model — `train.py` (when labels exist)

Run with `python -m cropsakshi_ml train`. Flow:

```
pipeline.train_model()
├─ client.labels()                 officer/supervisor-verified crops (the "answers")
├─ client.series()                 the same stored numbers for those fields
├─ train.build_training_set()      compute() each field → X (features), y (crop), groups (village)
├─ train.train()
│   ├─ check_trainable()           ≥ 15 fields per crop and ≥ 3 villages, else NotEnoughLabels
│   ├─ cross_val_predict(GroupKFold by village)   honest score on unseen villages
│   ├─ experimental = macroF1 < 0.80 or any recall < 0.60
│   └─ est.fit(X, y)               final model on all labels
├─ train.save()                    models/cropsakshi-rf-<version>.joblib
└─ client.register_model()         with its metrics, visible on the Processing jobs page
```

```python
est = RandomForestClassifier(n_estimators=300, min_samples_leaf=2, class_weight="balanced", random_state=42)
folds = min(5, len(set(g.tolist())))
pred = cross_val_predict(est, X, y, cv=GroupKFold(n_splits=folds), groups=g)
macro_f1 = f1_score(y, pred, labels=classes, average="macro")
min_recall = min(report[c]["recall"] for c in classes)
experimental = macro_f1 < RELEASE_MACRO_F1 or min_recall < RELEASE_MIN_RECALL
est.fit(X, y)
```

- **X** is a table: one row per verified field, one column per feature (the same 18 features as prediction).
  **y** is the list of true crops. **groups** is each field's village.
- `n_estimators=300`: 300 decision trees vote.
- `class_weight="balanced"`: a rare crop is not ignored just because paddy has many more examples.
- `random_state=42`: fixes the randomness so training twice gives the same model.
- `cross_val_predict(... GroupKFold ...)`: every field gets a prediction from a model that never saw its village.
  Comparing those with the true crops gives the honest score.
- Only after scoring is the final model trained on everything (`est.fit`).
- The model file stores the feature names; `TrainedModel` refuses to load a file trained on different features.

Today this step stops with `NotEnoughLabels`, by design: there are no real field-verified labels yet.

---

## 11. The real-data pilot — `realdata/` (how it differs)

`python -m cropsakshi_ml.realdata pilot` estimates crop **area for a whole mandal** and compares it with official
figures. It reuses the same phenology and rules, but on a grid instead of fields (`realdata/grid.py`):

```
estimate(mandal outline, season)
├─ stac.search_scenes() + _dominant_tile()      Sentinel-2 images, one tile
├─ for each image (parallel): read_stack()      same window reading as section 6
│   └─ the first image also:
│       ├─ "inside the mandal" mask
│       └─ cropland_mask()                      ESA WorldCover class 40 = cropland
│   └─ _block(): cut the window into 100 m × 100 m cells (10 × 10 pixels = 1 ha)
│       per cell: median NDVI, mean LSWI, water fraction, "enough clear pixels?"
├─ s1.search() + s1.read_on_grid()              radar VV per date, averaged per cell, converted to dB
└─ for each cropland cell:
    ├─ build the same series rows as a field would have
    ├─ phenology.compute() → model.predict_proba() → most likely crop
    └─ add 1 ha to that crop, and to its harvest week
```

```python
def _block(a, k):
    """(H, W) -> (H/k, W/k, k*k): reshape the pixel grid into k×k blocks."""
    h, w = a.shape[0] // k * k, a.shape[1] // k * k
    return a[:h, :w].reshape(h // k, k, w // k, k).swapaxes(1, 2).reshape(h // k, w // k, k * k)
```

`_block` is a numpy trick: it reshapes a grid of pixels into a grid of cells, each holding its 100 pixels in a list,
so one `np.nanmedian(..., axis=2)` gives every cell's median at once, with no Python loop over a million pixels.

The totals are sent to `stats/area-estimate/write` and shown on the web page *Satellite area vs official
statistics*.

---

## 12. Debugging tips

| Want to see | Do this |
| --- | --- |
| Progress of a run | the log lines: `site 3/89: 5 parcels, 28 scenes, 28 to process` |
| What a run produced | web: *Administration → Processing jobs* (result or error per job) |
| One field's stored numbers | web: *Parcels* → pick a parcel → NDVI chart and table |
| How the code behaves on small inputs | `cd CropSakshiML && .venv/bin/pytest -v` (tests in `tests/test_core.py`) |
| Try a function by hand | `.venv/bin/python` then `from cropsakshi_ml.indices import ndvi` etc. |
| Re-do already-processed images | add `--reprocess` to `ingest` or `run` |
| Ask "what would we have said earlier?" | `predict --cutoff 2026-08-15` |
