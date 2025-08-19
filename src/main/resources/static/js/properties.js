// Properties Page JavaScript

// Global variables
let currentFilters = {
    type: 'all',
    priceMin: 5000,
    priceMax: 100000,
    roomTypes: [],
    amenities: [],
    location: '',
    moveInDate: '',
    duration: ''
};

let currentPage = 1;
let isLoading = false;
let hasMoreProperties = true;

// Initialize when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    initializeProperties();
});

function initializeProperties() {
    // Initialize filter tabs
    initFilterTabs();
    
    // Initialize filters modal
    initFiltersModal();
    
    // Initialize search functionality
    initSearch();
    
    // Initialize property interactions
    initPropertyInteractions();
    
    // Initialize load more
    initLoadMore();
    
    // Initialize user menu
    initUserMenu();
    
    // Load initial properties
    loadProperties();
}

// Filter Tabs
function initFilterTabs() {
    const filterTabs = document.querySelectorAll('.filter-tab');
    
    filterTabs.forEach(tab => {
        tab.addEventListener('click', function() {
            // Remove active class from all tabs
            filterTabs.forEach(t => t.classList.remove('active'));
            
            // Add active class to clicked tab
            this.classList.add('active');
            
            // Update current filter
            currentFilters.type = this.dataset.filter;
            currentPage = 1;
            
            // Reload properties
            loadProperties(true);
        });
    });
}

// Filters Modal
function initFiltersModal() {
    const filtersBtn = document.getElementById('filtersBtn');
    const filtersModal = document.getElementById('filtersModal');
    
    if (filtersBtn) {
        filtersBtn.addEventListener('click', openFiltersModal);
    }
    
    // Close modal when clicking overlay
    if (filtersModal) {
        filtersModal.addEventListener('click', function(e) {
            if (e.target === this) {
                closeFiltersModal();
            }
        });
    }
    
    // Initialize price range sliders
    initPriceSliders();
}

function openFiltersModal() {
    const modal = document.getElementById('filtersModal');
    if (modal) {
        modal.classList.add('active');
        document.body.style.overflow = 'hidden';
        
        // Populate current filter values
        populateFilterValues();
    }
}

function closeFiltersModal() {
    const modal = document.getElementById('filtersModal');
    if (modal) {
        modal.classList.remove('active');
        document.body.style.overflow = '';
    }
}

function populateFilterValues() {
    // Set price inputs
    const minPriceInput = document.getElementById('minPrice');
    const maxPriceInput = document.getElementById('maxPrice');
    const priceRangeMin = document.getElementById('priceRangeMin');
    const priceRangeMax = document.getElementById('priceRangeMax');
    
    if (minPriceInput) minPriceInput.value = currentFilters.priceMin;
    if (maxPriceInput) maxPriceInput.value = currentFilters.priceMax;
    if (priceRangeMin) priceRangeMin.value = currentFilters.priceMin;
    if (priceRangeMax) priceRangeMax.value = currentFilters.priceMax;
    
    // Set room type checkboxes
    const roomTypeCheckboxes = document.querySelectorAll('input[name="roomType"]');
    roomTypeCheckboxes.forEach(checkbox => {
        checkbox.checked = currentFilters.roomTypes.includes(checkbox.value);
    });
    
    // Set amenities checkboxes
    const amenitiesCheckboxes = document.querySelectorAll('input[name="amenities"]');
    amenitiesCheckboxes.forEach(checkbox => {
        checkbox.checked = currentFilters.amenities.includes(checkbox.value);
    });
}

function initPriceSliders() {
    const priceRangeMin = document.getElementById('priceRangeMin');
    const priceRangeMax = document.getElementById('priceRangeMax');
    const minPriceInput = document.getElementById('minPrice');
    const maxPriceInput = document.getElementById('maxPrice');
    
    if (priceRangeMin && priceRangeMax) {
        priceRangeMin.addEventListener('input', function() {
            const minVal = parseInt(this.value);
            const maxVal = parseInt(priceRangeMax.value);
            
            if (minVal >= maxVal) {
                this.value = maxVal - 1000;
            }
            
            if (minPriceInput) {
                minPriceInput.value = this.value;
            }
        });
        
        priceRangeMax.addEventListener('input', function() {
            const minVal = parseInt(priceRangeMin.value);
            const maxVal = parseInt(this.value);
            
            if (maxVal <= minVal) {
                this.value = minVal + 1000;
            }
            
            if (maxPriceInput) {
                maxPriceInput.value = this.value;
            }
        });
    }
    
    if (minPriceInput) {
        minPriceInput.addEventListener('input', function() {
            if (priceRangeMin) {
                priceRangeMin.value = this.value;
            }
        });
    }
    
    if (maxPriceInput) {
        maxPriceInput.addEventListener('input', function() {
            if (priceRangeMax) {
                priceRangeMax.value = this.value;
            }
        });
    }
}

