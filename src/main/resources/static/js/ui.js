// Shared UI shell, XSS escaping, detail modal, toast notifications & card builders

export function escapeHtml(value) {
    if (value === null || value === undefined) return '';
    return String(value)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

export function safeImageUrl(url, fallback) {
    if (!url) return fallback;
    const trimmed = String(url).trim();
    if (trimmed.startsWith('/') || trimmed.startsWith('https://') || trimmed.startsWith('http://')) {
        return escapeHtml(trimmed);
    }
    return fallback;
}

export function initLayout(activeKey = 'home') {
    const header = document.getElementById('site-header');
    const footer = document.getElementById('site-footer');

    const navItems = [
        { key: 'home', label: 'Home', href: '/' },
        { key: 'fertilizers', label: 'Fertilizers', href: '/fertilizers.html' },
        { key: 'pest-control', label: 'Pest Control', href: '/pest-control.html' },
        { key: 'techniques', label: 'Techniques', href: '/techniques.html' },
        { key: 'crops', label: 'Crops', href: '/crops.html' },
        { key: 'search', label: 'Search', href: '/search.html' }
    ];

    if (header) {
        header.innerHTML = `
            <div class="container navbar">
                <a href="/" class="brand">
                    <img src="/assets/images/logo.svg" alt="AgroMitra logo">
                    <span>AgroMitra<small>Organic Farming</small></span>
                </a>
                <button type="button" id="nav-toggle" class="nav-toggle" aria-expanded="false" aria-controls="primary-nav" aria-label="Toggle navigation menu">
                    <span style="font-size:1.25rem; line-height:1;">&#9776;</span>
                </button>
                <nav id="primary-nav" aria-label="Primary navigation">
                    <ul class="nav-links" id="nav-links">
                        ${navItems.map(item => `
                            <li><a href="${item.href}" class="${activeKey === item.key ? 'active' : ''}">${item.label}</a></li>
                        `).join('')}
                        <li><a href="/admin.html" class="nav-admin ${activeKey === 'admin' ? 'active' : ''}">Admin</a></li>
                    </ul>
                </nav>
            </div>
        `;

        const toggle = document.getElementById('nav-toggle');
        const list = document.getElementById('nav-links');
        toggle?.addEventListener('click', () => {
            const isOpen = list.classList.toggle('open');
            toggle.setAttribute('aria-expanded', String(isOpen));
        });
    }

    if (footer) {
        footer.innerHTML = `
            <div class="container">
                <div class="footer-grid">
                    <div>
                        <h3>AgroMitra</h3>
                        <p style="max-width:42ch; color:rgba(255,255,255,0.76);">
                            Empowering farmers with practical organic fertilizers, biological pest defense, water-smart sustainability practices, and season-wise crop plans.
                        </p>
                    </div>
                    <div>
                        <h4>Guidance Modules</h4>
                        <ul>
                            <li><a href="/fertilizers.html">Organic Fertilizers</a></li>
                            <li><a href="/pest-control.html">Natural Pest Control</a></li>
                            <li><a href="/techniques.html">Sustainable Techniques</a></li>
                            <li><a href="/crops.html">Crop Guidance</a></li>
                        </ul>
                    </div>
                    <div>
                        <h4>Quick Links</h4>
                        <ul>
                            <li><a href="/">Home Page</a></li>
                            <li><a href="/search.html">Global Search</a></li>
                            <li><a href="/admin-login.html">Admin Login</a></li>
                            <li><a href="/admin.html">Admin Dashboard</a></li>
                        </ul>
                    </div>
                </div>
                <div class="footer-bottom">
                    <span>&copy; ${new Date().getFullYear()} AgroMitra – Organic Farming Guidance System.</span>
                    <span>Built with Java Spring Boot, MySQL &amp; Vanilla JS</span>
                </div>
            </div>
        `;
    }

    ensureDetailModal();
    ensureToastContainer();
}

function ensureToastContainer() {
    if (!document.getElementById('toast-container')) {
        const el = document.createElement('div');
        el.id = 'toast-container';
        el.className = 'toast-container';
        el.setAttribute('aria-live', 'polite');
        document.body.appendChild(el);
    }
}

export function showToast(message, variant = 'info') {
    ensureToastContainer();
    const container = document.getElementById('toast-container');
    const toast = document.createElement('div');
    toast.className = `toast ${variant}`;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 3600);
}

