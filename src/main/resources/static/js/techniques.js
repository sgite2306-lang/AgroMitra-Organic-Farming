import { api } from '/js/api.js';
import { initLayout, renderState, techniqueCardHtml, bindDetailDelegation } from '/js/ui.js';

initLayout('techniques');

const form = document.getElementById('filter-form');
const searchInput = document.getElementById('search-input');
const categoryFilter = document.getElementById('category-filter');
const resetBtn = document.getElementById('reset-btn');
const countEl = document.getElementById('results-count');
const grid = document.getElementById('technique-grid');

const lookups = { techniques: new Map() };
bindDetailDelegation(grid, lookups);

async function loadTechniques() {
    renderState(grid, 'Loading...', 'Fetching sustainable farming techniques from the database.');
    try {
        const items = await api.getTechniques({
            q: searchInput.value,
            category: categoryFilter.value
        });
        lookups.techniques = new Map(items.map(item => [item.id, item]));
        countEl.textContent = `Showing ${items.length} sustainable farming ${items.length === 1 ? 'technique' : 'techniques'}`;

        if (!items.length) {
            renderState(grid, 'No matching techniques', 'Try another keyword or reset the category filter.');
            return;
        }
        grid.innerHTML = items.map(item => techniqueCardHtml(item)).join('');
    } catch (error) {
        countEl.textContent = '';
        renderState(grid, 'Error loading techniques', error.message, true);
    }
}

form.addEventListener('submit', (e) => {
    e.preventDefault();
    loadTechniques();
});
categoryFilter.addEventListener('change', loadTechniques);
resetBtn.addEventListener('click', () => {
    searchInput.value = '';
    categoryFilter.value = '';
    loadTechniques();
});

loadTechniques();