function clearFilters() {
    // Reset filters to default
    currentFilters = {
        type: 'all',
        priceMin: 5000,
        priceMax: 100000,
        roomTypes: [],
        amenities: [],
        location: '',
        moveInDate: '',
        duration: ''
    };
    
    // Clear form inputs
    const modal = document.getElementById('filtersModal');
    if (modal) {
        const checkboxes = modal.querySelectorAll('input[type="checkbox"]');
        checkboxes.forEach(checkbox => checkbox.checked = false);
        
        const inputs = modal.querySelectorAll('input[type="number"], input[type="range"]');
        inputs.forEach(input => {
            if (input.id === 'minPrice' || input.id === 'priceRangeMin') {
                input.value = 5000;
            } else if (input.id === 'maxPrice' || input.id === 'priceRangeMax') {
                input.value = 100000;
            }
        });
    }
    
    // Reset filter tabs
    const filterTabs = document.querySelectorAll('.filter-tab');
    filterTabs.forEach(tab => {
        tab.classList.remove('active');
        if (tab.dataset.filter === 'all') {
            tab.classList.add('active');
        }
    });
    
    // Reload properties
    currentPage = 1;
    loadProperties(true);
}

function applyFilters() {
    // Get price range
    const minPrice = document.getElementById('minPrice')?.value || 5000;
    const maxPrice = document.getElementById('maxPrice')?.value || 100000;
    
    // Get room types
    const roomTypeCheckboxes = document.querySelectorAll('input[name="roomType"]:checked');
    const roomTypes = Array.from(roomTypeCheckboxes).map(cb => cb.value);
    
    // Get amenities
    const amenitiesCheckboxes = document.querySelectorAll('input[name="amenities"]:checked');
    const amenities = Array.from(amenitiesCheckboxes).map(cb => cb.value);
    
    // Update current filters
    currentFilters.priceMin = parseInt(minPrice);
    currentFilters.priceMax = parseInt(maxPrice);
    currentFilters.roomTypes = roomTypes;
    currentFilters.amenities = amenities;
    
    // Close modal
    closeFiltersModal();
    
    // Reload properties
    currentPage = 1;
    loadProperties(true);
}

// Search Functionality
function initSearch() {
    const searchBtn = document.getElementById('searchBtn');
    const locationSearch = document.getElementById('locationSearch');
    const moveInDate = document.getElementById('moveInDate');
    const duration = document.getElementById('duration');
    
    if (searchBtn) {
        searchBtn.addEventListener('click', performSearch);
    }
    
    // Search on Enter key
    if (locationSearch) {
        locationSearch.addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                performSearch();
            }
        });
    }
}

function performSearch() {
    const locationSearch = document.getElementById('locationSearch');
    const moveInDate = document.getElementById('moveInDate');
    const duration = document.getElementById('duration');
    
    // Update filters with search criteria
    currentFilters.location = locationSearch?.value || '';
    currentFilters.moveInDate = moveInDate?.value || '';
    currentFilters.duration = duration?.value || '';
    
    // Update search location display
    const searchLocation = document.getElementById('searchLocation');
    if (searchLocation && currentFilters.location) {
        searchLocation.textContent = currentFilters.location;
    }
    
    // Reload properties
    currentPage = 1;
    loadProperties(true);
}

// Property Interactions
function initPropertyInteractions() {
    // Property card clicks
    document.addEventListener('click', function(e) {
        const propertyCard = e.target.closest('.property-card');
        if (propertyCard && !e.target.closest('.carousel-btn, .wishlist-btn')) {
            // Navigate to property detail page
            const propertyId = propertyCard.dataset.propertyId || '1';
            window.location.href = `/property/${propertyId}`;
        }
    });
}

// Image Carousel Functions
function previousImage(button) {
    const carousel = button.closest('.image-carousel');
    const img = carousel.querySelector('img');
    
    // In a real implementation, this would cycle through multiple images
    // For now, we'll just add a visual effect
    img.style.transform = 'translateX(-10px)';
    setTimeout(() => {
        img.style.transform = '';
    }, 200);
}

