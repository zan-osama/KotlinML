package com.example.kotlinml.features.blurdetection

import android.graphics.PointF
import android.graphics.Rect
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceLandmark

class BlurDetectionViewModel(face: Face) {
    var boundingRect: Rect = face.boundingBox
    var leftEyePointF: PointF? = face.getLandmark(FaceLandmark.LEFT_EYE)?.position
    var rightEyePointF: PointF? = face.getLandmark(FaceLandmark.RIGHT_EYE)?.position
    var leftEarPointF: PointF? = face.getLandmark(FaceLandmark.LEFT_EAR)?.position
    var rightEarPointF: PointF? = face.getLandmark(FaceLandmark.RIGHT_EAR)?.position
    var leftCheekPointF: PointF? = face.getLandmark(FaceLandmark.LEFT_CHEEK)?.position
    var rightCheekPointF: PointF? = face.getLandmark(FaceLandmark.RIGHT_CHEEK)?.position
    var mouthRightPointF: PointF? = face.getLandmark(FaceLandmark.MOUTH_RIGHT)?.position
    var mouthLeftPointF: PointF? = face.getLandmark(FaceLandmark.MOUTH_LEFT)?.position
    var mouthBottomPointF: PointF? = face.getLandmark(FaceLandmark.MOUTH_BOTTOM)?.position
    var noseBasePointF: PointF? = face.getLandmark(FaceLandmark.NOSE_BASE)?.position
    var qrContent: String = ""


}