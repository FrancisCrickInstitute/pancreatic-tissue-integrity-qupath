/*
 * SCRIPT 2/2 – superpixel detection and classification
 * 
 * Runs superpixel detection and object classification following script 1 (tissue detection script) and manual corrections.
 * 
 * Sara Salgueiro Torres, May 2026, IAG-CALM STP
 */
 
 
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
runObjectClassifier("loss_integrity_2oc_batch2")


print("Script completed :D")