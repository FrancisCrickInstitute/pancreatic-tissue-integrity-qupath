setChannelNames(
     'DAPI',
     'Ignore',
     'Amylase',
     'CK19',
     'Sample AF',
)

// create annotations from PC
createAnnotationsFromPixelClassifier("parenchyma_tissue_pc_batch3_L2", 1000000.0, 600000.0, "SPLIT")

// save original annotations BEFORE shrinking
def originalAnnotations = getAnnotationObjects()

// select and shrink edges by 100um
selectAnnotations()
runPlugin('qupath.lib.plugins.objects.DilateAnnotationPlugin', '{"radiusMicrons":-100.0,"lineCap":"ROUND","removeInterior":false,"constrainToParent":false}')

// remove original (larger) annotations, keeping only shrunken ones
removeObjects(originalAnnotations, true)

