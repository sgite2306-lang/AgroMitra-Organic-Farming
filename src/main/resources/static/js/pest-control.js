import { api } from '/js/api.js';
import { initLayout, renderState, pestCardHtml, bindDetailDelegation } from '/js/ui.js';

initLayout('pest-control');

const form = document.getElementById('filter-form');
const searchInput = document.getElementById('search-input');
const categoryFilter = document.getElementById('category-filter');
const resetBtn = document.getElementById('reset-btn');
const countEl = document.getElementById('results-count');
const grid = document.getElementById('pest-grid');

const lookups = { pests: new Map() };
bindDetailDelegation(grid, lookups);

async function loadPestControls() {
    renderState(grid, 'Loading...', 'Fetching natural pest control guides from the database.');
    try {
        const items = await api.getPestControls({
            q: searchInput.value,
            category: categoryFilter.value
        });
        lookups.pests = new Map(items.map(item => [item.id, item]));
        countEl.textContent = `Showing ${items.length} natural pest control ${items.length === 1 ? 'guide' : 'guides'}`;

        if (!items.length) {
            renderState(grid, 'No matching pest controls', 'Try another pest name, ingredient, or reset the filter.');
            return;
        }
        grid.innerHTML = items.map(item => pestCardHtml(item)).join('');
    } catch (error) {
        countEl.textContent = '';
        renderState(grid, 'Error loading pest control guides', error.message, true);
    }
}

form.addEventListener('submit', (e) => {
    e.preventDefault();
    loadPestControls();
});
categoryFilter.addEventListener('change', loadPestControls);
resetBtn.addEventListener('click', () => {
    searchInput.value = '';
    categoryFilter.value = '';
    loadPestControls();
});

loadPestControls();
