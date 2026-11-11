# CropSakshi ML and Satellite Data — A Beginner's Guide

Nov 9, 2026 · Srikanth · Online copy: https://claude.ai/artifact/E9X6zuPzQRHXQQrkn39zRo

CropSakshi's Python code (`CropSakshiML/`) looks at free satellite pictures of each field across a season, turns them into a few numbers, and guesses which crop is growing. This guide explains every idea and term behind that, assuming no machine learning (ML) or satellite background.

Read it in order once.

Part 1 covers the ideas: images, greenness, clouds, radar, the crop season curve, ML and how to judge a model.

Part 2 walks through the Python files in the order they run.

Part 3 explains, in plain words, what went wrong in the Peddapalli test and why. The glossary at the end is for looking things up later.

## Part 1 — Satellite images and the greenness score

A satellite image is a grid of pixels, and each pixel holds many numbers, one per slice of light. Comparing two of those slices gives a "greenness score" that tells healthy crop from bare soil.

### What a satellite image really is

A phone photo stores 3 numbers per pixel: red, green and blue. The **Sentinel-2** satellite stores about 13 numbers per pixel, one per **band**. A band is a slice of the light spectrum. Some bands are colours our eyes cannot see, such as **near-infrared (NIR)**.

- Each pixel covers a **10 m × 10 m** square of ground. A 1-acre field (about 4,000 m²) is roughly 40 pixels.
- Sentinel-2 photographs the same place about **every 5 days**. That repeat is called the **revisit**.
- The images are free for anyone. Through a season we get a series of pictures of each field, like a time-lapse.

### Why near-infrared matters: NDVI

Healthy leaves **absorb red light** to power photosynthesis, and **strongly reflect near-infrared**. Bare soil reflects both about equally. So for every pixel we compute one number:

```
NDVI = (NIR − Red) / (NIR + Red)
```

NDVI (Normalised Difference Vegetation Index) is a **greenness score**. It is the single most important term in this project.

| What is on the ground | Typical NDVI |
| --- | --- |
| Water | below 0 |
| Bare soil | 0.1 to 0.2 |
| Young crop | 0.3 to 0.5 |
| Dense, healthy crop | 0.6 to 0.9 |

**LSWI** (Land Surface Water Index) is a similar score that uses a short-wave infrared band (**SWIR**) instead of red. SWIR reacts to water in soil and leaves, so a flooded paddy field shows a high LSWI early in the season.

## Clouds, and radar that sees through them

Sentinel-2 uses sunlight, so clouds hide the ground. Sentinel-1 radar makes its own signal and sees through clouds, but it measures something different.

### Clouds and the cloud mask

Telangana is cloudy on most days of the monsoon, June to September, which is exactly when Kharif crops are sown. Every Sentinel-2 image comes with a **scene classification layer (SCL)**. The SCL labels each pixel as cloud, cloud shadow, vegetation, bare soil, water and so on. The code keeps only the "clear" labels (vegetation, bare soil, water) and throws away the rest. That labelling is called a **cloud mask**.

### Radar: Sentinel-1

**Sentinel-1** sends out a microwave signal and measures how much of it bounces back. That returned signal is called **backscatter**, and its strength is given in **decibels (dB)**, where more negative means weaker. Microwaves pass straight through clouds.

| Surface | What the radar sees | Typical value |
| --- | --- | --- |
| Calm water (a flooded field) | The water acts like a mirror and bounces the signal away: very dark | about −20 dB |
| Growing crop | Leaves and stems scatter the signal back: brighter | −15 to −8 dB |

**VV** and **VH** are two versions of the same measurement, sent and received with the wave oriented differently (called **polarisation**). For this project, treat them as two related brightness readings.

The catch: in the area we tested, the radar passes only **once every 12 days** from the same direction. A flooded stage that lasts a few days can fall between two passes.

## The crop's season curve (phenology)

Plot one field's NDVI over the season and you get a hill: low at sowing, rising as the crop grows, peaking, then falling at harvest. Each crop draws a differently shaped hill, and that shape is what lets us tell crops apart.

**Phenology** means the shape and timing of that hill: when the crop came up, when it peaked and when it was harvested.

| Crop | What its season looks like from space |
| --- | --- |
| Paddy (rice) | Starts as a **flooded** field (water shows first), then turns green; harvested around November |
| Cotton | Long season; stays green into December and January while it is picked |
| Maize | Shorter season; peaks and is harvested earlier |

Schematic of a Kharif season (shapes only, not measured data):

