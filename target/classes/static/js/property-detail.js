// Property Detail Page JavaScript

// DOM Elements
const mainImage = document.getElementById('mainImage');
const userMenuBtn = document.getElementById('userMenuBtn');
const userDropdown = document.getElementById('userDropdown');
const shareBtn = document.getElementById('shareBtn');
const saveBtn = document.getElementById('saveBtn');
const showMoreBtn = document.getElementById('showMoreBtn');
const bookingForm = document.getElementById('bookingForm');
const moveInDate = document.getElementById('moveInDate');
const moveOutDate = document.getElementById('moveOutDate');
const guests = document.getElementById('guests');

// Initialize page
document.addEventListener('DOMContentLoaded', function() {
    initializeImageGallery();
    initializeUserMenu();
    initializeBookingForm();
    initializeInteractions();
    setMinDates();
    calculatePricing();
});

// Image Gallery Functions
function initializeImageGallery() {
    // Add click handlers to thumbnail images
    const thumbnails = document.querySelectorAll('.thumbnail-grid img');
    thumbnails.forEach(img => {
        img.addEventListener('click', () => changeMainImage(img.src));
    });
}

function changeMainImage(src) {
    if (mainImage) {
        mainImage.style.opacity = '0';
        setTimeout(() => {
            mainImage.src = src;
            mainImage.style.opacity = '1';
        }, 150);
    }
}

function openGallery() {
    // In a real implementation, this would open a modal gallery
    showNotification('Gallery feature would open here', 'info');
}

// User Menu Functions
function initializeUserMenu() {
    if (userMenuBtn && userDropdown) {
        userMenuBtn.addEventListener('click', toggleUserMenu);
        
        // Close menu when clicking outside
        document.addEventListener('click', (e) => {
            if (!userMenuBtn.contains(e.target) && !userDropdown.contains(e.target)) {
                userDropdown.classList.remove('show');
            }
        });
    }
}

function toggleUserMenu() {
    userDropdown.classList.toggle('show');
}

// Booking Form Functions
function initializeBookingForm() {
    if (bookingForm) {
        bookingForm.addEventListener('submit', handleBookingSubmit);
    }
    
    // Add event listeners for date changes
    if (moveInDate) {
        moveInDate.addEventListener('change', calculatePricing);
    }
    
    if (moveOutDate) {
        moveOutDate.addEventListener('change', calculatePricing);
    }
    
    if (guests) {
        guests.addEventListener('change', calculatePricing);
    }
}

function setMinDates() {
    const today = new Date().toISOString().split('T')[0];
    
    if (moveInDate) {
        moveInDate.min = today;
        moveInDate.addEventListener('change', function() {
            if (moveOutDate) {
                const moveInValue = new Date(this.value);
                const minMoveOut = new Date(moveInValue);
                minMoveOut.setDate(minMoveOut.getDate() + 1);
                moveOutDate.min = minMoveOut.toISOString().split('T')[0];
                
                // Clear move-out date if it's before the new minimum
                if (moveOutDate.value && new Date(moveOutDate.value) <= moveInValue) {
                    moveOutDate.value = '';
                }
            }
        });
    }
}

function calculatePricing() {
    if (!moveInDate || !moveOutDate || !moveInDate.value || !moveOutDate.value) {
        return;
    }
    
    const startDate = new Date(moveInDate.value);
    const endDate = new Date(moveOutDate.value);
    const timeDiff = endDate.getTime() - startDate.getTime();
    const daysDiff = Math.ceil(timeDiff / (1000 * 3600 * 24));
    const months = Math.max(1, Math.ceil(daysDiff / 30));
    
    const monthlyRate = 25000;
    const securityDeposit = 10000;
    const serviceFee = 2500;
    
    const subtotal = monthlyRate * months;
    const total = subtotal + securityDeposit + serviceFee;
    
    // Update price breakdown
    updatePriceBreakdown(monthlyRate, months, securityDeposit, serviceFee, total);
}

