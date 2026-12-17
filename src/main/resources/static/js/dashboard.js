// Dashboard JavaScript

// Initialize dashboard when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    initializeDashboard();
    initializeTabs();
    initializeFilters();
    initializeCharts();
    initializeToggles();
    initializeProfileForms();
    loadDashboardData();
});

// Dashboard initialization
function initializeDashboard() {
    // Add loading states
    const cards = document.querySelectorAll('.stat-card, .booking-card, .property-card');
    cards.forEach(card => {
        card.addEventListener('mouseenter', function() {
            this.style.transform = 'translateY(-4px)';
        });
        
        card.addEventListener('mouseleave', function() {
            this.style.transform = 'translateY(-2px)';
        });
    });
    
    // Initialize user menu
    const userMenuBtn = document.querySelector('.user-menu-btn');
    const userMenu = document.querySelector('.user-menu');
    
    if (userMenuBtn && userMenu) {
        userMenuBtn.addEventListener('click', function(e) {
            e.stopPropagation();
            userMenu.classList.toggle('show');
        });
        
        // Close menu when clicking outside
        document.addEventListener('click', function() {
            userMenu.classList.remove('show');
        });
    }
}

// Tab functionality
function initializeTabs() {
    const tabBtns = document.querySelectorAll('.tab-btn');
    const tabPanes = document.querySelectorAll('.tab-pane');
    
    tabBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            const targetTab = this.getAttribute('data-tab');
            
            // Remove active class from all tabs and panes
            tabBtns.forEach(b => b.classList.remove('active'));
            tabPanes.forEach(p => p.classList.remove('active'));
            
            // Add active class to clicked tab and corresponding pane
            this.classList.add('active');
            const targetPane = document.getElementById(targetTab);
            if (targetPane) {
                targetPane.classList.add('active');
                
                // Load tab-specific data
                loadTabData(targetTab);
            }
        });
    });
}

// Filter functionality
function initializeFilters() {
    const filterBtns = document.querySelectorAll('.filter-btn');
    
    filterBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            const filterType = this.getAttribute('data-filter');
            const container = this.closest('.section');
            
            // Remove active class from sibling filter buttons
            const siblingBtns = container.querySelectorAll('.filter-btn');
            siblingBtns.forEach(b => b.classList.remove('active'));
            
            // Add active class to clicked button
            this.classList.add('active');
            
            // Apply filter
            applyFilter(container, filterType);
        });
    });
}

// Apply filter to content
function applyFilter(container, filterType) {
    const items = container.querySelectorAll('.booking-card, .property-card, .activity-item');
    
    items.forEach(item => {
        const itemType = item.getAttribute('data-type') || item.getAttribute('data-status');
        
        if (filterType === 'all' || itemType === filterType) {
            item.style.display = 'flex';
            item.style.animation = 'fadeIn 0.3s ease-in';
        } else {
            item.style.display = 'none';
        }
    });
}

// Initialize charts
function initializeCharts() {
    const charts = document.querySelectorAll('.stat-chart');
    
    charts.forEach(chart => {
        const bars = chart.querySelectorAll('.chart-bar');
        
        // Animate bars on load
        bars.forEach((bar, index) => {
            const height = Math.random() * 80 + 20; // Random height between 20-100%
            setTimeout(() => {
                bar.style.height = height + '%';
            }, index * 100);
        });
        
        // Add hover effects
        chart.addEventListener('mouseenter', function() {
            bars.forEach(bar => {
                bar.style.transform = 'scaleY(1.1)';
            });
        });
        
        chart.addEventListener('mouseleave', function() {
            bars.forEach(bar => {
                bar.style.transform = 'scaleY(1)';
            });
        });
    });
}

// Initialize toggle switches
function initializeToggles() {
    const toggles = document.querySelectorAll('.toggle input');
    
    toggles.forEach(toggle => {
        toggle.addEventListener('change', function() {
            const settingName = this.getAttribute('data-setting');
            const isEnabled = this.checked;
            
            // Save setting
            saveSetting(settingName, isEnabled);
            
            // Show notification
            showNotification(
                `${settingName} ${isEnabled ? 'enabled' : 'disabled'}`,
                'success'
            );
        });
    });
}

// Initialize profile forms
function initializeProfileForms() {
    const forms = document.querySelectorAll('.profile-form');
    
    forms.forEach(form => {
        form.addEventListener('submit', function(e) {
            e.preventDefault();
            
            const formData = new FormData(this);
            const formType = this.getAttribute('data-form-type');
            
            // Show loading state
            const submitBtn = this.querySelector('button[type="submit"]');
            const originalText = submitBtn.textContent;
            submitBtn.textContent = 'Saving...';
            submitBtn.disabled = true;
            
            // Simulate API call
            setTimeout(() => {
                // Reset button
                submitBtn.textContent = originalText;
                submitBtn.disabled = false;
                
                // Show success message
                showNotification('Profile updated successfully!', 'success');
                
                // Save form data
                saveProfileData(formType, formData);
            }, 1500);
        });
    });
}

