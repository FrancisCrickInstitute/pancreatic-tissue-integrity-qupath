# pancreatic-tissue-integrity-qupath
QuPath pipeline for quantifying loss of tissue integrity in pancreatic tissue using superpixels and fluorescence markers (DAPI, Amylase, CK19).

---

## Overview
This pipeline quantifies regional loss of tissue integrity in pancreatic parenchyma using a superpixel-based approach implemented in open-source software [QuPath](https://qupath.github.io/).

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

1. Tissue detection using a pixel classifier
2. Edge trimming (−100 µm) to exclude artefacts
3. SLIC superpixel generation (~25 µm)
4. Intensity feature extraction per superpixel
5. Object classification into integrity classes

**Notes**:
- Change the classifier name in `createAnnotationsFromPixelClassifier` to match the batch being run (e.g., `parenchyma_tissue_pc_batch1` for batch 1).
- The script removes all existing annotations at the start; do not run it on images with manual annotations you want to keep!

## Repository structure

| Folder | Description |
|---|---|
TBD

> The two `batch2_mannual_*` projects were an experiment: batch 2 was split into separate projects to test whether results would differ in first vs second run of the experiment.

Each project folder contains the QuPath project file (`project.qpproj`), the trained classifier(s) (`classifiers/`) and the script(s) used (`scripts/`). Image data are not included.

## Requirements
- QuPath (version 0.6+)
- OMERO – images used are stored in our Crick OMERO server.

---

## Contact
Developed for Rute Ferreira (Malanchi lab) by Sara Salgueiro Torres
Image Analysis Group, CALM STP, Francis Crick Institute  
QuPath scripts last updated: May 2026
