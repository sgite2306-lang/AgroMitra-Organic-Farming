import { api } from '/js/api.js';
import {
    initLayout,
    renderState,
    fertilizerCardHtml,
    pestCardHtml,
    techniqueCardHtml,
    cropCardHtml,
    bindDetailDelegation
} from '/js/ui.js';

initLayout('search');

const form = document.getElementById('global-search-form');
const input = document.getElementById('global-search-input');
const clearBtn = document.getElementById('clear-search-btn');
const summaryEl = document.getElementById('search-summary');
const resultsEl = document.getElementById('search-results');
const tabs = Array.from(document.querySelectorAll('.tab-btn'));

const urlParams = new URLSearchParams(window.location.search);
let currentType = urlParams.get('type') || 'all';
input.value = urlParams.get('q') || '';

const lookups = {
    fertilizers: new Map(),
    pests: new Map(),
    techniques: new Map(),
    crops: new Map()
};
bindDetailDelegation(resultsEl, lookups);

function updateActiveTab() {
    tabs.forEach(tab => {
        tab.classList.toggle('active', tab.dataset.type === currentType);
    });
}

function updateUrl() {
    const params = new URLSearchParams();
    if (input.value.trim()) params.set('q', input.value.trim());
    if (currentType !== 'all') params.set('type', currentType);
    const qs = params.toString();
    window.history.replaceState({}, '', qs ? `/search.html?${qs}` : '/search.html');
}

async function runSearch() {
    updateActiveTab();
    updateUrl();
    renderState(resultsEl, 'Searching...', 'Querying all organic farming modules.');

    try {
        const res = await api.searchAll(input.value.trim(), currentType);

        lookups.fertilizers = new Map(res.fertilizers.map(x => [x.id, x]));
        lookups.pests = new Map(res.pestControls.map(x => [x.id, x]));
        lookups.techniques = new Map(res.techniques.map(x => [x.id, x]));
        lookups.crops = new Map(res.crops.map(x => [x.id, x]));

        const queryLabel = res.query ? ` for "${res.query}"` : '';
        summaryEl.textContent = `Found ${res.totalCount} ${res.totalCount === 1 ? 'result' : 'results'}${queryLabel}`;

        const cards = [
            ...res.crops.map(item => cropCardHtml(item, true)),
            ...res.fertilizers.map(item => fertilizerCardHtml(item, true)),
            ...res.pestControls.map(item => pestCardHtml(item, true)),
            ...res.techniques.map(item => techniqueCardHtml(item, true))
        ];

        if (!cards.length) {
            renderState(resultsEl, 'No guides found', 'Try a broader keyword such as "neem", "soil", "water", or "tomato".');
            return;
        }
        resultsEl.innerHTML = cards.join('');
    } catch (error) {
        summaryEl.textContent = '';
        renderState(resultsEl, 'Search failed', error.message, true);
    }
}

form.addEventListener('submit', (e) => {
    e.preventDefault();
    runSearch();
});

clearBtn.addEventListener('click', () => {
    input.value = '';
    currentType = 'all';
    runSearch();
});

tabs.forEach(tab => {
    tab.addEventListener('click', () => {
        currentType = tab.dataset.type;
        runSearch();
    });
});

runSearch();