// Load dashboard data
function loadDashboardData() {
    // Simulate loading recent activity
    loadRecentActivity();
    
    // Update stats with animation
    animateStats();
    
    // Load bookings and properties
    loadBookings();
    loadProperties();
}

// Load tab-specific data
function loadTabData(tabId) {
    switch(tabId) {
        case 'overview':
            loadOverviewData();
            break;
        case 'bookings':
            loadBookingsData();
            break;
        case 'properties':
            loadPropertiesData();
            break;
        case 'profile':
            loadProfileData();
            break;
    }
}

// Load overview data
function loadOverviewData() {
    // Animate stats
    animateStats();
    
    // Load recent activity
    loadRecentActivity();
}

// Load bookings data
function loadBookingsData() {
    const bookingsList = document.querySelector('.bookings-list');
    if (!bookingsList) return;
    
    // Add loading state
    bookingsList.classList.add('loading');
    
    // Simulate API call
    setTimeout(() => {
        bookingsList.classList.remove('loading');
        
        // Add interaction handlers to booking cards
        const bookingCards = bookingsList.querySelectorAll('.booking-card');
        bookingCards.forEach(card => {
            const viewBtn = card.querySelector('.btn');
            if (viewBtn) {
                viewBtn.addEventListener('click', function() {
                    const bookingId = card.getAttribute('data-booking-id');
                    viewBookingDetails(bookingId);
                });
            }
        });
    }, 1000);
}

// Load properties data
function loadPropertiesData() {
    const propertiesList = document.querySelector('.properties-list');
    if (!propertiesList) return;
    
    // Add loading state
    propertiesList.classList.add('loading');
    
    // Simulate API call
    setTimeout(() => {
        propertiesList.classList.remove('loading');
        
        // Add interaction handlers to property cards
        const propertyCards = propertiesList.querySelectorAll('.property-card');
        propertyCards.forEach(card => {
            const editBtn = card.querySelector('.btn.secondary');
            const viewBtn = card.querySelector('.btn.primary');
            
            if (editBtn) {
                editBtn.addEventListener('click', function() {
                    const propertyId = card.getAttribute('data-property-id');
                    editProperty(propertyId);
                });
            }
            
            if (viewBtn) {
                viewBtn.addEventListener('click', function() {
                    const propertyId = card.getAttribute('data-property-id');
                    viewProperty(propertyId);
                });
            }
        });
    }, 1000);
}

// Load profile data
function loadProfileData() {
    // Initialize form validation
    initializeFormValidation();
    
    // Load saved settings
    loadSavedSettings();
}

// Animate statistics
function animateStats() {
    const statNumbers = document.querySelectorAll('.stat-content h3');
    
    statNumbers.forEach(stat => {
        const finalValue = parseInt(stat.textContent);
        let currentValue = 0;
        const increment = finalValue / 50;
        
        const timer = setInterval(() => {
            currentValue += increment;
            if (currentValue >= finalValue) {
                currentValue = finalValue;
                clearInterval(timer);
            }
            stat.textContent = Math.floor(currentValue);
        }, 30);
    });
}

// Load recent activity
function loadRecentActivity() {
    const activityList = document.querySelector('.activity-list');
    if (!activityList) return;
    
    // Add staggered animation to activity items
    const activityItems = activityList.querySelectorAll('.activity-item');
    activityItems.forEach((item, index) => {
        item.style.opacity = '0';
        item.style.transform = 'translateY(20px)';
        
        setTimeout(() => {
            item.style.transition = 'all 0.3s ease';
            item.style.opacity = '1';
            item.style.transform = 'translateY(0)';
        }, index * 100);
    });
}

// Load bookings
function loadBookings() {
    // This would typically fetch from an API
    console.log('Loading bookings...');
}

// Load properties
function loadProperties() {
    // This would typically fetch from an API
    console.log('Loading properties...');
}

// View booking details
function viewBookingDetails(bookingId) {
    showNotification(`Viewing booking ${bookingId}`, 'info');
    // Redirect to booking details page
    // window.location.href = `/booking/${bookingId}`;
}

// Edit property
function editProperty(propertyId) {
    showNotification(`Editing property ${propertyId}`, 'info');
    // Redirect to property edit page
    // window.location.href = `/property/${propertyId}/edit`;
}

// View property
function viewProperty(propertyId) {
    showNotification(`Viewing property ${propertyId}`, 'info');
    // Redirect to property details page
    // window.location.href = `/property/${propertyId}`;
}

// Save setting
function saveSetting(settingName, value) {
    // Save to localStorage or send to API
    localStorage.setItem(`setting_${settingName}`, value);
    console.log(`Setting ${settingName} saved:`, value);
}

// Save profile data
function saveProfileData(formType, formData) {
    // Convert FormData to object
    const data = {};
    for (let [key, value] of formData.entries()) {
        data[key] = value;
    }
    
    // Save to localStorage or send to API
    localStorage.setItem(`profile_${formType}`, JSON.stringify(data));
    console.log(`Profile ${formType} saved:`, data);
}