function updatePriceBreakdown(monthlyRate, months, securityDeposit, serviceFee, total) {
    const priceItems = document.querySelectorAll('.price-item');
    const priceTotal = document.querySelector('.price-total');
    
    if (priceItems.length >= 3) {
        priceItems[0].innerHTML = `
            <span>₹${monthlyRate.toLocaleString()} x ${months} month${months > 1 ? 's' : ''}</span>
            <span>₹${(monthlyRate * months).toLocaleString()}</span>
        `;
        
        priceItems[1].innerHTML = `
            <span>Security deposit</span>
            <span>₹${securityDeposit.toLocaleString()}</span>
        `;
        
        priceItems[2].innerHTML = `
            <span>Service fee</span>
            <span>₹${serviceFee.toLocaleString()}</span>
        `;
    }
    
    if (priceTotal) {
        priceTotal.innerHTML = `
            <span>Total</span>
            <span>₹${total.toLocaleString()}</span>
        `;
    }
}

function handleBookingSubmit(e) {
    e.preventDefault();
    
    const formData = new FormData(bookingForm);
    const bookBtn = bookingForm.querySelector('.book-btn');
    const btnText = bookBtn.querySelector('.btn-text');
    const btnSpinner = bookBtn.querySelector('.btn-spinner');
    
    // Validate form
    if (!moveInDate.value || !moveOutDate.value) {
        showNotification('Please select move-in and move-out dates', 'error');
        return;
    }
    
    // Show loading state
    bookBtn.disabled = true;
    btnText.style.display = 'none';
    btnSpinner.style.display = 'inline-flex';
    
    // Simulate booking process
    setTimeout(() => {
        // Reset button state
        bookBtn.disabled = false;
        btnText.style.display = 'inline';
        btnSpinner.style.display = 'none';
        
        // Show success message
        showNotification('Booking request submitted successfully!', 'success');
        
        // In a real app, this would redirect to payment or confirmation page
        console.log('Booking data:', {
            moveInDate: moveInDate.value,
            moveOutDate: moveOutDate.value,
            guests: guests.value,
            propertyId: 'property-123'
        });
    }, 2000);
}

// Interactive Features
function initializeInteractions() {
    // Share button
    if (shareBtn) {
        shareBtn.addEventListener('click', handleShare);
    }
    
    // Save button
    if (saveBtn) {
        saveBtn.addEventListener('click', handleSave);
    }
    
    // Show more button
    if (showMoreBtn) {
        showMoreBtn.addEventListener('click', handleShowMore);
    }
    
    // Show all amenities button
    const showAllAmenitiesBtn = document.querySelector('.show-all-amenities-btn');
    if (showAllAmenitiesBtn) {
        showAllAmenitiesBtn.addEventListener('click', showAllAmenities);
    }
    
    // Show all reviews button
    const showAllReviewsBtn = document.querySelector('.show-all-reviews-btn');
    if (showAllReviewsBtn) {
        showAllReviewsBtn.addEventListener('click', showAllReviews);
    }
    
    // Review count click
    const reviewCounts = document.querySelectorAll('.review-count');
    reviewCounts.forEach(count => {
        count.addEventListener('click', scrollToReviews);
    });
}

function handleShare() {
    if (navigator.share) {
        navigator.share({
            title: 'Modern Private Room in Koramangala - TribeOne',
            text: 'Check out this amazing property on TribeOne!',
            url: window.location.href
        }).catch(err => {
            console.log('Error sharing:', err);
            fallbackShare();
        });
    } else {
        fallbackShare();
    }
}

function fallbackShare() {
    // Copy URL to clipboard
    navigator.clipboard.writeText(window.location.href).then(() => {
        showNotification('Link copied to clipboard!', 'success');
    }).catch(() => {
        showNotification('Unable to copy link', 'error');
    });
}

function handleSave() {
    const icon = saveBtn.querySelector('i');
    const text = saveBtn.querySelector('span:not(.sr-only)');
    
    if (icon.classList.contains('far')) {
        // Save property
        icon.classList.remove('far');
        icon.classList.add('fas');
        icon.style.color = '#ff5a5f';
        if (text) text.textContent = 'Saved';
        showNotification('Property saved to your wishlist!', 'success');
    } else {
        // Unsave property
        icon.classList.remove('fas');
        icon.classList.add('far');
        icon.style.color = '';
        if (text) text.textContent = 'Save';
        showNotification('Property removed from wishlist', 'info');
    }
}

