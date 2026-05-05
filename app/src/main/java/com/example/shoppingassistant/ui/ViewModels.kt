package com.example.shoppingassistant.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.shoppingassistant.ShoppingApp
import com.example.shoppingassistant.data.AppContainer
import com.example.shoppingassistant.data.db.DailyNeedEntity
import com.example.shoppingassistant.data.db.LocationEntity
import com.example.shoppingassistant.data.db.OfferEntity
import com.example.shoppingassistant.data.db.PreferenceEntity
import com.example.shoppingassistant.data.db.ShoppingItemEntity
import com.example.shoppingassistant.data.db.StoreEntity
import com.example.shoppingassistant.domain.RecommendationEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private fun container(): AppContainer = ShoppingApp.instance.container

class ShoppingListViewModel : ViewModel() {
    private val repo = container().shoppingRepository

    val items: StateFlow<List<ShoppingItemEntity>> = repo.observeItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(title: String, qty: Double, unit: String) {
        if (title.isBlank()) return
        val key = title.lowercase().replace("[^a-z0-9]+".toRegex(), "-").trim('-')
        viewModelScope.launch {
            repo.addItem(ShoppingItemEntity(productKey = key, title = title.trim(), quantity = qty, unit = unit))
        }
    }

    fun toggle(item: ShoppingItemEntity) = viewModelScope.launch {
        repo.updateItem(item.copy(checked = !item.checked))
    }

    fun delete(id: Long) = viewModelScope.launch { repo.deleteItem(id) }

    fun clearChecked() = viewModelScope.launch { repo.clearChecked() }
}

class DailyNeedsViewModel : ViewModel() {
    private val repo = container().shoppingRepository

    val needs: StateFlow<List<DailyNeedEntity>> = repo.observeDailyNeeds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(title: String, unit: String, qty: Double, intervalDays: Int) {
        val key = title.lowercase().replace("[^a-z0-9]+".toRegex(), "-").trim('-')
        if (title.isBlank() || intervalDays <= 0) return
        viewModelScope.launch {
            repo.addNeed(
                DailyNeedEntity(
                    productKey = key,
                    title = title.trim(),
                    unit = unit,
                    typicalQuantity = qty,
                    intervalDays = intervalDays,
                )
            )
        }
    }

    fun toggleActive(need: DailyNeedEntity) = viewModelScope.launch {
        repo.updateNeed(need.copy(active = !need.active))
    }

    fun delete(id: Long) = viewModelScope.launch { repo.deleteNeed(id) }
}

class OffersViewModel : ViewModel() {
    private val offerRepo = container().offerRepository

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    data class State(val stores: List<StoreEntity>, val offers: List<OfferEntity>)

    val state: StateFlow<State> = combine(
        offerRepo.observeStores(),
        offerRepo.observeActiveOffers(),
    ) { stores, offers -> State(stores, offers) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), State(emptyList(), emptyList()))

    fun refresh() = viewModelScope.launch {
        _refreshing.value = true
        runCatching { offerRepo.refreshAll() }
        _refreshing.value = false
    }
}

class RecommendationViewModel : ViewModel() {
    private val engine = container().recommendationEngine
    private val prefRepo = container().preferenceRepository

    private val _plan = MutableStateFlow<RecommendationEngine.Plan?>(null)
    val plan: StateFlow<RecommendationEngine.Plan?> = _plan.asStateFlow()

    init { recompute() }

    fun recompute() = viewModelScope.launch {
        _plan.value = runCatching { engine.plan() }.getOrNull()
    }

    fun ratePreference(productKey: String, storeId: String, rating: Int, note: String? = null) {
        viewModelScope.launch {
            prefRepo.upsert(
                PreferenceEntity(productKey = productKey, storeId = storeId, rating = rating, note = note)
            )
            recompute()
        }
    }
}

class SettingsViewModel : ViewModel() {
    private val locationRepo = container().locationRepository

    val locations: StateFlow<List<LocationEntity>> = locationRepo.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun upsertHome(label: String, lat: Double, lon: Double, radius: Float) {
        viewModelScope.launch {
            locationRepo.upsert(
                LocationEntity(
                    label = label,
                    isHome = true,
                    latitude = lat,
                    longitude = lon,
                    radiusMeters = radius,
                )
            )
        }
    }

    fun upsertCity(label: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            locationRepo.upsert(
                LocationEntity(
                    label = label,
                    isHome = false,
                    latitude = lat,
                    longitude = lon,
                )
            )
        }
    }

    fun delete(id: Long) = viewModelScope.launch { locationRepo.delete(id) }
}

class SimpleVMFactory(private val creator: () -> ViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = creator() as T
}
