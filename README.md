# Pancreatic tissue integrity analysis – QuPath
QuPath pipeline for quantifying loss of tissue integrity in pancreatic tissue using superpixels and fluorescence markers (DAPI, Amylase, CK19).

---

## Overview
This pipeline quantifies loss of tissue integrity in pancreatic parenchyma using a superpixel-based approach to detect acinar clusters and machine learning to classify them into `loss-integrity` vs `non-loss-integrity` – implemented in open-source software [QuPath](https://qupath.github.io/).

You can find all the QuPath projects with associated classifiers and scripts in the `qupath_projects` folder of this repository. 

Because of stark batch-to-batch variability in staining and imaging, a **separate classifier was trained for each batch**, so each batch lives in its own QuPath project (see [Repository structure](#repository-structure)).

## Markers
Channel order used in all projects (set in the scripts via `setChannelNames`):

| Channel | Name | Marker / purpose |
|---------|------|------------------|
| Ch1 | `DAPI` | Nuclei |
| Ch2 | `Ignore` | Not used in analysis |
| Ch3 | `Amylase` | Acinar marker |
| Ch4 | `CK19` | Ductal marker |
| Ch5 | `Sample AF` | Sample autofluorescence |

## Pipeline overview
Images are stored on our internal OMERO server and accessed through QuPath via the official OMERO extension (see [Requirements](#requirements)).

1. Tissue detection using a pixel classifier (`Parenchyma Tissue` class)
2. Edge trimming (−100 µm) to exclude artefacts
3. SLIC superpixel generation (~25 µm) within parenchyma annotations
4. Removal of degenerate superpixels (zero-width or zer-height ROIs)
5. Intensity feature extraction per superpixel (DAPI, Amylase, CK19)
6. Object classification of superpixels into integrity classes using a trained object classifier

Each project folder contains the QuPath project file (`project.qpproj`), the trained classifier(s) (`classifiers/`) and the script(s) used (`scripts/`). Image data are not included.

> The script in each project is **identical except for the two classifiers used** (see [Per-batch projects](#per-batch-projects)).
 
Key parameters:
| Step | Parameters |
|---|---|
| Tissue detection | Min. object size 1,000,000 µm², min. hole size 600,000 µm², `SPLIT` |
| Edge trimming | −100 µm (round line cap, original annotations deleted) |
| SLIC superpixels | σ = 3 µm, spacing = 25 µm, 10 iterations, regularisation 0.2 |
| Intensity features | 2 µm/pixel, ROI region; mean, std. dev., min/max, median |



## Per-batch projects

| Folder | Batch | Tissue (pixel) classifier | Integrity (object) classifier |
|---|---|---|---|
| `qupath_2OC_batch1/` | 1 | `parenchyma_tissue_pc_batch1` | `loss_integrity_2oc_batch1` |
| `qupath_2OC_batch2/` | 2 | `parenchyma_tissue_pc_batch2` | `OLD_loss_integrity_2OC_batch2` |
| `qupath_2OC_batch3_L1/` | 3, L1 | `parenchyma_tissue_pc_batch3_L1` | `loss_integrity_2OC_batch3_L1` |
| `qupath_2OC_batch3_L1_slim/` | 3, L1 | `parenchyma_tissue_pc_batch3_L1` | `loss_integrity_2oc_batch3_L1_slim` |
| `qupath_2OC_batch3_L2/` | 3, L2 | `parenchyma_tissue_pc_batch3_L2` | `loss_integrity_2OC_batch3_L2` |
| `qupath_batch2_mannual_tissue_males_FirstRun/` | 2, males (manual tissue correction) | `parenchyma_tissue_pc_batch2`, then manually corrected | `loss_integrity_2OC_batch2` |
| `qupath_batch2_mannual_tissue_males_SecondRun/` | 2, males (manual tissue correction) | `parenchyma_tissue_pc_batch2`, then manually corrected | `loss_integrity_2OC_batch2` |

- `L1` or `L2` in project names refer to the tissue slice level used.
- The `_slim` project uses the **same tissue classifier as L1**; it differs only in its object classifier: samples with larger sample prep artefacts were manually removed.
- The manual projects use an object classifier named `loss_integrity_2OC_batch2`, without the `OLD_` prefix used in `qupath_2OC_batch2/`.

> The two `batch2_mannual_*` projects were an experiment: batch 2 (males only) was split into separate projects to test whether results would differ in first vs second run of the experiment.

### Scripts

Most projects run the whole pipeline from a single script (tissue detection → edge trimming → superpixels → feature extraction → object classification), with only the classifier names changing between projects.

The two **manual** projects instead split the workflow into **two scripts**, with a manual correction step in between:

| Step | Script | What it does |
|---|---|---|
| 1 | `script1_parenchyma_tissue_PC_reduce_edges_100um_script.groovy` | Sets the channel names, runs the batch 2 tissue pixel classifier (`parenchyma_tissue_pc_batch2`), shrinks annotations by 100 µm and deletes the originals. The resulting tissue annotations are then **corrected manually** in QuPath. |
| 2 | `script2_lossintegrity_oc_final_script_batch2.groovy` | Starting from the corrected `Parenchyma Tissue` annotations: generates SLIC superpixels, removes degenerate ones, extracts intensity features (DAPI, Amylase, CK19) and runs the object classifier `loss_integrity_2OC_batch2`. |

Script 2 does not detect tissue or set channel names, so it must be run after script 1 and the manual corrections.



## Requirements
- QuPath (version 0.6+)
- OMERO – images used are stored in our Crick OMERO server.

---

## Contact
Developed by Sara Salgueiro Torres for Rute Ferreira (Malanchi lab) <br>
_Image Analysis Group, CALM STP, Francis Crick Institute_  
QuPath scripts last updated: May 2026