function handleShowMore() {
    const description = document.querySelector('.property-description');
    const hiddenText = `
        <p>The space is perfect for digital nomads, business travelers, or anyone looking for a comfortable stay in Bangalore. We provide fresh linens, towels, and basic toiletries to make your stay hassle-free.</p>
        
        <p>Our building features 24/7 security, power backup, and water supply. The neighborhood is safe and well-lit, making it perfect for solo travelers and professionals.</p>
        
        <p>We're always available to help with recommendations for local attractions, restaurants, and transportation. Feel free to reach out if you need anything during your stay!</p>
    `;
    
    if (showMoreBtn.textContent === 'Show more') {
        description.insertAdjacentHTML('beforeend', hiddenText);
        showMoreBtn.textContent = 'Show less';
    } else {
        const paragraphs = description.querySelectorAll('p');
        for (let i = paragraphs.length - 1; i >= 3; i--) {
            paragraphs[i].remove();
        }
        showMoreBtn.textContent = 'Show more';
    }
}

function showAllAmenities() {
    showNotification('All amenities modal would open here', 'info');
}

function showAllReviews() {
    showNotification('All reviews page would open here', 'info');
}

function scrollToReviews() {
    const reviewsSection = document.querySelector('.reviews-section');
    if (reviewsSection) {
        reviewsSection.scrollIntoView({ behavior: 'smooth' });
    }
}

// Utility Functions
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
            <button class="notification-close" onclick="this.parentElement.parentElement.remove()">
                <i class="fas fa-times"></i>
            </button>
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
        animation: slideIn 0.3s ease-out;
    `;
    
    // Add animation styles
    const style = document.createElement('style');
    style.textContent = `
        @keyframes slideIn {
            from {
                transform: translateX(100%);
                opacity: 0;
            }
            to {
                transform: translateX(0);
                opacity: 1;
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
            cursor: pointer;
            padding: 4px;
            border-radius: 4px;
            transition: background-color 0.2s ease;
        }
        
        .notification-close:hover {
            background: rgba(255, 255, 255, 0.2);
        }
    `;
    
    document.head.appendChild(style);
    document.body.appendChild(notification);
    
    // Auto remove after 5 seconds
    setTimeout(() => {
        if (notification.parentElement) {
            notification.remove();
        }
    }, 5000);
}

// Scroll Effects
window.addEventListener('scroll', function() {
    const bookingCard = document.querySelector('.booking-card');
    const footer = document.querySelector('.footer');
    
    if (bookingCard && footer) {
        const footerRect = footer.getBoundingClientRect();
        const cardRect = bookingCard.getBoundingClientRect();
        
        // Stop sticky behavior when footer is visible
        if (footerRect.top < window.innerHeight && cardRect.bottom > footerRect.top) {
            bookingCard.style.position = 'absolute';
            bookingCard.style.bottom = '24px';
        } else {
            bookingCard.style.position = 'sticky';
            bookingCard.style.bottom = 'auto';
        }
    }
});

// Lazy Loading for Images
function initializeLazyLoading() {
    const images = document.querySelectorAll('img[data-src]');
    
    const imageObserver = new IntersectionObserver((entries, observer) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                const img = entry.target;
                img.src = img.dataset.src;
                img.classList.remove('lazy');
                observer.unobserve(img);
            }
        });
    });
    
    images.forEach(img => imageObserver.observe(img));
}

// Initialize lazy loading if supported
if ('IntersectionObserver' in window) {
    initializeLazyLoading();
}

// Keyboard Navigation
document.addEventListener('keydown', function(e) {
    // ESC key to close dropdowns
    if (e.key === 'Escape') {
        const openDropdowns = document.querySelectorAll('.show');
        openDropdowns.forEach(dropdown => {
            dropdown.classList.remove('show');
        });
    }
    
    // Enter key on thumbnail images
    if (e.key === 'Enter' && e.target.classList.contains('thumbnail-grid')) {
        e.target.click();
    }
});

// Performance Monitoring
if ('performance' in window) {
    window.addEventListener('load', function() {
        setTimeout(() => {
            const perfData = performance.getEntriesByType('navigation')[0];
            console.log('Page load time:', perfData.loadEventEnd - perfData.loadEventStart, 'ms');
        }, 0);
    });
}

// Error Handling
window.addEventListener('error', function(e) {
    console.error('JavaScript error:', e.error);
    // In production, you might want to send this to an error tracking service
});

// Unhandled Promise Rejections
window.addEventListener('unhandledrejection', function(e) {
    console.error('Unhandled promise rejection:', e.reason);
    e.preventDefault();
});

// Export functions for testing
if (typeof module !== 'undefined' && module.exports) {
    module.exports = {
        changeMainImage,
        openGallery,
        handleShare,
        handleSave,
        calculatePricing,
        showNotification
    };
}