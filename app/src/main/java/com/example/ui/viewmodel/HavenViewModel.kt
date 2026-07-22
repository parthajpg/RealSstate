package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.HavenDatabase
import com.example.data.model.FilterState
import com.example.data.model.MortgageCalculation
import com.example.data.model.Property
import com.example.data.repository.PropertyRepository
import com.example.domain.FilterPropertiesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    EXPLORE,
    MORTGAGE,
    SAVED,
    PROFILE
}

enum class ViewMode {
    LIST,
    MAP
}

data class ChatMessage(
    val id: String,
    val senderName: String,
    val text: String,
    val timestamp: String,
    val isFromUser: Boolean
)

data class TourBookingState(
    val propertyId: String = "",
    val tourType: String = "In-Person Showing", // "In-Person Showing" or "Live Video Chat"
    val date: String = "Tomorrow, 2:00 PM",
    val agentName: String = "Sarah Jenkins",
    val userPhone: String = "(555) 234-5678",
    val notes: String = "Interested in viewing the kitchen and backyard terrace.",
    val isConfirmed: Boolean = false
)

class HavenViewModel(application: Application) : AndroidViewModel(application) {

    private val database = HavenDatabase.getDatabase(application)
    private val repository = PropertyRepository(database.propertyDao())
    private val filterUseCase = FilterPropertiesUseCase(repository)

    // UI Navigation State
    private val _currentTab = MutableStateFlow(AppTab.EXPLORE)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _viewMode = MutableStateFlow(ViewMode.MAP)
    val viewMode: StateFlow<ViewMode> = _viewMode.asStateFlow()

    private val _selectedProperty = MutableStateFlow<Property?>(null)
    val selectedProperty: StateFlow<Property?> = _selectedProperty.asStateFlow()

    // Filters & Properties State
    private val _allProperties = MutableStateFlow(repository.getSampleProperties())
    val allProperties: StateFlow<List<Property>> = _allProperties.asStateFlow()

    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    // Observed Room Database Favorites
    val savedPropertyIds: StateFlow<Set<String>> = repository.savedPropertyIds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    val savedEntities = repository.savedPropertiesList
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Filtered Properties Combined Flow
    val filteredProperties: StateFlow<List<Property>> = combine(
        _allProperties,
        _filterState,
        savedPropertyIds
    ) { properties, filters, favIds ->
        val filtered = filterUseCase(properties, filters)
        filtered.map { prop ->
            prop.copy(isFavorite = favIds.contains(prop.id))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = repository.getSampleProperties()
    )

    // Mortgage Calculator State
    private val _mortgageState = MutableStateFlow(MortgageCalculation())
    val mortgageState: StateFlow<MortgageCalculation> = _mortgageState.asStateFlow()

    // Agent Chat State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                id = "m1",
                senderName = "Sarah Jenkins",
                text = "Hello! I am your Premier Haven Agent. How can I help you find your dream home today?",
                timestamp = "10:15 AM",
                isFromUser = false
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    // Tour Booking Dialog State
    private val _tourBooking = MutableStateFlow<TourBookingState?>(null)
    val tourBooking: StateFlow<TourBookingState?> = _tourBooking.asStateFlow()

    private val _isChatVisible = MutableStateFlow(false)
    val isChatVisible: StateFlow<Boolean> = _isChatVisible.asStateFlow()

    private val _isFilterModalVisible = MutableStateFlow(false)
    val isFilterModalVisible: StateFlow<Boolean> = _isFilterModalVisible.asStateFlow()

    // Actions
    fun setTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun setViewMode(mode: ViewMode) {
        _viewMode.value = mode
    }

    fun selectProperty(property: Property?) {
        _selectedProperty.value = property
        if (property != null) {
            // Automatically update mortgage state home price to match selected property
            _mortgageState.value = _mortgageState.value.copy(
                homePrice = property.price,
                propertyTaxAnnual = property.annualPropertyTax,
                hoaMonthly = property.hoaFeeMonthly
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(query = query)
    }

    fun updateFilterState(newFilters: FilterState) {
        _filterState.value = newFilters
    }

    fun resetFilters() {
        _filterState.value = FilterState()
    }

    fun toggleFavorite(property: Property) {
        viewModelScope.launch {
            repository.toggleFavorite(property)
        }
    }

    fun updateNotesForSavedProperty(propertyId: String, notes: String) {
        viewModelScope.launch {
            repository.updateNotes(propertyId, notes)
        }
    }

    fun updateMortgage(
        homePrice: Double? = null,
        downPaymentPercent: Double? = null,
        interestRate: Double? = null,
        loanTermYears: Int? = null,
        propertyTaxAnnual: Double? = null,
        homeInsuranceAnnual: Double? = null,
        hoaMonthly: Double? = null
    ) {
        val curr = _mortgageState.value
        _mortgageState.value = curr.copy(
            homePrice = homePrice ?: curr.homePrice,
            downPaymentPercent = downPaymentPercent ?: curr.downPaymentPercent,
            interestRate = interestRate ?: curr.interestRate,
            loanTermYears = loanTermYears ?: curr.loanTermYears,
            propertyTaxAnnual = propertyTaxAnnual ?: curr.propertyTaxAnnual,
            homeInsuranceAnnual = homeInsuranceAnnual ?: curr.homeInsuranceAnnual,
            hoaMonthly = hoaMonthly ?: curr.hoaMonthly
        )
    }

    fun openTourBooking(property: Property) {
        _tourBooking.value = TourBookingState(
            propertyId = property.id,
            agentName = property.listingAgent.name
        )
    }

    fun closeTourBooking() {
        _tourBooking.value = null
    }

    fun confirmTourBooking(date: String, tourType: String, notes: String) {
        _tourBooking.value = _tourBooking.value?.copy(
            date = date,
            tourType = tourType,
            notes = notes,
            isConfirmed = true
        )
    }

    fun toggleChatModal(show: Boolean) {
        _isChatVisible.value = show
    }

    fun toggleFilterModal(show: Boolean) {
        _isFilterModalVisible.value = show
    }

    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val newMsg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            senderName = "You",
            text = text,
            timestamp = "Just now",
            isFromUser = true
        )
        _chatMessages.value = _chatMessages.value + newMsg

        // Automated Agent Response logic
        viewModelScope.launch {
            kotlinx.coroutines.delay(1000)
            val responseText = when {
                text.contains("tour", ignoreCase = true) || text.contains("see", ignoreCase = true) ->
                    "I would be delighted to arrange a private walkthrough for you! Would tomorrow afternoon at 2 PM or 4 PM work best?"
                text.contains("price", ignoreCase = true) || text.contains("offer", ignoreCase = true) ->
                    "The seller is motivated and open to well-qualified offers with fast closing terms. Let's discuss your target purchase price."
                text.contains("school", ignoreCase = true) ->
                    "The property is located in an elite top-rated 10/10 school district with high parent satisfaction ratings."
                else ->
                    "Thank you for reaching out! I've logged your request and sent full disclosures and seller records to your registered email."
            }

            val agentMsg = ChatMessage(
                id = "msg_${System.currentTimeMillis() + 1}",
                senderName = _selectedProperty.value?.listingAgent?.name ?: "Sarah Jenkins",
                text = responseText,
                timestamp = "Just now",
                isFromUser = false
            )
            _chatMessages.value = _chatMessages.value + agentMsg
        }
    }
}