function nextImage(button) {
    const carousel = button.closest('.image-carousel');
    const img = carousel.querySelector('img');
    
    // In a real implementation, this would cycle through multiple images
    // For now, we'll just add a visual effect
    img.style.transform = 'translateX(10px)';
    setTimeout(() => {
        img.style.transform = '';
    }, 200);
}

// Wishlist Functions
function toggleWishlist(button) {
    const icon = button.querySelector('i');
    const isActive = button.classList.contains('active');
    
    if (isActive) {
        button.classList.remove('active');
        icon.classList.remove('fas');
        icon.classList.add('far');
        showNotification('Removed from wishlist', 'info');
    } else {
        button.classList.add('active');
        icon.classList.remove('far');
        icon.classList.add('fas');
        showNotification('Added to wishlist', 'success');
    }
}

// Load More Functionality
function initLoadMore() {
    const loadMoreBtn = document.getElementById('loadMoreBtn');
    
    if (loadMoreBtn) {
        loadMoreBtn.addEventListener('click', function() {
            if (!isLoading && hasMoreProperties) {
                currentPage++;
                loadProperties(false);
            }
        });
    }
}

// Load Properties
async function loadProperties(replace = false) {
    if (isLoading) return;
    
    isLoading = true;
    const loadMoreBtn = document.getElementById('loadMoreBtn');
    const propertiesGrid = document.getElementById('propertiesGrid');
    
    // Show loading state
    if (loadMoreBtn) {
        setButtonLoading(loadMoreBtn, true);
    }
    
    if (replace && propertiesGrid) {
        propertiesGrid.classList.add('loading');
    }
    
    try {
        // Simulate API call
        await new Promise(resolve => setTimeout(resolve, 1000));
        
        // In a real implementation, this would be an actual API call
        const mockProperties = generateMockProperties();
        
        if (replace) {
            renderProperties(mockProperties, true);
        } else {
            renderProperties(mockProperties, false);
        }
        
        // Update results count
        updateResultsCount();
        
        // Check if there are more properties
        hasMoreProperties = currentPage < 5; // Mock: assume 5 pages max
        
        if (!hasMoreProperties && loadMoreBtn) {
            loadMoreBtn.style.display = 'none';
        }
        
    } catch (error) {
        console.error('Error loading properties:', error);
        showNotification('Error loading properties. Please try again.', 'error');
    } finally {
        isLoading = false;
        
        if (loadMoreBtn) {
            setButtonLoading(loadMoreBtn, false);
        }
        
        if (propertiesGrid) {
            propertiesGrid.classList.remove('loading');
        }
    }
}

function generateMockProperties() {
    const locations = ['Koramangala', 'HSR Layout', 'Indiranagar', 'Whitefield', 'Electronic City', 'Marathahalli'];
    const types = ['private-room', 'shared-room', 'entire-place', 'studio'];
    const amenities = [['WiFi', 'Kitchen', 'Laundry', 'AC'], ['WiFi', 'Gym', 'Pool', 'Parking'], ['WiFi', 'Kitchen', 'Balcony', 'Furnished'], ['WiFi', 'Kitchenette', 'Security', 'Metro']];
    
    const properties = [];
    
    for (let i = 0; i < 8; i++) {
        const location = locations[Math.floor(Math.random() * locations.length)];
        const type = types[Math.floor(Math.random() * types.length)];
        const amenitySet = amenities[Math.floor(Math.random() * amenities.length)];
        const price = Math.floor(Math.random() * 40000) + 15000;
        const rating = (Math.random() * 1.5 + 3.5).toFixed(1);
        const reviews = Math.floor(Math.random() * 200) + 20;
        
        properties.push({
            id: `prop_${currentPage}_${i}`,
            title: `${type.replace('-', ' ').replace(/\b\w/g, l => l.toUpperCase())} in ${location}`,
            location: `${location}, Bangalore`,
            type: type,
            price: price,
            rating: rating,
            reviews: reviews,
            amenities: amenitySet,
            image: `/images/property${(i % 4) + 1}.jpg`,
            badge: Math.random() > 0.8 ? (Math.random() > 0.5 ? 'Superhost' : 'New') : null
        });
    }
    
    return properties;
}

function renderProperties(properties, replace = false) {
    const propertiesGrid = document.getElementById('propertiesGrid');
    if (!propertiesGrid) return;
    
    if (replace) {
        propertiesGrid.innerHTML = '';
    }
    
    properties.forEach(property => {
        const propertyCard = createPropertyCard(property);
        propertiesGrid.appendChild(propertyCard);
    });
}

