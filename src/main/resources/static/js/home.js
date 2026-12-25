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

initLayout('home');

const searchForm = document.getElementById('home-search-form');
searchForm.addEventListener('submit', (event) => {
    event.preventDefault();
    const q = document.getElementById('home-search-input').value.trim();
    if (q) {
        window.location.href = `/search.html?q=${encodeURIComponent(q)}`;
    }
});

const lookups = {
    fertilizers: new Map(),
    pests: new Map(),
    techniques: new Map(),
    crops: new Map()
};

const cropsContainer = document.getElementById('featured-crops');
const fertContainer = document.getElementById('featured-fertilizers');
const practicesContainer = document.getElementById('featured-practices');

bindDetailDelegation(cropsContainer, lookups);
bindDetailDelegation(fertContainer, lookups);
bindDetailDelegation(practicesContainer, lookups);

async function loadHome() {
    try {
        const stats = await api.getStats();

        document.getElementById('stat-fertilizers').textContent = stats.fertilizerCount;
        document.getElementById('stat-pests').textContent = stats.pestControlCount;
        document.getElementById('stat-techniques').textContent = stats.techniqueCount;
        document.getElementById('stat-crops').textContent = stats.cropCount;

        document.getElementById('mod-count-fertilizers').textContent = `${stats.fertilizerCount} guides →`;
        document.getElementById('mod-count-pests').textContent = `${stats.pestControlCount} guides →`;
        document.getElementById('mod-count-techniques').textContent = `${stats.techniqueCount} guides →`;
        document.getElementById('mod-count-crops').textContent = `${stats.cropCount} guides →`;

        stats.featuredCrops.forEach(c => lookups.crops.set(c.id, c));
        stats.featuredFertilizers.forEach(f => lookups.fertilizers.set(f.id, f));
        stats.featuredPestControls.forEach(p => lookups.pests.set(p.id, p));
        stats.featuredTechniques.forEach(t => lookups.techniques.set(t.id, t));

        if (stats.featuredCrops.length) {
            cropsContainer.innerHTML = stats.featuredCrops.map(c => cropCardHtml(c)).join('');
        } else {
            renderState(cropsContainer, 'No crop guides yet', 'Add crop guidance from the Admin Dashboard.');
        }

        if (stats.featuredFertilizers.length) {
            fertContainer.innerHTML = stats.featuredFertilizers.map(f => fertilizerCardHtml(f)).join('');
        } else {
            renderState(fertContainer, 'No fertilizers yet', 'Add organic fertilizers from the Admin Dashboard.');
        }

        const mixed = [
            ...stats.featuredPestControls.slice(0, 2).map(p => pestCardHtml(p, true)),
            ...stats.featuredTechniques.slice(0, 1).map(t => techniqueCardHtml(t, true))
        ];
        if (mixed.length) {
            practicesContainer.innerHTML = mixed.join('');
        } else {
            renderState(practicesContainer, 'No practices yet', 'Add pest controls and techniques from the Admin Dashboard.');
        }
    } catch (error) {
        renderState(cropsContainer, 'Unable to load guides', error.message, true);
        renderState(fertContainer, 'Unable to load fertilizers', error.message, true);
        renderState(practicesContainer, 'Unable to load practices', error.message, true);
    }
}

loadHome();
