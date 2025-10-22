// This event listener waits for the HTML document to be fully loaded
document.addEventListener('DOMContentLoaded', () => {

    // Get references to all the interactive elements we need
    const userSelectAdd = document.getElementById('user-select-add');
    const userSelectView = document.getElementById('user-select-view');
    const statusContainer = document.getElementById('status-container');
    const themeToggleButton = document.getElementById('theme-toggle-btn'); 
    const bodyElement = document.body; 
    const feedbackContainer = document.getElementById('feedback-container');

    let currentViewUserId = null;
    let pollingIntervalId = null;

    // --- Theme Toggling ---

    /**
     * Applies the theme based on the preference stored in localStorage
     */
    function applyTheme() {
        const savedTheme = localStorage.getItem('theme');
        if (savedTheme === 'light') {
            bodyElement.classList.add('light-mode');
            themeToggleButton.textContent = 'Switch to Dark Mode';
        } else {
            bodyElement.classList.remove('light-mode');
            themeToggleButton.textContent = 'Switch to Light Mode';
        }
    }

    /**
     * Toggles the theme between light and dark
     */
    function toggleTheme() {
        bodyElement.classList.toggle('light-mode');

        // Save the new preference
        if (bodyElement.classList.contains('light-mode')) {
            localStorage.setItem('theme', 'light');
            themeToggleButton.textContent = 'Switch to Dark Mode';
        } else {
            localStorage.setItem('theme', 'dark');
            themeToggleButton.textContent = 'Switch to Light Mode';
        }
    }

    // --- End Theme Toggling ---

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

    /**
 * Displays a temporary feedback message to the user
 * @param {string} message - The text to display
 * @param {string} type - 'success', 'error', or 'info' for styling
 */
function showFeedback(message, type = 'info') {
    const messageElement = document.createElement('div');
    messageElement.className = `feedback-message ${type}`; // Apply type class
    messageElement.textContent = message;

    feedbackContainer.appendChild(messageElement);

    // Remove the message after 5 seconds
    setTimeout(() => {
        messageElement.style.opacity = '0'; // Start fade out
        // Wait for fade out animation to finish before removing
        setTimeout(() => {
            feedbackContainer.removeChild(messageElement);
        }, 500); // 500ms matches the CSS transition duration
    }, 5000); // 5000 milliseconds = 5 seconds
}

    /**
     * Handles the submission of the "Add User" form
     */
    async function addUser(event) {
        event.preventDefault(); // Prevent the default form submission (page reload)
        
        const usernameInput = document.getElementById('username');
        const username = usernameInput.value.trim(); // Get the value and remove whitespace

        if (!username) {
            alert('Please enter a username.');
            return;
        }

        try {
            const response = await fetch('/api/users', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ username: username }), // Send username as JSON
            });

            if (!response.ok) {
                throw new Error('Network response was not ok');
            }

            // User created successfully!
            console.log('User created:', await response.json());
            usernameInput.value = ''; // Clear the input field
            fetchUsers(); // Refresh the user dropdowns

            // User created successfully!
    console.log('User created:', await response.json());
    usernameInput.value = ''; // Clear the input field
    fetchUsers(); // Refresh the user dropdowns
    showFeedback(`User '${username}' added successfully!`, 'success'); // <-- ADD THIS

        } catch (error) {
            console.error('Error adding user:', error);
            alert('Failed to add user.');
            showFeedback('Error adding user.', 'error'); 
        }
    }

    /**
     * Handles the submission of the "Add Endpoint" form
     */
    async function addEndpoint(event) {
        event.preventDefault(); // Prevent page reload

        const selectedUserId = userSelectAdd.value;
        const endpointNameInput = document.getElementById('endpoint-name');
        const endpointUrlInput = document.getElementById('endpoint-url');

        const name = endpointNameInput.value.trim();
        const url = endpointUrlInput.value.trim();

        if (!selectedUserId) {
            alert('Please select a user.');
            return;
        }
        if (!name || !url) {
            alert('Please enter both name and URL.');
            return;
        }

        try {
            const response = await fetch(`/api/users/${selectedUserId}/endpoints`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ name: name, url: url }), // Send name and URL as JSON
            });

            if (!response.ok) {
                throw new Error('Network response was not ok');
            }

            // Endpoint created successfully!
            console.log('Endpoint created:', await response.json());
            endpointNameInput.value = ''; // Clear the fields
            endpointUrlInput.value = '';

            // If the added endpoint belongs to the currently viewed user, refresh the status list
            if (selectedUserId === userSelectView.value) {
                fetchEndpoints(selectedUserId);
            }
            showFeedback(`Endpoint '${name}' added successfully!`, 'success');

        } catch (error) {
            console.error('Error adding endpoint:', error);
            alert('Failed to add endpoint.');
            showFeedback('Error adding endpoint.', 'error'); 
        }
    }

    // --- Event Listeners ---

    // 0. Listen for clicks on the theme toggle button
    themeToggleButton.addEventListener('click', toggleTheme);

    // 1. Listen for changes on the "View Status" dropdown
    userSelectView.addEventListener('change', () => {
        // Stop any previous polling
        if (pollingIntervalId) {
            clearInterval(pollingIntervalId);
            pollingIntervalId = null;
        }

        currentViewUserId = userSelectView.value; // Store the selected user ID

        fetchEndpoints(currentViewUserId); // Fetch immediately when selected
        showFeedback(`Showing endpoints for user...`, 'info');

        // Start polling ONLY if a valid user is selected
        if (currentViewUserId) {
            pollingIntervalId = setInterval(() => {
                console.log(`Polling for user ID: ${currentViewUserId}...`); // For debugging
                fetchEndpoints(currentViewUserId);
            }, 45000); // 45000 milliseconds = 45 seconds
        }
    });

    // 2. Listen for submission on the "Add User" form
    const addUserForm = document.getElementById('add-user-form');
    addUserForm.addEventListener('submit', addUser); // <-- ADD THIS

    // 3. Listen for submission on the "Add Endpoint" form
    const addEndpointForm = document.getElementById('add-endpoint-form');
    addEndpointForm.addEventListener('submit', addEndpoint); // <-- ADD THIS

    // 4. Initial load
    fetchUsers();
    applyTheme();
});