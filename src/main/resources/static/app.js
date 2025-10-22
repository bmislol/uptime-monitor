// This event listener waits for the HTML document to be fully loaded
document.addEventListener('DOMContentLoaded', () => {

    // Get references to all the interactive elements we need
    const userSelectAdd = document.getElementById('user-select-add');
    const userSelectView = document.getElementById('user-select-view');
    const statusContainer = document.getElementById('status-container');

    /**
     * Fetches all users from the API and populates the dropdown menus
     */
    async function fetchUsers() {
        try {
            const response = await fetch('/api/users');
            if (!response.ok) {
                throw new Error('Network response was not ok');
            }
            const users = await response.json();

            // Clear the dropdowns (keeping the placeholder)
            userSelectAdd.innerHTML = '<option value="">-- Please choose a user --</option>';
            userSelectView.innerHTML = '<option value="">-- Please choose a user --</option>';

            // Create an <option> for each user and add it to both dropdowns
            users.forEach(user => {
                const option = document.createElement('option');
                option.value = user.id;
                option.textContent = user.username;
                
                userSelectAdd.appendChild(option.cloneNode(true)); // Add to the "Add Endpoint" form
                userSelectView.appendChild(option); // Add to the "View Status" form
            });

        } catch (error) {
            console.error('Error fetching users:', error);
            statusContainer.textContent = 'Could not load users.';
        }
    }

    /**
     * Fetches all endpoints for a specific user ID
     */
    async function fetchEndpoints(userId) {
        if (!userId) {
            statusContainer.innerHTML = ''; // Clear the container if no user is selected
            return;
        }

        try {
            const response = await fetch(`/api/users/${userId}/endpoints`);
            if (!response.ok) {
                throw new Error('Network response was not ok');
            }
            const endpoints = await response.json();
            displayEndpoints(endpoints);

        } catch (error) {
            console.error('Error fetching endpoints:', error);
            statusContainer.innerHTML = '<p class="error">Could not load endpoints.</p>';
        }
    }

    /**
     * Displays the list of endpoints as status cards
     */
    function displayEndpoints(endpoints) {
        statusContainer.innerHTML = ''; // Clear any existing cards

        if (endpoints.length === 0) {
            statusContainer.innerHTML = '<p>This user has no endpoints to monitor.</p>';
            return;
        }

        endpoints.forEach(endpoint => {
            const card = document.createElement('div');
            card.className = 'status-card'; // Base class for styling
            
            // Determine status
            const status = endpoint.lastStatus || 'PENDING'; // Default to PENDING if never checked
            card.classList.add(status.toLowerCase()); // Adds 'up', 'down', or 'pending' class for styling

            // Format data for display
            const lastCheckTime = endpoint.lastCheckedAt 
                ? new Date(endpoint.lastCheckedAt).toLocaleString() 
                : 'Never';
            
            const responseTime = endpoint.responseTimeMs !== undefined ? `${endpoint.responseTimeMs}ms` : 'N/A';

            // Create the card's inner HTML
            card.innerHTML = `
                <h3><span class="status-dot"></span>${endpoint.name}</h3>
                <p class="url">${endpoint.url}</p>
                <div class="meta">
                    <span>Last checked: ${lastCheckTime}</span>
                    <span>Response: ${responseTime}</span>
                </div>
            `;
            
            statusContainer.appendChild(card);
        });
    }

    // --- Event Listeners ---

    // 1. Listen for changes on the "View Status" dropdown
    userSelectView.addEventListener('change', () => {
        fetchEndpoints(userSelectView.value);
    });

    // 2. Initial load
    // Fetch all users as soon as the page loads
    fetchUsers();
});