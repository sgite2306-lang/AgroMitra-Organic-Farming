import { api } from '/js/api.js';
import { initLayout, renderState, cropCardHtml, bindDetailDelegation } from '/js/ui.js';

initLayout('crops');

const form = document.getElementById('filter-form');
const searchInput = document.getElementById('search-input');
const typeFilter = document.getElementById('type-filter');
const seasonFilter = document.getElementById('season-filter');
const resetBtn = document.getElementById('reset-btn');
const countEl = document.getElementById('results-count');
const grid = document.getElementById('crop-grid');

const lookups = { crops: new Map() };
bindDetailDelegation(grid, lookups);

async function loadCrops() {
    renderState(grid, 'Loading...', 'Fetching crop guidance plans from the database.');
    try {
        const items = await api.getCrops({
            q: searchInput.value,
            cropType: typeFilter.value,
            season: seasonFilter.value
        });
        lookups.crops = new Map(items.map(item => [item.id, item]));
        countEl.textContent = `Showing ${items.length} crop ${items.length === 1 ? 'guide' : 'guides'}`;

        if (!items.length) {
            renderState(grid, 'No matching crops', 'Try adjusting the crop type, season, or search query.');
            return;
        }
        grid.innerHTML = items.map(item => cropCardHtml(item)).join('');
    } catch (error) {
        countEl.textContent = '';
        renderState(grid, 'Error loading crop guides', error.message, true);
    }
}

form.addEventListener('submit', (e) => {
    e.preventDefault();
    loadCrops();
});
typeFilter.addEventListener('change', loadCrops);
seasonFilter.addEventListener('change', loadCrops);
resetBtn.addEventListener('click', () => {
    searchInput.value = '';
    typeFilter.value = '';
    seasonFilter.value = '';
    loadCrops();
});

loadCrops();
