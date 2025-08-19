// Main JavaScript for TribeOne Colive

// DOM Content Loaded
document.addEventListener('DOMContentLoaded', function() {
    initializeNavigation();
    initializeSearch();
    initializeAnimations();
    initializeInteractiveElements();
});

// Navigation functionality
function initializeNavigation() {
    const menuToggle = document.querySelector('.menu-toggle');
    const dropdownMenu = document.querySelector('.dropdown-menu');
    
    if (menuToggle && dropdownMenu) {
        menuToggle.addEventListener('click', function(e) {
            e.stopPropagation();
            dropdownMenu.style.display = dropdownMenu.style.display === 'block' ? 'none' : 'block';
        });
        
        // Close dropdown when clicking outside
        document.addEventListener('click', function() {
            dropdownMenu.style.display = 'none';
        });
        
        dropdownMenu.addEventListener('click', function(e) {
            e.stopPropagation();
        });
    }
    
    // Navbar scroll effect
    const navbar = document.querySelector('.navbar');
    if (navbar) {
        window.addEventListener('scroll', function() {
            if (window.scrollY > 50) {
                navbar.style.boxShadow = '0 2px 8px rgba(0,0,0,0.1)';
            } else {
                navbar.style.boxShadow = '0 1px 0 rgba(0,0,0,0.1)';
            }
        });
    }
}

// Search functionality
function initializeSearch() {
    const searchButtons = document.querySelectorAll('.search-btn, .search-button');
    const searchInputs = document.querySelectorAll('.search-field input, .search-item input');
    
    // Handle search button clicks
    searchButtons.forEach(button => {
        button.addEventListener('click', function(e) {
            e.preventDefault();
            handleSearch();
        });
    });
    
    // Handle Enter key in search inputs
    searchInputs.forEach(input => {
        input.addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                e.preventDefault();
                handleSearch();
            }
        });
    });
    
    // Search input focus effects
    searchInputs.forEach(input => {
        input.addEventListener('focus', function() {
            this.parentElement.style.borderColor = '#FF5A5F';
        });
        
        input.addEventListener('blur', function() {
            this.parentElement.style.borderColor = '#ddd';
        });
    });
}

function handleSearch() {
    const locationInput = document.querySelector('.search-field input, .search-item input[placeholder*="Where"]');
    const location = locationInput ? locationInput.value.trim() : '';
    
    if (location) {
        // In a real application, this would redirect to search results
        console.log('Searching for properties in:', location);
        // For demo purposes, show an alert
        showNotification(`Searching for coliving spaces in ${location}...`, 'info');
        
        // Simulate search redirect
        setTimeout(() => {
            // window.location.href = `/search?location=${encodeURIComponent(location)}`;
            console.log('Would redirect to search results');
        }, 1500);
    } else {
        showNotification('Please enter a location to search', 'warning');
    }
}

// Animations and scroll effects
function initializeAnimations() {
    // Intersection Observer for fade-in animations
    const observerOptions = {
        threshold: 0.1,
        rootMargin: '0px 0px -50px 0px'
    };
    
    const observer = new IntersectionObserver(function(entries) {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.style.opacity = '1';
                entry.target.style.transform = 'translateY(0)';
            }
        });
    }, observerOptions);
    
    // Observe elements for animation
    const animatedElements = document.querySelectorAll('.feature-card, .destination-card, .cta-content');
    animatedElements.forEach(el => {
        el.style.opacity = '0';
        el.style.transform = 'translateY(30px)';
        el.style.transition = 'opacity 0.6s ease-out, transform 0.6s ease-out';
        observer.observe(el);
    });
    
    // Smooth scrolling for anchor links
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function(e) {
            e.preventDefault();
            const target = document.querySelector(this.getAttribute('href'));
            if (target) {
                target.scrollIntoView({
                    behavior: 'smooth',
                    block: 'start'
                });
            }
        });
    });
}