function ensureDetailModal() {
    if (document.getElementById('detail-modal')) return;
    const dialog = document.createElement('dialog');
    dialog.id = 'detail-modal';
    dialog.className = 'app-modal';
    dialog.innerHTML = `
        <div class="modal-header">
            <div>
                <h2 id="detail-modal-title">Details</h2>
                <div id="detail-modal-badges" class="card-meta" style="margin-bottom:0; margin-top:0.35rem;"></div>
            </div>
            <button type="button" id="detail-modal-close" class="modal-close" aria-label="Close guide">&times;</button>
        </div>
        <div id="detail-modal-body" class="modal-body"></div>
        <div class="modal-footer">
            <button type="button" id="detail-modal-ok" class="btn btn-secondary">Close</button>
        </div>
    `;
    document.body.appendChild(dialog);

    const close = () => dialog.close();
    dialog.querySelector('#detail-modal-close').addEventListener('click', close);
    dialog.querySelector('#detail-modal-ok').addEventListener('click', close);
    dialog.addEventListener('click', (event) => {
        if (event.target === dialog) close();
    });
}

export function openDetailModal({ title, badges = [], html }) {
    ensureDetailModal();
    const dialog = document.getElementById('detail-modal');
    dialog.querySelector('#detail-modal-title').textContent = title;
    dialog.querySelector('#detail-modal-badges').innerHTML = badges
        .map(b => `<span class="badge ${b.variant || ''}">${escapeHtml(b.label)}</span>`)
        .join('');
    dialog.querySelector('#detail-modal-body').innerHTML = html;
    if (!dialog.open) {
        dialog.showModal();
    }
}

export function renderState(container, title, message, isError = false) {
    container.innerHTML = `
        <div class="state-box ${isError ? 'error' : ''}">
            <h3>${escapeHtml(title)}</h3>
            <p style="margin-bottom:0;">${escapeHtml(message)}</p>
        </div>
    `;
}

// Reusable Cards
export function fertilizerCardHtml(item, showModuleBadge = false) {
    return `
        <article class="card">
            <img class="card-media" src="${safeImageUrl(item.imageUrl, '/assets/images/fertilizer.svg')}" alt="${escapeHtml(item.name)}">
            <div class="card-body">
                <div class="card-meta">
                    ${showModuleBadge ? '<span class="badge badge-outline">Fertilizer</span>' : ''}
                    <span class="badge">${escapeHtml(item.category)}</span>
                </div>
                <h3 class="card-title">${escapeHtml(item.name)}</h3>
                <p class="card-text">${escapeHtml(item.description)}</p>
                <div class="card-details-list">
                    <div><strong>Best for:</strong> ${escapeHtml(item.bestForCrops)}</div>
                    <div><strong>Dosage:</strong> ${escapeHtml(item.applicationRate)}</div>
                </div>
                <div class="card-footer">
                    <span style="font-size:0.8rem; color:var(--text-muted);">Organic Input</span>
                    <button type="button" class="btn-link" data-action="view-fertilizer" data-id="${item.id}">View Guide &rarr;</button>
                </div>
            </div>
        </article>
    `;
}

export function pestCardHtml(item, showModuleBadge = false) {
    return `
        <article class="card">
            <img class="card-media" src="${safeImageUrl(item.imageUrl, '/assets/images/pest-control.svg')}" alt="${escapeHtml(item.name)}">
            <div class="card-body">
                <div class="card-meta">
                    ${showModuleBadge ? '<span class="badge badge-outline">Pest Control</span>' : ''}
                    <span class="badge">${escapeHtml(item.category)}</span>
                </div>
                <h3 class="card-title">${escapeHtml(item.name)}</h3>
                <p class="card-text">${escapeHtml(item.description)}</p>
                <div class="card-details-list">
                    <div><strong>Targets:</strong> ${escapeHtml(item.pestTarget)}</div>
                </div>
                <div class="card-footer">
                    <span style="font-size:0.8rem; color:var(--text-muted);">Natural Defense</span>
                    <button type="button" class="btn-link" data-action="view-pest" data-id="${item.id}">View Guide &rarr;</button>
                </div>
            </div>
        </article>
    `;
}

