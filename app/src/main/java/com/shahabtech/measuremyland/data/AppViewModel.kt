package com.shahabtech.measuremyland.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shahabtech.measuremyland.location.LocationEngine
import com.shahabtech.measuremyland.ui.components.ToastMsg
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The one view model for the whole app. Holds the Room database, the settings
 * store and the GPS engine; every screen reads through here, same as the
 * shared-shell pattern this UI is built on.
 */
class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDb.get(app).surveyDao()
    private val settingsStore = SettingsStore(app)

    val location = LocationEngine(app)

    val settings: StateFlow<AppSettings> =
        settingsStore.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val surveys: StateFlow<List<SurveyEntity>> =
        dao.observeSurveys().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _toast = MutableStateFlow<ToastMsg?>(null)
    val toast: StateFlow<ToastMsg?> = _toast.asStateFlow()

    fun showToast(text: String, ok: Boolean = true) {
        _toast.value = ToastMsg(text, ok)
    }

    fun clearToast() {
        _toast.value = null
    }

    fun survey(id: Long): Flow<SurveyEntity?> = dao.observeSurvey(id)

    fun points(surveyId: Long): Flow<List<PointEntity>> = dao.observePoints(surveyId)

    fun pointCount(surveyId: Long): Flow<Int> = dao.observePointCount(surveyId)

    /** Create a survey with a default dated name; returns its id through [onCreated]. */
    fun createSurvey(onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val name = "Survey " + SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(Date(now))
            val id = dao.insertSurvey(SurveyEntity(name = name, createdAt = now, updatedAt = now))
            onCreated(id)
        }
    }

    fun renameSurvey(survey: SurveyEntity, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            dao.updateSurvey(survey.copy(name = newName.trim(), updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteSurvey(survey: SurveyEntity) {
        viewModelScope.launch { dao.deleteSurvey(survey) }
    }

    fun addGpsPoint(surveyId: Long, lat: Double, lng: Double, accuracyMeters: Float, satellites: Int) {
        viewModelScope.launch {
            val existing = dao.getPoints(surveyId)
            dao.insertPoint(
                PointEntity(
                    surveyId = surveyId,
                    seq = (existing.maxOfOrNull { it.seq } ?: 0) + 1,
                    lat = lat,
                    lng = lng,
                    accuracyMeters = accuracyMeters,
                    satellites = satellites,
                    source = "GPS",
                    capturedAt = System.currentTimeMillis()
                )
            )
            touchSurvey(surveyId)
        }
    }

    fun addManualPoint(surveyId: Long, lat: Double, lng: Double) {
        viewModelScope.launch {
            val existing = dao.getPoints(surveyId)
            dao.insertPoint(
                PointEntity(
                    surveyId = surveyId,
                    seq = (existing.maxOfOrNull { it.seq } ?: 0) + 1,
                    lat = lat,
                    lng = lng,
                    accuracyMeters = null,
                    satellites = 0,
                    source = "MANUAL",
                    capturedAt = System.currentTimeMillis()
                )
            )
            touchSurvey(surveyId)
        }
    }

    /** A marker drag on the satellite map: only the coordinate changes, the rest of the record stays. */
    fun movePoint(point: PointEntity, lat: Double, lng: Double) {
        viewModelScope.launch {
            dao.updatePoint(point.copy(lat = lat, lng = lng))
            touchSurvey(point.surveyId)
        }
    }

    fun deletePoint(point: PointEntity) {
        viewModelScope.launch {
            dao.deletePoint(point)
            // Renumber the rest so markers always read 1, 2, 3... in walking order.
            val rest = dao.getPoints(point.surveyId)
            rest.forEachIndexed { index, p ->
                if (p.seq != index + 1) dao.updatePoint(p.copy(seq = index + 1))
            }
            touchSurvey(point.surveyId)
        }
    }

    private suspend fun touchSurvey(surveyId: Long) {
        dao.getSurvey(surveyId)?.let {
            dao.updateSurvey(it.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun setMarlaSqFt(value: Double) {
        viewModelScope.launch { settingsStore.setMarlaSqFt(value) }
    }

    fun setAccuracyThresholdM(value: Double) {
        viewModelScope.launch { settingsStore.setAccuracyThresholdM(value) }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { settingsStore.setThemeMode(mode) }
    }

    override fun onCleared() {
        location.stop()
        super.onCleared()
    }
}