```
greener |          MMMM       CCCCCCCCCCCC
        |        MM    M  CCC   PPPP       CCC
        |      MM     CCMM    PP    P         CC
        |    MM    CCC    M  P       P          C
        |  MM   CCC        MP         P          C
bare    |MCCCPPPPPPPPPPPPPPP M         P          C
        +----+----+----+----+----+----+----+----+
        Jun  Jul  Aug  Sep  Oct  Nov  Dec  Jan
                [paddy flooded ]
          [ monsoon clouds hide most optical images ]

P = paddy (water first, harvest Nov)   C = cotton (green into Jan)   M = maize (earlier, shorter)
```

Paddy and cotton overlap through September to November; the flooded stage that separates them falls in the cloudy months.

### Features: turning the hill into a few numbers

A computer cannot "look" at a hill the way we do, so we describe each field's hill with a handful of numbers called **features**:

- **Start of season:** the date NDVI began rising.
- **Peak value:** how green it got (highest NDVI).
- **Peak date:** when it was greenest.
- **Season length:** how many days it stayed green.
- **Flooding signs:** high LSWI or water early on (optical), or a very dark radar reading followed by a rise (radar).
- **Expected harvest date:** when NDVI dropped, or an estimate from the peak date (used for procurement planning).

Every later step (rules, ML models, procurement) works only with these numbers, never with the raw pictures.

## What machine learning means here

Machine learning means the computer learns the rules from examples, instead of a person writing them by hand. We give it many fields whose crop we already know, and it works out which feature patterns go with which crop.

| Term | Meaning in CropSakshi |
| --- | --- |
| Feature | One number describing a field, for example peak NDVI or season length |
| Label | The true crop of a field, known because an officer visited it ("this is paddy") |
| Training | Showing the computer thousands of feature-and-label examples so it finds the pattern itself |
| Model | The result of training: give it a field's features, it returns a crop |
| Prediction | The model's answer for a field nobody has visited |
| Probability (confidence) | How sure the model is, for example 70% paddy, 25% cotton, 5% maize |

### Random Forest

The algorithm we use is a **Random Forest**. It builds hundreds of small **decision trees**, each a chain of yes/no questions such as "Is peak NDVI above 0.6?" and "Was there flooding early?". Every tree votes for a crop, and the share of votes becomes the probability.

### Rules model versus trained model

We do not have labels yet, because nobody has visited real fields for us. So the system currently uses a **rules model**: if-then logic written from farming knowledge, such as "flooded early, then green later, means paddy". It is marked **experimental**, so its answers are only ever stored as **PROVISIONAL**.

Once officers have verified enough real fields, the same features feed a **trained model** that learns the patterns from those labels. The Peddapalli test (Part 3) shows why that step matters.

## How we check whether a model is good

A model is judged only on fields it never saw during training, and CropSakshi only trusts it if it scores well on whole villages it never saw.

| Measure | Question it answers | Example |
| --- | --- | --- |
| Accuracy | What share of fields did it get right? | 90 of 100 fields correct = 90% |
| Recall (per crop) | Of all the real paddy fields, what share did it catch? | 40 of 50 paddy fields found = 80% paddy recall |
| Precision (per crop) | Of the fields it called paddy, what share really were paddy? | 40 of 45 called paddy were paddy = 89% |
| F1 | One score balancing recall and precision | High only when both are high |
| Macro-F1 | The F1 of each crop, averaged | A rare crop counts as much as a common one |

### Cross-validation, grouped by village

**Cross-validation** splits the labelled fields into parts. The model trains on some parts and is tested on the part it did not see, and this repeats until every part has been the test once.

Neighbouring fields look alike: same soil, same rain, same sowing week. If one village's fields sit in both the training and the test part, the score looks better than reality. So CropSakshi holds out **whole villages** at a time (**GroupKFold** in the code). That matches real use, where the model meets villages it has never seen.

CropSakshi's bar for trusting a trained model: macro-F1 of at least 0.80, and at least 60% recall for every crop. Below that, the model stays experimental.

## Part 2 — The Python code, step by step

One run goes from "which fields?" to "save a crop answer for each field" in ten steps. All files are in `CropSakshiML/cropsakshi_ml/`.

### The files, in the order they run