export function techniqueCardHtml(item, showModuleBadge = false) {
    return `
        <article class="card">
            <img class="card-media" src="${safeImageUrl(item.imageUrl, '/assets/images/technique.svg')}" alt="${escapeHtml(item.title)}">
            <div class="card-body">
                <div class="card-meta">
                    ${showModuleBadge ? '<span class="badge badge-outline">Technique</span>' : ''}
                    <span class="badge">${escapeHtml(item.category)}</span>
                </div>
                <h3 class="card-title">${escapeHtml(item.title)}</h3>
                <p class="card-text">${escapeHtml(item.summary)}</p>
                <div class="card-details-list">
                    <div><strong>Season:</strong> ${escapeHtml(item.seasonApplicability)}</div>
                </div>
                <div class="card-footer">
                    <span style="font-size:0.8rem; color:var(--text-muted);">Sustainable Practice</span>
                    <button type="button" class="btn-link" data-action="view-technique" data-id="${item.id}">View Steps &rarr;</button>
                </div>
            </div>
        </article>
    `;
}

export function cropCardHtml(item, showModuleBadge = false) {
    return `
        <article class="card">
            <img class="card-media" src="${safeImageUrl(item.imageUrl, '/assets/images/crop.svg')}" alt="${escapeHtml(item.cropName)}">
            <div class="card-body">
                <div class="card-meta">
                    ${showModuleBadge ? '<span class="badge badge-outline">Crop Guide</span>' : ''}
                    <span class="badge">${escapeHtml(item.cropType)}</span>
                    <span class="badge badge-amber">${escapeHtml(item.season)}</span>
                </div>
                <h3 class="card-title">${escapeHtml(item.cropName)}</h3>
                <p class="card-text">${escapeHtml(item.organicNutrientPlan)}</p>
                <div class="card-details-list">
                    <div><strong>Duration:</strong> ${escapeHtml(item.durationDays)} days</div>
                    <div><strong>Spacing:</strong> ${escapeHtml(item.spacing)}</div>
                </div>
                <div class="card-footer">
                    <span style="font-size:0.8rem; color:var(--text-muted);">${escapeHtml(item.recommendedFertilizerName || 'Organic Plan')}</span>
                    <button type="button" class="btn-link" data-action="view-crop" data-id="${item.id}">View Plan &rarr;</button>
                </div>
            </div>
        </article>
    `;
}

// Reusable Detail Modal Openers
export function showFertilizerDetail(item) {
    openDetailModal({
        title: item.name,
        badges: [{ label: item.category }, { label: 'Organic Fertilizer', variant: 'badge-outline' }],
        html: `
            <div class="modal-section"><h4>Overview</h4><p>${escapeHtml(item.description)}</p></div>
            <div class="modal-grid-meta">
                <div class="meta-tile"><span>Application Rate</span><strong>${escapeHtml(item.applicationRate)}</strong></div>
                <div class="meta-tile"><span>Best For Crops</span><strong>${escapeHtml(item.bestForCrops)}</strong></div>
            </div>
            <div class="modal-section"><h4>Ingredients</h4><p>${escapeHtml(item.ingredients)}</p></div>
            <div class="modal-section"><h4>Preparation Method</h4><p>${escapeHtml(item.preparationMethod)}</p></div>
            <div class="modal-section"><h4>Key Benefits</h4><p>${escapeHtml(item.benefits)}</p></div>
        `
    });
}

