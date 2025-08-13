package com.example.kotlinml.features

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.kotlinml.R
import com.example.kotlinml.databinding.ActivityMainBinding
import com.example.kotlinml.features.blurdetection.BlurDetectionActivity
import com.example.kotlinml.features.guidedcapture.GuidedCaptureActivityV1
import com.example.kotlinml.features.guidedcapture.GuidedCaptureActivityV2
import com.example.kotlinml.features.guidedcapture.GuidedCaptureActivityV3
import com.example.kotlinml.features.guidedcapture.GuidedCaptureCustomModelActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        with(binding) {
            btnBlurDetection.setOnClickListener { _ ->
                openBlurDetection()
            }

            btnGuidedCaptureV1.setOnClickListener { _ ->
                openGuidedCaptureV1()
            }

            btnGuidedCaptureV2.setOnClickListener { _ ->
                openGuidedCaptureV2()
            }
            btnGuidedCaptureV3.setOnClickListener { _ ->
                openGuidedCaptureV3()
            }
            btnCustomModel.setOnClickListener { _ ->
                openCustomModel()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        return when (item.itemId) {
            R.id.action_settings -> true
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (allPermissionGranted()) {
            when (requestCode) {
                REQUEST_CODE.BLUR_DETECTION.ordinal -> {
                    openBlurDetection()
                }
                REQUEST_CODE.GUIDED_CAPTURE_V1.ordinal -> {
                    openGuidedCaptureV1()
                }
                REQUEST_CODE.GUIDED_CAPTURE_V2.ordinal -> {
                    openGuidedCaptureV2()
                }
                REQUEST_CODE.GUIDED_CAPTURE_V3.ordinal -> {
                    openGuidedCaptureV3()
                }
                REQUEST_CODE.CUSTOM_MODEL.ordinal -> {
                    openCustomModel()
                }
            }
        } else {
            Toast.makeText(
                this,
                "Permissions not granted by the user.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun openBlurDetection() {
        if (allPermissionGranted()) {
            val intent = Intent(this, BlurDetectionActivity::class.java)
            startActivity(intent)
        } else {
            ActivityCompat.requestPermissions(
                this,
                REQUIRED_PERMISSIONS,
                REQUEST_CODE.BLUR_DETECTION.ordinal
            )
        }
    }

    private fun openGuidedCaptureV1() {
        if (allPermissionGranted()) {
            val intent = Intent(this, GuidedCaptureActivityV1::class.java)
            startActivity(intent)
        } else {
            ActivityCompat.requestPermissions(
                this,
                REQUIRED_PERMISSIONS,
                REQUEST_CODE.GUIDED_CAPTURE_V1.ordinal
            )
        }
    }

    private fun openGuidedCaptureV2() {
        if (allPermissionGranted()) {
            val intent = Intent(this, GuidedCaptureActivityV2::class.java)
            startActivity(intent)
        } else {
            ActivityCompat.requestPermissions(
                this,
                REQUIRED_PERMISSIONS,
                REQUEST_CODE.GUIDED_CAPTURE_V2.ordinal
            )
        }
    }

    private fun openGuidedCaptureV3() {
        if (allPermissionGranted()) {
            val intent = Intent(this, GuidedCaptureActivityV3::class.java)
            startActivity(intent)
        } else {
            ActivityCompat.requestPermissions(
                this,
                REQUIRED_PERMISSIONS,
                REQUEST_CODE.GUIDED_CAPTURE_V3.ordinal
            )
        }
    }

    private fun openCustomModel() {
        if (allPermissionGranted()) {
            val intent = Intent(this, GuidedCaptureCustomModelActivity::class.java)
            startActivity(intent)
        } else {
            ActivityCompat.requestPermissions(
                this,
                REQUIRED_PERMISSIONS,
                REQUEST_CODE.CUSTOM_MODEL.ordinal
            )
        }
    }

    private fun allPermissionGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(
            baseContext, it
        ) == PackageManager.PERMISSION_GRANTED
    }

    companion object {
        private val REQUIRED_PERMISSIONS =
            mutableListOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
            ).apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Manifest.permission.READ_MEDIA_IMAGES
                }
            }.toTypedArray()
    }

    private enum class REQUEST_CODE(val requestCode: Int) {
        BLUR_DETECTION(101),
        GUIDED_CAPTURE_V1(102),
        GUIDED_CAPTURE_V2(103),
        GUIDED_CAPTURE_V3(104),
        CUSTOM_MODEL(105),
    }
}