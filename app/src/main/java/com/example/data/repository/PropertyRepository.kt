package com.example.data.repository

import com.example.data.local.PropertyDao
import com.example.data.local.PropertyEntity
import com.example.data.model.AgentInfo
import com.example.data.model.FilterState
import com.example.data.model.ListingStatus
import com.example.data.model.PriceHistoryItem
import com.example.data.model.Property
import com.example.data.model.PropertyType
import com.example.data.model.SchoolInfo
import com.example.data.model.SortOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PropertyRepository(private val propertyDao: PropertyDao) {

    val savedPropertyIds: Flow<Set<String>> = propertyDao.getAllSavedProperties()
        .map { list -> list.map { it.id }.toSet() }

    val savedPropertiesList: Flow<List<PropertyEntity>> = propertyDao.getAllSavedProperties()

    suspend fun toggleFavorite(property: Property) {
        val existing = propertyDao.getPropertyById(property.id)
        if (existing != null) {
            propertyDao.deleteSavedPropertyById(property.id)
        } else {
            val entity = PropertyEntity(
                id = property.id,
                title = property.title,
                address = property.address,
                city = property.city,
                state = property.state,
                zipCode = property.zipCode,
                price = property.price,
                originalPrice = property.originalPrice,
                bedrooms = property.bedrooms,
                bathrooms = property.bathrooms,
                squareFeet = property.squareFeet,
                propertyType = property.propertyType.name,
                listingStatus = property.listingStatus.name,
                imageUrl = property.imageUrls.firstOrNull() ?: "",
                isFavorite = true,
                userNotes = property.userNotes
            )
            propertyDao.insertOrUpdateSavedProperty(entity)
        }
    }

    suspend fun updateNotes(propertyId: String, notes: String) {
        propertyDao.updateUserNotes(propertyId, notes)
    }

    fun getSampleProperties(): List<Property> {
        val defaultAgent = AgentInfo(
            id = "ag_101",
            name = "Sarah Jenkins",
            title = "Senior Premier Agent",
            rating = 4.9,
            reviewCount = 128,
            phone = "(415) 890-2144",
            email = "sarah.jenkins@havenrealestate.com",
            salesCount = 84
        )

        return listOf(
            Property(
                id = "prop_1",
                title = "Pacific Heights Contemporary Villa",
                address = "2480 Broadway St",
                city = "San Francisco",
                state = "CA",
                zipCode = "94115",
                price = 3450000.0,
                originalPrice = 3600000.0,
                bedrooms = 4,
                bathrooms = 4.5,
                squareFeet = 3850,
                lotSizeSqFt = 5200,
                yearBuilt = 2021,
                propertyType = PropertyType.LUXURY_VILLA,
                listingStatus = ListingStatus.PRICE_DROP,
                latitude = 37.7946,
                longitude = -122.4371,
                description = "Architectural masterpiece in prestigious Pacific Heights with unobstructed Bay views, floor-to-ceiling glass, chef's kitchen with Sub-Zero appliances, heated infinity terrace, and private wine cellar.",
                imageUrls = listOf(
                    "https://images.unsplash.com/photo-1600596542815-ffad4c1539a9?auto=format&fit=crop&w=1200&q=80",
                    "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?auto=format&fit=crop&w=1200&q=80",
                    "https://images.unsplash.com/photo-1600607687939-ce8a6c25118c?auto=format&fit=crop&w=1200&q=80"
                ),
                amenities = listOf("Bay Views", "Wine Cellar", "Infinity Pool", "Smart Home Automation", "3-Car Garage", "Elevator"),
                hoaFeeMonthly = 450.0,
                annualPropertyTax = 39800.0,
                estimatedMonthlyInsurance = 380.0,
                havenEstimatedValue = 3520000.0,
                walkScore = 92,
                priceHistory = listOf(
                    PriceHistoryItem("2026-06-10", "Price Drop", 3450000.0, "-4.1%"),
                    PriceHistoryItem("2026-05-01", "Listed for Sale", 3600000.0)
                ),
                nearbySchools = listOf(
                    SchoolInfo("Pacific Heights Elementary", 9, "K-5", 0.4),
                    SchoolInfo("Galileo High School", 8, "9-12", 0.9)
                ),
                listingAgent = defaultAgent,
                daysOnMarket = 42
            ),
            Property(
                id = "prop_2",
                title = "Skyline Heights Penthouse Residence",
                address = "188 Minna St #3802",
                city = "San Francisco",
                state = "CA",
                zipCode = "94105",
                price = 1890000.0,
                bedrooms = 2,
                bathrooms = 2.0,
                squareFeet = 1650,
                lotSizeSqFt = 0,
                yearBuilt = 2019,
                propertyType = PropertyType.CONDO,
                listingStatus = ListingStatus.NEW_LISTING,
                latitude = 37.7865,
                longitude = -122.4002,
                description = "Ultra-luxury SoMa penthouse with 360-degree skyline and city views. Open floor plan with European hardwood flooring, automated blinds, 24/7 concierge, rooftop lounge, and fitness center.",
                imageUrls = listOf(
                    "https://images.unsplash.com/photo-1545324418-cc1a3fa10c00?auto=format&fit=crop&w=1200&q=80",
                    "https://images.unsplash.com/photo-1512917774080-9991f1c4c750?auto=format&fit=crop&w=1200&q=80"
                ),
                amenities = listOf("Skyline Views", "24/7 Concierge", "Fitness Center", "Rooftop Terrace", "Ev Charging"),
                hoaFeeMonthly = 820.0,
                annualPropertyTax = 21800.0,
                estimatedMonthlyInsurance = 210.0,
                havenEstimatedValue = 1910000.0,
                walkScore = 98,
                priceHistory = listOf(
                    PriceHistoryItem("2026-07-15", "Listed for Sale", 1890000.0)
                ),
                nearbySchools = listOf(
                    SchoolInfo("Bessie Carmichael School", 7, "K-8", 0.6)
                ),
                listingAgent = defaultAgent.copy(name = "Marcus Vance", title = "Penthouse Specialist"),
                daysOnMarket = 7
            ),
            Property(
                id = "prop_3",
                title = "Barton Springs Waterfront Estate",
                address = "3104 Westlake Dr",
                city = "Austin",
                state = "TX",
                zipCode = "78746",
                price = 2250000.0,
                bedrooms = 5,
                bathrooms = 4.0,
                squareFeet = 4400,
                lotSizeSqFt = 18500,
                yearBuilt = 2022,
                propertyType = PropertyType.SINGLE_FAMILY,
                listingStatus = ListingStatus.FOR_SALE,
                latitude = 30.2915,
                longitude = -97.7842,
                description = "Modern Hill Country estate on private waterfront lot. Features outdoor summer kitchen, resort pool, private boat dock, soaring cedar ceilings, and energy-efficient solar tech.",
                imageUrls = listOf(
                    "https://images.unsplash.com/photo-1613977257363-707ba9348227?auto=format&fit=crop&w=1200&q=80",
                    "https://images.unsplash.com/photo-1600566753376-12c8ab7fb75b?auto=format&fit=crop&w=1200&q=80"
                ),
                amenities = listOf("Private Boat Dock", "Resort Pool", "Solar Panels", "Outdoor Kitchen", "Equestrian/Trail"),
                hoaFeeMonthly = 120.0,
                annualPropertyTax = 31000.0,
                estimatedMonthlyInsurance = 290.0,
                havenEstimatedValue = 2280000.0,
                walkScore = 65,
                priceHistory = listOf(
                    PriceHistoryItem("2026-04-20", "Listed for Sale", 2250000.0)
                ),
                nearbySchools = listOf(
                    SchoolInfo("Eanes Elementary", 10, "K-5", 0.8),
                    SchoolInfo("Westlake High School", 10, "9-12", 1.4)
                ),
                listingAgent = defaultAgent.copy(name = "Elena Rostova", title = "Austin Luxury Director"),
                daysOnMarket = 92
            ),
            Property(
                id = "prop_4",
                title = "Tribeca Industrial Loft",
                address = "142 Franklin St Apt 4B",
                city = "New York",
                state = "NY",
                zipCode = "10013",
                price = 2850000.0,
                bedrooms = 3,
                bathrooms = 2.5,
                squareFeet = 2400,
                lotSizeSqFt = 0,
                yearBuilt = 1910,
                propertyType = PropertyType.CONDO,
                listingStatus = ListingStatus.OPEN_HOUSE,
                latitude = 40.7188,
                longitude = -74.0080,
                description = "Classic Tribeca loft with exposed brick, 13-foot cast iron columns, wood beam ceilings, custom Italian kitchen cabinetry, and key-locked elevator entry.",
                imageUrls = listOf(
                    "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?auto=format&fit=crop&w=1200&q=80",
                    "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?auto=format&fit=crop&w=1200&q=80"
                ),
                amenities = listOf("Exposed Brick", "Private Elevator", "High Ceilings", "Doorman", "Storage Unit"),
                hoaFeeMonthly = 1150.0,
                annualPropertyTax = 26500.0,
                estimatedMonthlyInsurance = 240.0,
                havenEstimatedValue = 2890000.0,
                walkScore = 99,
                priceHistory = listOf(
                    PriceHistoryItem("2026-07-01", "Open House Scheduled", 2850000.0)
                ),
                nearbySchools = listOf(
                    SchoolInfo("PS 234 Independence School", 9, "K-5", 0.3)
                ),
                listingAgent = defaultAgent.copy(name = "David Miller", title = "Manhattan Broker"),
                daysOnMarket = 21
            ),
            Property(
                id = "prop_5",
                title = "Biscayne Bay Modern Oasis",
                address = "4200 North Bay Rd",
                city = "Miami",
                state = "FL",
                zipCode = "33140",
                price = 4200000.0,
                bedrooms = 6,
                bathrooms = 6.0,
                squareFeet = 5600,
                lotSizeSqFt = 14200,
                yearBuilt = 2023,
                propertyType = PropertyType.SINGLE_FAMILY,
                listingStatus = ListingStatus.FOR_SALE,
                latitude = 25.8142,
                longitude = -80.1389,
                description = "Tropical modern estate featuring floor-to-ceiling glass sliding walls, rooftop deck with sunset view over Biscayne Bay, lush private courtyard with pool and spa.",
                imageUrls = listOf(
                    "https://images.unsplash.com/photo-1580587771525-78b9dba3b914?auto=format&fit=crop&w=1200&q=80",
                    "https://images.unsplash.com/photo-1513694203232-719a280e022f?auto=format&fit=crop&w=1200&q=80"
                ),
                amenities = listOf("Waterfront", "Rooftop Pool", "Spa & Sauna", "Gated Security", "Guest House"),
                hoaFeeMonthly = 0.0,
                annualPropertyTax = 48000.0,
                estimatedMonthlyInsurance = 620.0,
                havenEstimatedValue = 4250000.0,
                walkScore = 80,
                priceHistory = listOf(
                    PriceHistoryItem("2026-03-10", "Listed for Sale", 4200000.0)
                ),
                nearbySchools = listOf(
                    SchoolInfo("North Beach Elementary", 8, "K-5", 0.7)
                ),
                listingAgent = defaultAgent.copy(name = "Sofia Rodriguez", title = "Miami Coastal Specialist"),
                daysOnMarket = 130
            ),
            Property(
                id = "prop_6",
                title = "Queen Anne Craftsman Haven",
                address = "1214 4th Ave W",
                city = "Seattle",
                state = "WA",
                zipCode = "98119",
                price = 1495000.0,
                bedrooms = 4,
                bathrooms = 3.0,
                squareFeet = 2900,
                lotSizeSqFt = 6100,
                yearBuilt = 2018,
                propertyType = PropertyType.TOWNHOUSE,
                listingStatus = ListingStatus.FOR_SALE,
                latitude = 47.6298,
                longitude = -122.3619,
                description = "Immaculate Craftsman home with Space Needle views, fir trim detail, gourmet kitchen, custom fireplace, EV charger, and private terraced garden.",
                imageUrls = listOf(
                    "https://images.unsplash.com/photo-1564013799919-ab600027ffc6?auto=format&fit=crop&w=1200&q=80",
                    "https://images.unsplash.com/photo-1598228723793-52759bba239c?auto=format&fit=crop&w=1200&q=80"
                ),
                amenities = listOf("Space Needle View", "Terraced Garden", "Fireplace", "EV Charger", "Hardwood Floors"),
                hoaFeeMonthly = 0.0,
                annualPropertyTax = 14200.0,
                estimatedMonthlyInsurance = 160.0,
                havenEstimatedValue = 1510000.0,
                walkScore = 88,
                priceHistory = listOf(
                    PriceHistoryItem("2026-06-25", "Listed for Sale", 1495000.0)
                ),
                nearbySchools = listOf(
                    SchoolInfo("Queen Anne Elementary", 9, "K-5", 0.5),
                    SchoolInfo("McClure Middle School", 8, "6-8", 0.8)
                ),
                listingAgent = defaultAgent.copy(name = "Liam Thorne", title = "Seattle Pacific Agent"),
                daysOnMarket = 27
            )
        )
    }

    fun filterProperties(properties: List<Property>, filterState: FilterState): List<Property> {
        return properties.filter { prop ->
            // Query match (City, Zip, Address, Title)
            val matchesQuery = if (filterState.query.isBlank()) true else {
                val q = filterState.query.lowercase()
                prop.title.lowercase().contains(q) ||
                        prop.address.lowercase().contains(q) ||
                        prop.city.lowercase().contains(q) ||
                        prop.zipCode.contains(q) ||
                        prop.description.lowercase().contains(q)
            }

            // Property type
            val matchesType = filterState.selectedPropertyType == PropertyType.ALL ||
                    prop.propertyType == filterState.selectedPropertyType

            // Price range
            val matchesPrice = prop.price >= filterState.minPrice && prop.price <= filterState.maxPrice

            // Beds & Baths
            val matchesBeds = prop.bedrooms >= filterState.minBeds
            val matchesBaths = prop.bathrooms >= filterState.minBaths

            // Status
            val matchesStatus = filterState.selectedStatus == null ||
                    prop.listingStatus == filterState.selectedStatus

            // Amenities
            val matchesPool = !filterState.hasPool || prop.amenities.any { it.contains("Pool", ignoreCase = true) }
            val matchesWaterfront = !filterState.hasWaterfront || prop.amenities.any { it.contains("Water", ignoreCase = true) || it.contains("Bay", ignoreCase = true) }
            val matchesAC = !filterState.hasAirConditioning || prop.amenities.any { it.contains("Smart", ignoreCase = true) || it.contains("Air", ignoreCase = true) }

            matchesQuery && matchesType && matchesPrice && matchesBeds && matchesBaths && matchesStatus && matchesPool && matchesWaterfront && matchesAC
        }.let { list ->
            when (filterState.sortBy) {
                SortOption.RECOMMENDED -> list
                SortOption.PRICE_LOW_HIGH -> list.sortedBy { it.price }
                SortOption.PRICE_HIGH_LOW -> list.sortedByDescending { it.price }
                SortOption.NEWEST -> list.sortedBy { it.daysOnMarket }
                SortOption.SQFT_HIGH_LOW -> list.sortedByDescending { it.squareFeet }
            }
        }
    }
}
