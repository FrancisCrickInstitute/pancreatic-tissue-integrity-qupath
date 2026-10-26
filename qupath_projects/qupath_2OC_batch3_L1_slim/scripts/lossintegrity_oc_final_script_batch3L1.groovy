/*
 * BIG UPDATES
 * 
 *  * Final script to quantify 'loss of integrity' in Rute Ferreira's pancreatic tissue samples.
 * 
 * WORK IN PROGRESS
 * 
 * Sara Salgueiro Torres, April 2026, CALM STP, Francis Crick Institute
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

//----- TISSUE DETECTION---------
// create annotations from pixel classifier
createAnnotationsFromPixelClassifier("parenchyma_tissue_pc_batch3_L1", 1000000.0, 600000.0, "SPLIT")

// save original annotations BEFORE shrinking
def originalAnnotations = getAnnotationObjects()

// select and shrink edges by 100um
selectAnnotations()
runPlugin('qupath.lib.plugins.objects.DilateAnnotationPlugin', '{"radiusMicrons":-100.0,"lineCap":"ROUND","removeInterior":false,"constrainToParent":false}')

// remove original (larger) annotations, keeping only shrunken ones
removeObjects(originalAnnotations, true)
fireHierarchyUpdate()


//----- SUPERPIXEL DETECTION---------
//Select parenchyma annotations
selectObjectsByClassification("Parenchyma Tissue")

// calculate SLIC superpixels (SPs)
runPlugin('qupath.imagej.superpixels.SLICSuperpixelsPlugin', '{"sigmaMicrons":3.0,"spacingMicrons":25.0,"maxIterations":10,"regularization":0.2,"adaptRegularization":false}')
fireHierarchyUpdate()
//sleep(2000)

//------FILTER FAULTY SUPERPIXELS--------
def allSP = getDetectionObjects()
def bad = allSP.findAll { it.getROI()?.getBoundsWidth() == 0 || it.getROI()?.getBoundsHeight() == 0 }
println "Total superpixels: ${allSP.size()}"
println "Degenerate superpixels: ${bad.size()}"
bad.each { sp -> println "  Bad SP ROI: ${sp.getROI()}" }

println "Removing ${bad.size()} degenerate superpixels"
removeObjects(bad, true)
fireHierarchyUpdate()

def goodSP = getDetectionObjects()
println "Remaining superpixels: ${goodSP.size()}"


selectObjects(goodSP)


// add intensity features to SPs (ch: DAPI, CK19, amylase)
runPlugin('qupath.lib.algorithms.IntensityFeaturesPlugin', '{"pixelSizeMicrons":2.0,"region":"ROI","tileSizeMicrons":25.0,"channel1":true,"channel2":false,"channel3":true,"channel4":true,"channel5":false,"doMean":true,"doStdDev":true,"doMinMax":true,"doMedian":true,"doHaralick":false,"haralickMin":NaN,"haralickMax":NaN,"haralickDistance":1,"haralickBins":32}')
fireHierarchyUpdate()

//----- OBJECT CLASSIFICATION---------
// run object classifier
runObjectClassifier("loss_integrity_2oc_batch3_L1_slim")


print("Script completed :D")