// Load saved settings
function loadSavedSettings() {
    const toggles = document.querySelectorAll('.toggle input');
    
    toggles.forEach(toggle => {
        const settingName = toggle.getAttribute('data-setting');
        const savedValue = localStorage.getItem(`setting_${settingName}`);
        
        if (savedValue !== null) {
            toggle.checked = savedValue === 'true';
        }
    });
}

// Initialize form validation
function initializeFormValidation() {
    const inputs = document.querySelectorAll('.profile-form input, .profile-form textarea');
    
    inputs.forEach(input => {
        input.addEventListener('blur', function() {
            validateField(this);
        });
        
        input.addEventListener('input', function() {
            // Clear validation errors on input
            this.classList.remove('error');
            const errorMsg = this.parentNode.querySelector('.error-message');
            if (errorMsg) {
                errorMsg.remove();
            }
        });
    });
}

// Validate form field
function validateField(field) {
    const value = field.value.trim();
    const fieldType = field.type;
    const fieldName = field.name;
    let isValid = true;
    let errorMessage = '';
    
    // Required field validation
    if (field.hasAttribute('required') && !value) {
        isValid = false;
        errorMessage = 'This field is required';
    }
    
    // Email validation
    if (fieldType === 'email' && value) {
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailRegex.test(value)) {
            isValid = false;
            errorMessage = 'Please enter a valid email address';
        }
    }
    
    // Phone validation
    if (fieldName === 'phone' && value) {
        const phoneRegex = /^[\+]?[1-9][\d]{0,15}$/;
        if (!phoneRegex.test(value.replace(/[\s\-\(\)]/g, ''))) {
            isValid = false;
            errorMessage = 'Please enter a valid phone number';
        }
    }
    
    // Password validation
    if (fieldType === 'password' && value) {
        if (value.length < 8) {
            isValid = false;
            errorMessage = 'Password must be at least 8 characters long';
        }
    }
    
    // Show/hide error
    if (!isValid) {
        field.classList.add('error');
        showFieldError(field, errorMessage);
    } else {
        field.classList.remove('error');
        hideFieldError(field);
    }
    
    return isValid;
}

// Show field error
function showFieldError(field, message) {
    hideFieldError(field); // Remove existing error
    
    const errorDiv = document.createElement('div');
    errorDiv.className = 'error-message';
    errorDiv.textContent = message;
    errorDiv.style.color = '#ef4444';
    errorDiv.style.fontSize = '12px';
    errorDiv.style.marginTop = '4px';
    
    field.parentNode.appendChild(errorDiv);
}

// Hide field error
function hideFieldError(field) {
    const errorMsg = field.parentNode.querySelector('.error-message');
    if (errorMsg) {
        errorMsg.remove();
    }
}

// Notification system
function showNotification(message, type = 'info') {
    // Remove existing notifications
    const existingNotifications = document.querySelectorAll('.notification');
    existingNotifications.forEach(notification => notification.remove());
    
    // Create notification element
    const notification = document.createElement('div');
    notification.className = `notification notification-${type}`;
    notification.innerHTML = `
        <div class="notification-content">
            <span class="notification-message">${message}</span>
            <button class="notification-close">&times;</button>
        </div>
    `;
    
    // Add styles
    notification.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        background: ${type === 'success' ? '#10b981' : type === 'error' ? '#ef4444' : '#3b82f6'};
        color: white;
        padding: 16px 20px;
        border-radius: 8px;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        z-index: 1000;
        max-width: 400px;
        animation: slideInRight 0.3s ease;
    `;
    
    // Add to page
    document.body.appendChild(notification);
    
    // Close button functionality
    const closeBtn = notification.querySelector('.notification-close');
    closeBtn.addEventListener('click', () => {
        notification.style.animation = 'slideOutRight 0.3s ease';
        setTimeout(() => notification.remove(), 300);
    });
    
    // Auto remove after 5 seconds
    setTimeout(() => {
        if (notification.parentNode) {
            notification.style.animation = 'slideOutRight 0.3s ease';
            setTimeout(() => notification.remove(), 300);
        }
    }, 5000);
}

// Add CSS animations
const style = document.createElement('style');
style.textContent = `
    @keyframes slideInRight {
        from {
            transform: translateX(100%);
            opacity: 0;
        }
        to {
            transform: translateX(0);
            opacity: 1;
        }
    }
    
    @keyframes slideOutRight {
        from {
            transform: translateX(0);
            opacity: 1;
        }
        to {
            transform: translateX(100%);
            opacity: 0;
        }
    }
    
    .notification-content {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 12px;
    }
    
    .notification-close {
        background: none;
        border: none;
        color: white;
        font-size: 18px;
        cursor: pointer;
        padding: 0;
        width: 20px;
        height: 20px;
        display: flex;
        align-items: center;
        justify-content: center;
    }
    
    .form-group input.error,
    .form-group textarea.error {
        border-color: #ef4444;
        box-shadow: 0 0 0 2px rgba(239, 68, 68, 0.2);
    }
`;
document.head.appendChild(style);

// Export functions for external use
window.dashboardFunctions = {
    showNotification,
    loadTabData,
    applyFilter,
    validateField
};