| Step | File | What it does |
| --- | --- | --- |
| 1 | `client.py` | Logs in to the CropSakshi backend and asks for the parcels (field boundaries) to process |
| 2 | `stac.py`, `s1.py` | Searches the free image catalogues for Sentinel-2 and Sentinel-1 images over those fields |
| 3 | `extract.py` | Downloads only the small window of each image that covers the fields |
| 4 | `indices.py` | Computes NDVI and LSWI, and applies the cloud mask |
| 5 | `extract.py` | Summarises each field to one NDVI value per date |
| 6 | `client.py` | Sends those values to the backend, which stores them in the database |
| 7 | `phenology.py` | Builds each field's season curve and turns it into features |
| 8 | `classify.py` | Turns features into crop probabilities (rules model or trained model) |
| 9 | `classify.py` | `decide()`: confident, unsure, or not enough data? |
| 10 | `pipeline.py` | Saves predictions and opens inspection tasks for unsure fields |

### What each file is for

- **`config.py`** — Settings: the backend address, the login, and how many downloads run in parallel.
- **`client.py`** — Talks to the Scala backend over HTTP. The Python code never touches the database directly. It logs in like any user, so permissions and the audit log apply to it too.
- **`stac.py`** — **STAC** (SpatioTemporal Asset Catalog) is a standard search engine for satellite images. We ask for "Sentinel-2 images over this area, June to November, under a set cloud percentage" and get back a list of images with download links, keeping one image per day.
- **`s1.py`** — The same search for Sentinel-1 radar, from Microsoft's Planetary Computer. Its download links expire after about an hour, so each one is refreshed just before it is read.
- **`extract.py`** — The images are **COGs** (Cloud-Optimised GeoTIFFs), a format that lets us download just the rectangle over our fields instead of a huge file. That is why a laptop can do this. For each field it takes the pixels inside the boundary, shrunk inward by 10 m so edge pixels (bunds, roads, neighbours) do not mix in, drops cloudy pixels, and keeps the **median** NDVI: one number per field per date.
- **`indices.py`** — The small formulas: NDVI, LSWI, and which cloud-mask labels count as clear.
- **`phenology.py`** — Takes one field's dated NDVI and radar values and computes the features from the season-curve section, including the expected harvest date. If there are too few clear dates, it says **insufficient data** instead of guessing.
- **`classify.py`** — `RulesModel` is the hand-written logic; `TrainedModel` loads a real trained model once one exists. `decide()` is the honesty layer, shown in the table below.
- **`train.py`** — Fetches officer-verified labels, trains a Random Forest, and tests it village by village. It refuses to train with fewer than 15 examples per crop or fewer than 3 villages.
- **`pipeline.py`** — The manager that runs the steps in order, records each run as a **job** (visible on the web's Processing jobs page), and carries on when a single image fails.
- **`app.py`, `__main__.py`** — Two ways to start it: from the terminal (`python -m cropsakshi_ml run ...`), or as a small web service (FastAPI) the backend could call.

### The honesty layer: `decide()`

| Situation | Status stored | Crop stored? |
| --- | --- | --- |
| Too few clear observations | INSUFFICIENT_DATA | No; a field visit is requested |
| Model is experimental (the rules model) | PROVISIONAL | Yes, labelled provisional |
| Confidence at least 60% and clearly ahead of the second choice | PREDICTED | Yes |
| Anything else | NEEDS_REVIEW | Yes, plus an inspection task |

A prediction never becomes the official crop record by itself. It only asks the farmer or an officer to confirm.

### The real-data pilot: `realdata/`

- **`sources.py`** reads the downloaded files: Survey of India village boundaries, research field boundaries, and the official crop-area spreadsheets. The village file uses a different **map projection** (a way of flattening the round Earth onto a flat map), so it is converted to ordinary latitude and longitude.
- **`grid.py`** runs the mandal accuracy check. We have no boundaries for most fields in a mandal, so it covers the mandal with **1-hectare squares (cells)**, skips squares that are not farmland according to the ESA **WorldCover** land-cover map, runs the same season-curve and rules logic on every square, and adds up hectares per crop to compare with the official figures.
- **`simulate.py`** creates **fake insurance claims** with known, deliberate mistakes, so the insurance check has something to catch. Every one is marked SIMULATED.

## Part 3 — What went wrong in Peddapalli, in plain words

The code found the right amount of farmland but called almost all paddy "cotton". The fix is a model trained on real, field-verified examples, not more hand-tuned rules.

We tested on Sulthanabad mandal, Kharif 2018, and compared with the government's published figures.

|  | Satellite estimate | Official figure |
| --- | --- | --- |
| Total cropped area | 13,271 ha | 11,448 ha (+16%) |
| Paddy | 2 ha | 8,746 ha |
| Cotton | 11,114 ha | 2,647 ha |

**Why it happened**

1. From August to November, paddy and cotton are both green, so their season curves look alike.
2. The real difference is **water at the start** for paddy. But clouds hid the optical satellite from mid-June to early September, exactly the flooding period.
3. We added radar, which sees through clouds. It still showed open water on only a small share of the land, while the official figure implies about 76% of cropped area was paddy. The flooded stage is short, the radar passes only every 12 days, and small fields blur together inside a 1-hectare square.
4. The hand-written rules therefore could not tell the two crops apart.

**Why we did not just adjust the rules**

We could have nudged the thresholds until the numbers matched the official figure. That is "fitting to the answer": it would look right here and be wrong in the next mandal.

**The fix**

A trained model that learns from real labelled fields can use subtler patterns across the whole radar and greenness curve. That is the standard approach in crop mapping, and it is why the CropSakshi app collects officer verifications: every verified field becomes a training example.

## Where the satellite images are stored, and when they are downloaded

We do not store satellite images at all. They stay on the providers' public cloud storage. During a run, the code reads only the small window over our fields straight into memory, computes the numbers, and discards the pixels.

| What | Where it lives | When it is fetched |
| --- | --- | --- |
| Sentinel-2 images | Element 84 Earth Search (public AWS storage) | During a run, window by window, into memory only |
| Sentinel-1 radar | Microsoft Planetary Computer | During a run, the same way |
| ESA WorldCover farmland map | ESA's public storage | During a mandal pilot run |
| Per-field numbers (NDVI, LSWI, water, radar dB per date) | Our PostGIS database, table `parcel_feature` | Written at the end of each image's processing |
| Which image was used (scene id, date, cloud %, link) | Our database, table `satellite_observation` | Same time, so every number can be traced to its source image |
| Predictions | Our database, table `crop_prediction` | At the predict step |
| Downloaded datasets (village and field boundaries, official crop-area CSVs) | The repo's `data/` folder, not committed to git | Downloaded once, by hand, with your approval |

**When does a run happen?** Only when someone starts it, either from the terminal (`python -m cropsakshi_ml run --season ...`) or through the optional web service. Nothing is scheduled yet. A re-run skips images already processed for each field, so it only fetches new dates.

**Why not keep the images?** One Sentinel-2 image is hundreds of megabytes, and a season has dozens per area. Keeping just the per-field numbers (a few bytes each) is enough to redraw the season curve, and the stored link lets anyone re-check the original image later.

## Learn it hands-on

1. In the web app, open **Parcels**, pick a parcel, and look at its NDVI chart in the evidence panel. That is the season curve.
2. Read `indices.py` first (about 20 lines of formulas), then `phenology.py`.
3. Run the tests to see small worked examples: `cd CropSakshiML && .venv/bin/pytest -v`.
4. Follow the code itself, function by function, in [`PYTHON_CODE_FLOW.md`](PYTHON_CODE_FLOW.md).
5. Read [`FLOWS.md`](FLOWS.md) section 8 for the same pipeline as a diagram.

## Glossary

| Term | Plain meaning |
| --- | --- |
| Band | One slice of the light spectrum recorded for every pixel |
| Pixel | One square of the image; 10 m × 10 m for Sentinel-2 |
| Revisit | How often the satellite photographs the same place (about 5 days for Sentinel-2) |
| NIR | Near-infrared light; healthy leaves reflect a lot of it |
| SWIR | Short-wave infrared; reacts to water in soil and leaves |
| NDVI | Greenness score from red and NIR, about −1 to 1 |
| LSWI | Wetness score from NIR and SWIR |
| SCL / cloud mask | Per-pixel labels (cloud, shadow, soil, water ...) used to drop unclear pixels |
| Backscatter, dB | How much radar signal bounces back, on a log scale; water is very dark |
| VV, VH | Two radar polarisations; two related brightness readings |
| Phenology | The shape and timing of a crop's season curve |
| Feature | A number describing a field, used as model input |
| Label | A field's true crop, from a field visit |
| Model | A function from features to crop probabilities |
| Rules model | A model written by hand as if-then logic |
| Random Forest | Many small yes/no decision trees that vote |
| Recall, precision, F1 | Ways of scoring a model per crop |
| Cross-validation | Repeatedly training on part of the labels and testing on the rest |
| GroupKFold | Cross-validation that holds out whole villages at a time |
| STAC | A standard search API for satellite images |
| COG | An image format that allows downloading just a small window |
| Projection | A method of flattening the round Earth onto a flat map |
| WorldCover | ESA's global map of land cover, used to find farmland |
| Kharif / Rabi | Monsoon season (June to November) / winter season (November to April) |
