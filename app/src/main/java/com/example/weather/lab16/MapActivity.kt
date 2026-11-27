package com.example.weather.lab16

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.weather.R
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.mapview.MapView
import com.yandex.mapkit.user_location.UserLocationLayer
import com.yandex.mapkit.user_location.UserLocationObjectListener
import com.yandex.mapkit.user_location.UserLocationView
import com.yandex.mapkit.layers.ObjectEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.lang.ref.WeakReference
import java.util.Locale

class MapActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private var userLocationLayer: UserLocationLayer? = null
    private var cameraFollowsUser = true
    private var hasCenteredOnUser = false

    private val locationListener = object : UserLocationObjectListener {
        override fun onObjectAdded(view: UserLocationView) {
            centerOnUser(view.arrow.geometry)
        }

        override fun onObjectUpdated(view: UserLocationView, event: ObjectEvent) {
            // Координаты могут появиться уже после создания объекта пользователя.
            centerOnUser(view.arrow.geometry)
        }

        override fun onObjectRemoved(view: UserLocationView) = Unit
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            enableUserLocation()
        } else {
            Toast.makeText(this, R.string.lab16_permission_denied, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        MapKitFactory.initialize(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.lab16_activity_map)

        mapView = findViewById(R.id.mapview)

        findViewById<Button>(R.id.btnZoomIn).setOnClickListener { changeZoom(1f) }
        findViewById<Button>(R.id.btnZoomOut).setOnClickListener { changeZoom(-1f) }

        // Если открыт конкретный город — показываем его, а не своё местоположение.
        val cityName = intent.getStringExtra(EXTRA_CITY_NAME).orEmpty()
        if (cityName.isNotBlank()) {
            cameraFollowsUser = false
            geocodeAndShowCity(cityName)
        } else {
            requestLocationAndShow()
        }

        findViewById<FloatingActionButton>(R.id.btnMyLocation).setOnClickListener {
            cameraFollowsUser = true
            hasCenteredOnUser = false
            requestLocationAndShow()
        }
    }

    private fun geocodeAndShowCity(name: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            val point = runCatching {
                Geocoder(this@MapActivity, Locale.getDefault())
                    .getFromLocationName(name, 1)
                    ?.firstOrNull()
                    ?.let { Point(it.latitude, it.longitude) }
            }.getOrNull()
            withContext(Dispatchers.Main) {
                if (point != null) {
                    mapView.mapWindow.map.move(
                        CameraPosition(point, 12.0f, 0f, 0f),
                        com.yandex.mapkit.Animation(com.yandex.mapkit.Animation.Type.SMOOTH, 0.8f),
                        null
                    )
                } else {
                    Toast.makeText(this@MapActivity, R.string.lab16_city_not_found, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun changeZoom(delta: Float) {
        val map = mapView.mapWindow.map
        val current = map.cameraPosition
        val newZoom = (current.zoom + delta).coerceIn(2f, 20f)
        map.move(CameraPosition(current.target, newZoom, current.azimuth, current.tilt))
    }

    private fun centerOnUser(point: Point) {
        if (!cameraFollowsUser || hasCenteredOnUser) return
        if (!point.latitude.isFinite() || !point.longitude.isFinite()) return
        if (point.latitude == 0.0 && point.longitude == 0.0) return

        hasCenteredOnUser = true
        mapView.mapWindow.map.move(
            CameraPosition(point, 16.0f, 0f, 0f),
            com.yandex.mapkit.Animation(
                com.yandex.mapkit.Animation.Type.SMOOTH,
                0.8f
            ),
            null
        )
    }

    private fun requestLocationAndShow() {
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED) {
            enableUserLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun enableUserLocation() {
        val mapKit = MapKitFactory.getInstance()
        if (userLocationLayer == null) {
            userLocationLayer = mapKit.createUserLocationLayer(mapView.mapWindow).apply {
                setObjectListener(WeakReference(locationListener))
            }
        }
        userLocationLayer?.isVisible = true
        userLocationLayer?.isHeadingModeActive = true

        // Если MapKit уже знает координаты — центрируемся сразу.
        userLocationLayer?.cameraPosition()?.let { pos ->
            centerOnUser(pos.target)
        }
    }

    override fun onStart() {
        super.onStart()
        MapKitFactory.getInstance().onStart()
        mapView.onStart()
    }

    override fun onStop() {
        mapView.onStop()
        MapKitFactory.getInstance().onStop()
        super.onStop()
    }

    companion object {
        const val EXTRA_CITY_NAME = "city_name"
    }
}