# pancreatic-tissue-integrity-qupath
QuPath pipeline for quantifying loss of tissue integrity in pancreatic tissue using 
superpixels and fluorescence markers (DAPI, Amylase, CK19).

> ⚠️ **WORK IN PROGRESS** 

---

## Overview
This pipeline quantifies regional loss of tissue integrity in pancreatic parenchyma 
using a superpixel-based approach implemented in open-source software [QuPath](https://qupath.github.io/).

## Markers
| Channel | Marker
|---------|--------|
| Ch1 | DAPI |
| Ch3 | Amylase |
| Ch4 | CK19 |
> EDIT

## Pipeline overview
OMERO MENTION
1. Tissue detection using a pixel classifier
2. Edge trimming (−100 µm) to exclude artefacts
3. SLIC superpixel generation (~25 µm)
4. Intensity feature extraction per superpixel
5. Object classification into integrity classes

## Requirements
- QuPath (version 0.6+)
- OMERO – images used are stored in our internal OMERO server. They will be published under a public repository once the publication is live.

## Usage
*To be documented.*

## Publication
*To be added once published.*

## Contact
Developed for Rute Ferreira (Malanchi lab) by Sara Salgueiro Torres  
Image Analysis Group, CALM STP, Francis Crick Institute  
Last updated: May 2026
