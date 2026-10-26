/*
 * Pilot script to quanitfy 'loss of integrity' in Rute Ferreira's pancreatic tissue samples.
 * 
 * WORK IN PROGRESS
 * 
 * Sara Salgueiro Torres, March 2026, CALM STP, Francis Crick Institute
 */

setImageType('FLUORESCENCE')

setChannelNames(
     'DAPI',
     'Ignore',
     'Amylase',
     'CK19',
     'Sample AF',
)


// remove all current annotations
//removeAnnotations()

// create annotations from PC
createAnnotationsFromPixelClassifier("parenchyma_tissue_pc_batch2", 1000000.0, 600000.0, "SPLIT")

// reduce edges of annotations by 100um
runPlugin('qupath.lib.plugins.objects.DilateAnnotationPlugin', '{"radiusMicrons":-100.0,"lineCap":"ROUND","removeInterior":false,"constrainToParent":false}')

//Select parenchyma annotations
selectObjectsByClassification("Parenchyma Tissue")

// calculate SLIC superpixels (SPs)
runPlugin('qupath.imagej.superpixels.SLICSuperpixelsPlugin', '{"sigmaMicrons":3.0,"spacingMicrons":25.0,"maxIterations":10,"regularization":0.2,"adaptRegularization":false}')

// add intensity features to SPs (ch: DAPI, CK19, amylase)
runPlugin('qupath.lib.algorithms.IntensityFeaturesPlugin', '{"pixelSizeMicrons":2.0,"region":"ROI","tileSizeMicrons":25.0,"channel1":true,"channel2":false,"channel3":true,"channel4":true,"channel5":false,"doMean":true,"doStdDev":true,"doMinMax":true,"doMedian":true,"doHaralick":false,"haralickMin":NaN,"haralickMax":NaN,"haralickDistance":1,"haralickBins":32}')

// run object classifier
runObjectClassifier("loss_integrity_2OC_batch2")

// saveDetectionMeasurements('/data/Projects/Rute_MalanchiLab/qupath_analysis/')
// saveAnnotationMeasurements('/data/Projects/Rute_MalanchiLab/qupath_analysis/')

print("Script completed :D")