// Interactive elements
function initializeInteractiveElements() {
    // Destination card clicks
    const destinationCards = document.querySelectorAll('.destination-card');
    destinationCards.forEach(card => {
        card.addEventListener('click', function() {
            const cityName = this.querySelector('h3').textContent;
            showNotification(`Exploring ${cityName} properties...`, 'info');
            
            // In a real application, this would redirect to city-specific listings
            setTimeout(() => {
                // window.location.href = `/properties?city=${encodeURIComponent(cityName)}`;
                console.log(`Would show properties in ${cityName}`);
            }, 1000);
        });
        
        // Add hover effect
        card.addEventListener('mouseenter', function() {
            this.style.transform = 'translateY(-8px)';
        });
        
        card.addEventListener('mouseleave', function() {
            this.style.transform = 'translateY(-4px)';
        });
    });
    
    // Feature card interactions
    const featureCards = document.querySelectorAll('.feature-card');
    featureCards.forEach(card => {
        card.addEventListener('mouseenter', function() {
            this.style.transform = 'translateY(-8px) scale(1.02)';
        });
        
        card.addEventListener('mouseleave', function() {
            this.style.transform = 'translateY(-4px) scale(1)';
        });
    });
    
    // CTA button interactions
    const ctaButtons = document.querySelectorAll('.btn');
    ctaButtons.forEach(button => {
        button.addEventListener('click', function(e) {
            const href = this.getAttribute('href');
            if (href && (href.startsWith('/') || href.startsWith('#'))) {
                e.preventDefault();
                const action = href.includes('search') ? 'search' : 
                              href.includes('host') ? 'hosting' : 'navigation';
                
                showNotification(`Redirecting to ${action} page...`, 'info');
                
                setTimeout(() => {
                    // window.location.href = href;
                    console.log(`Would redirect to ${href}`);
                }, 1000);
            }
        });
    });
}

// Utility functions
function showNotification(message, type = 'info') {
    // Remove existing notifications
    const existingNotification = document.querySelector('.notification');
    if (existingNotification) {
        existingNotification.remove();
    }
    
    // Create notification element
    const notification = document.createElement('div');
    notification.className = `notification notification-${type}`;
    notification.textContent = message;
    
    // Style the notification
    Object.assign(notification.style, {
        position: 'fixed',
        top: '100px',
        right: '24px',
        background: type === 'info' ? '#FF5A5F' : 
                   type === 'warning' ? '#FFA500' : 
                   type === 'success' ? '#28a745' : '#dc3545',
        color: 'white',
        padding: '16px 24px',
        borderRadius: '8px',
        boxShadow: '0 4px 16px rgba(0,0,0,0.15)',
        zIndex: '9999',
        fontSize: '14px',
        fontWeight: '500',
        maxWidth: '300px',
        transform: 'translateX(100%)',
        transition: 'transform 0.3s ease-out',
        cursor: 'pointer'
    });
    
    // Add to page
    document.body.appendChild(notification);
    
    // Animate in
    setTimeout(() => {
        notification.style.transform = 'translateX(0)';
    }, 100);
    
    // Auto remove after 3 seconds
    setTimeout(() => {
        notification.style.transform = 'translateX(100%)';
        setTimeout(() => {
            if (notification.parentNode) {
                notification.remove();
            }
        }, 300);
    }, 3000);
    
    // Remove on click
    notification.addEventListener('click', () => {
        notification.style.transform = 'translateX(100%)';
        setTimeout(() => {
            if (notification.parentNode) {
                notification.remove();
            }
        }, 300);
    });
}

// Form validation utilities
function validateEmail(email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

function validatePhone(phone) {
    const phoneRegex = /^[\+]?[1-9][\d]{0,15}$/;
    return phoneRegex.test(phone.replace(/\s/g, ''));
}

// Local storage utilities
function saveToLocalStorage(key, value) {
    try {
        localStorage.setItem(key, JSON.stringify(value));
        return true;
    } catch (e) {
        console.error('Failed to save to localStorage:', e);
        return false;
    }
}

function getFromLocalStorage(key) {
    try {
        const item = localStorage.getItem(key);
        return item ? JSON.parse(item) : null;
    } catch (e) {
        console.error('Failed to get from localStorage:', e);
        return null;
    }
}

// Export functions for use in other scripts
window.TribeOne = {
    showNotification,
    validateEmail,
    validatePhone,
    saveToLocalStorage,
    getFromLocalStorage
};