export function showPestDetail(item) {
    openDetailModal({
        title: item.name,
        badges: [{ label: item.category }, { label: 'Natural Pest Control', variant: 'badge-outline' }],
        html: `
            <div class="modal-section"><h4>Overview</h4><p>${escapeHtml(item.description)}</p></div>
            <div class="modal-grid-meta">
                <div class="meta-tile"><span>Target Pests</span><strong>${escapeHtml(item.pestTarget)}</strong></div>
                <div class="meta-tile"><span>Effectiveness</span><strong>${escapeHtml(item.effectivenessNotes)}</strong></div>
            </div>
            <div class="modal-section"><h4>Ingredients / Materials</h4><p>${escapeHtml(item.ingredients)}</p></div>
            <div class="modal-section"><h4>Preparation Method</h4><p>${escapeHtml(item.preparationMethod)}</p></div>
            <div class="modal-section"><h4>Application Method</h4><p>${escapeHtml(item.applicationMethod)}</p></div>
            <div class="modal-section modal-callout"><h4>Safety Precautions</h4><p>${escapeHtml(item.precautions)}</p></div>
        `
    });
}

export function showTechniqueDetail(item) {
    openDetailModal({
        title: item.title,
        badges: [{ label: item.category }, { label: item.seasonApplicability, variant: 'badge-amber' }],
        html: `
            <div class="modal-section"><h4>Summary</h4><p>${escapeHtml(item.summary)}</p></div>
            <div class="modal-grid-meta">
                <div class="meta-tile"><span>Season Applicability</span><strong>${escapeHtml(item.seasonApplicability)}</strong></div>
                <div class="meta-tile"><span>Resources Needed</span><strong>${escapeHtml(item.resourceRequirements)}</strong></div>
            </div>
            <div class="modal-section"><h4>Step-by-Step Implementation</h4><p>${escapeHtml(item.detailedSteps)}</p></div>
            <div class="modal-section"><h4>Benefits</h4><p>${escapeHtml(item.benefits)}</p></div>
        `
    });
}

export function showCropDetail(item) {
    const fertLink = item.recommendedFertilizerName
        ? `<strong>${escapeHtml(item.recommendedFertilizerName)}</strong>`
        : 'See nutrient plan below';
    const pestLink = item.recommendedPestControlName
        ? `<strong>${escapeHtml(item.recommendedPestControlName)}</strong>`
        : 'See pest management tips below';

    openDetailModal({
        title: item.cropName,
        badges: [
            { label: item.cropType },
            { label: item.season, variant: 'badge-amber' },
            { label: `${item.durationDays} days`, variant: 'badge-outline' }
        ],
        html: `
            <div class="modal-grid-meta">
                <div class="meta-tile"><span>Soil Type</span><strong>${escapeHtml(item.soilType)}</strong></div>
                <div class="meta-tile"><span>Water Requirement</span><strong>${escapeHtml(item.waterRequirement)}</strong></div>
                <div class="meta-tile"><span>Recommended Spacing</span><strong>${escapeHtml(item.spacing)}</strong></div>
                <div class="meta-tile"><span>Crop Duration</span><strong>${escapeHtml(item.durationDays)} days</strong></div>
                <div class="meta-tile"><span>Recommended Fertilizer</span>${fertLink}</div>
                <div class="meta-tile"><span>Recommended Pest Control</span>${pestLink}</div>
            </div>
            <div class="modal-section"><h4>Organic Nutrient Plan</h4><p>${escapeHtml(item.organicNutrientPlan)}</p></div>
            <div class="modal-section"><h4>Pest Management Tips</h4><p>${escapeHtml(item.pestManagementTips)}</p></div>
            <div class="modal-section"><h4>Harvest &amp; Storage Notes</h4><p>${escapeHtml(item.harvestNotes)}</p></div>
        `
    });
}

export function bindDetailDelegation(container, lookups) {
    container.addEventListener('click', (event) => {
        const button = event.target.closest('[data-action]');
        if (!button) return;
        const id = Number(button.dataset.id);
        const action = button.dataset.action;

        if (action === 'view-fertilizer') {
            const item = lookups.fertilizers?.get(id);
            if (item) showFertilizerDetail(item);
        } else if (action === 'view-pest') {
            const item = lookups.pests?.get(id);
            if (item) showPestDetail(item);
        } else if (action === 'view-technique') {
            const item = lookups.techniques?.get(id);
            if (item) showTechniqueDetail(item);
        } else if (action === 'view-crop') {
            const item = lookups.crops?.get(id);
            if (item) showCropDetail(item);
        }
    });
}