function createPropertyCard(property) {
    const card = document.createElement('div');
    card.className = 'property-card';
    card.dataset.type = property.type;
    card.dataset.propertyId = property.id;
    
    card.innerHTML = `
        <div class="property-image">
            <div class="image-carousel">
                <img src="${property.image}" alt="${property.title}" onerror="this.src='data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMzAwIiBoZWlnaHQ9IjIwMCIgdmlld0JveD0iMCAwIDMwMCAyMDAiIGZpbGw9Im5vbmUiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+CjxyZWN0IHdpZHRoPSIzMDAiIGhlaWdodD0iMjAwIiBmaWxsPSIjRjVGNUY1Ii8+CjxwYXRoIGQ9Ik0xMjAgODBIMTgwVjEyMEgxMjBWODBaIiBmaWxsPSIjRERERUUiLz4KPHA+CjwvcGF0aD4KPC9zdmc+'">
                <button class="carousel-btn prev" onclick="previousImage(this)">
                    <i class="fas fa-chevron-left"></i>
                </button>
                <button class="carousel-btn next" onclick="nextImage(this)">
                    <i class="fas fa-chevron-right"></i>
                </button>
            </div>
            <button class="wishlist-btn" onclick="toggleWishlist(this)">
                <i class="far fa-heart"></i>
            </button>
            ${property.badge ? `<div class="property-badge ${property.badge.toLowerCase()}">${property.badge}</div>` : ''}
        </div>
        
        <div class="property-info">
            <div class="property-header">
                <h3>${property.title}</h3>
                <div class="property-rating">
                    <i class="fas fa-star"></i>
                    <span>${property.rating}</span>
                    <span class="review-count">(${property.reviews})</span>
                </div>
            </div>
            
            <p class="property-location">
                <i class="fas fa-map-marker-alt"></i>
                ${property.location}
            </p>
            
            <div class="property-amenities">
                ${property.amenities.map(amenity => `<span class="amenity">${amenity}</span>`).join('')}
            </div>
            
            <div class="property-pricing">
                <span class="price">₹${property.price.toLocaleString()}</span>
                <span class="period">/month</span>
            </div>
        </div>
    `;
    
    return card;
}

function updateResultsCount() {
    const resultsCount = document.getElementById('resultsCount');
    if (resultsCount) {
        const totalResults = currentPage * 8; // Mock calculation
        resultsCount.textContent = `${totalResults}+`;
    }
}

// User Menu
function initUserMenu() {
    const userMenuBtn = document.getElementById('userMenuBtn');
    const userDropdown = document.getElementById('userDropdown');
    
    if (userMenuBtn && userDropdown) {
        userMenuBtn.addEventListener('click', function(e) {
            e.stopPropagation();
            userDropdown.classList.toggle('active');
        });
        
        // Close dropdown when clicking outside
        document.addEventListener('click', function() {
            userDropdown.classList.remove('active');
        });
        
        userDropdown.addEventListener('click', function(e) {
            e.stopPropagation();
        });
    }
}

// Utility Functions
function setButtonLoading(button, loading) {
    const btnText = button.querySelector('.btn-text');
    const btnSpinner = button.querySelector('.btn-spinner');
    
    if (loading) {
        button.classList.add('loading');
        button.disabled = true;
        if (btnText) btnText.style.display = 'none';
        if (btnSpinner) btnSpinner.style.display = 'block';
    } else {
        button.classList.remove('loading');
        button.disabled = false;
        if (btnText) btnText.style.display = 'block';
        if (btnSpinner) btnSpinner.style.display = 'none';
    }
}

function showNotification(message, type = 'info') {
    // Use the notification system from main.js if available
    if (window.showNotification) {
        window.showNotification(message, type);
    } else {
        // Fallback to simple alert
        alert(message);
    }
}

// Export functions for global use
window.propertiesUtils = {
    toggleWishlist,
    previousImage,
    nextImage,
    openFiltersModal,
    closeFiltersModal,
    clearFilters,
    applyFilters
};

// Make functions globally available
window.toggleWishlist = toggleWishlist;
window.previousImage = previousImage;
window.nextImage = nextImage;
window.openFiltersModal = openFiltersModal;
window.closeFiltersModal = closeFiltersModal;
window.clearFilters = clearFilters;
window.applyFilters = applyFilters;