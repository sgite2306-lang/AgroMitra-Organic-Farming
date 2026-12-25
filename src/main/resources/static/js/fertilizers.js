import { api } from '/js/api.js';
import { initLayout, renderState, fertilizerCardHtml, bindDetailDelegation } from '/js/ui.js';

initLayout('fertilizers');

const form = document.getElementById('filter-form');
const searchInput = document.getElementById('search-input');
const categoryFilter = document.getElementById('category-filter');
const resetBtn = document.getElementById('reset-btn');
const countEl = document.getElementById('results-count');
const grid = document.getElementById('fertilizer-grid');

const lookups = { fertilizers: new Map() };
bindDetailDelegation(grid, lookups);

async function loadFertilizers() {
    renderState(grid, 'Loading...', 'Fetching organic fertilizer guides from the database.');
    try {
        const items = await api.getFertilizers({
            q: searchInput.value,
            category: categoryFilter.value
        });
        lookups.fertilizers = new Map(items.map(item => [item.id, item]));
        countEl.textContent = `Showing ${items.length} organic fertilizer ${items.length === 1 ? 'guide' : 'guides'}`;

        if (!items.length) {
            renderState(grid, 'No matching fertilizers', 'Try clearing the category filter or searching with another keyword.');
            return;
        }
        grid.innerHTML = items.map(item => fertilizerCardHtml(item)).join('');
    } catch (error) {
        countEl.textContent = '';
        renderState(grid, 'Error loading fertilizers', error.message, true);
    }
}

form.addEventListener('submit', (e) => {
    e.preventDefault();
    loadFertilizers();
});
categoryFilter.addEventListener('change', loadFertilizers);
resetBtn.addEventListener('click', () => {
    searchInput.value = '';
    categoryFilter.value = '';
    loadFertilizers();
});

loadFertilizers();
