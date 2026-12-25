import { api, ApiError } from '/js/api.js';
import { initLayout, escapeHtml, showToast } from '/js/ui.js';

initLayout('admin');

const MODULE_CONFIG = {
    fertilizers: {
        label: 'Organic Fertilizer',
        columns: ['Name', 'Category', 'Application Rate', 'Best For Crops'],
        rowCells: (r) => [
            `<strong>${escapeHtml(r.name)}</strong>`,
            `<span class="badge">${escapeHtml(r.category)}</span>`,
            escapeHtml(r.applicationRate),
            escapeHtml(r.bestForCrops)
        ],
        matchText: (r) => `${r.name} ${r.category} ${r.bestForCrops} ${r.ingredients}`.toLowerCase(),
        displayName: (r) => r.name,
        fields: [
            { name: 'name', label: 'Fertilizer Name', type: 'text', required: true },
            { name: 'category', label: 'Category', type: 'select', required: true,
              options: ['Compost', 'Liquid', 'Biofertilizer', 'Green Manure', 'Mineral'] },
            { name: 'description', label: 'Description', type: 'textarea', full: true, required: true },
            { name: 'ingredients', label: 'Ingredients', type: 'textarea', full: true, required: true },
            { name: 'preparationMethod', label: 'Preparation Method', type: 'textarea', full: true, required: true },
            { name: 'applicationRate', label: 'Application Rate', type: 'text', required: true },
            { name: 'bestForCrops', label: 'Best For Crops', type: 'text', required: true },
            { name: 'benefits', label: 'Benefits', type: 'textarea', full: true, required: true },
            { name: 'imageUrl', label: 'Image URL (optional)', type: 'text', full: true,
              hint: 'Leave blank to use the default AgroMitra illustration.' }
        ],
        list: () => api.getFertilizers(),
        create: (body) => api.createFertilizer(body),
        update: (id, body) => api.updateFertilizer(id, body),
        remove: (id) => api.deleteFertilizer(id)
    },
    'pest-controls': {
        label: 'Natural Pest Control',
        columns: ['Name', 'Category', 'Target Pests', 'Effectiveness'],
        rowCells: (r) => [
            `<strong>${escapeHtml(r.name)}</strong>`,
            `<span class="badge">${escapeHtml(r.category)}</span>`,
            escapeHtml(r.pestTarget),
            escapeHtml(r.effectivenessNotes)
        ],
        matchText: (r) => `${r.name} ${r.category} ${r.pestTarget} ${r.ingredients}`.toLowerCase(),
        displayName: (r) => r.name,
        fields: [
            { name: 'name', label: 'Method Name', type: 'text', required: true },
            { name: 'category', label: 'Category', type: 'select', required: true,
              options: ['Botanical', 'Biological', 'Cultural', 'Physical Trap'] },
            { name: 'pestTarget', label: 'Target Pests', type: 'text', full: true, required: true },
            { name: 'description', label: 'Description', type: 'textarea', full: true, required: true },
            { name: 'ingredients', label: 'Ingredients / Materials', type: 'textarea', full: true, required: true },
            { name: 'preparationMethod', label: 'Preparation Method', type: 'textarea', full: true, required: true },
            { name: 'applicationMethod', label: 'Application Method', type: 'textarea', full: true, required: true },
            { name: 'precautions', label: 'Safety Precautions', type: 'textarea', full: true, required: true },
            { name: 'effectivenessNotes', label: 'Effectiveness Notes', type: 'text', full: true, required: true },
            { name: 'imageUrl', label: 'Image URL (optional)', type: 'text', full: true,
              hint: 'Leave blank to use the default AgroMitra illustration.' }
        ],
        list: () => api.getPestControls(),
        create: (body) => api.createPestControl(body),
        update: (id, body) => api.updatePestControl(id, body),
        remove: (id) => api.deletePestControl(id)
    },
    techniques: {
        label: 'Sustainable Technique',
        columns: ['Title', 'Category', 'Season Applicability', 'Resources'],
        rowCells: (r) => [
            `<strong>${escapeHtml(r.title)}</strong>`,
            `<span class="badge">${escapeHtml(r.category)}</span>`,
            escapeHtml(r.seasonApplicability),
            escapeHtml(r.resourceRequirements)
        ],
        matchText: (r) => `${r.title} ${r.category} ${r.seasonApplicability} ${r.summary}`.toLowerCase(),
        displayName: (r) => r.title,
        fields: [
            { name: 'title', label: 'Technique Title', type: 'text', required: true },
            { name: 'category', label: 'Category', type: 'select', required: true,
              options: ['Soil Health', 'Water Management', 'Cropping System', 'Biodiversity', 'Waste Recycling'] },
            { name: 'summary', label: 'Summary', type: 'textarea', full: true, required: true },
            { name: 'detailedSteps', label: 'Detailed Steps', type: 'textarea', full: true, required: true },
            { name: 'benefits', label: 'Benefits', type: 'textarea', full: true, required: true },
            { name: 'resourceRequirements', label: 'Resource Requirements', type: 'text', required: true },
            { name: 'seasonApplicability', label: 'Season Applicability', type: 'text', required: true },
            { name: 'imageUrl', label: 'Image URL (optional)', type: 'text', full: true,
              hint: 'Leave blank to use the default AgroMitra illustration.' }
        ],
        list: () => api.getTechniques(),
        create: (body) => api.createTechnique(body),
        update: (id, body) => api.updateTechnique(id, body),
        remove: (id) => api.deleteTechnique(id)
    },
    crops: {
        label: 'Crop Guide',
        columns: ['Crop Name', 'Type', 'Season', 'Duration', 'Recommended Fertilizer'],
        rowCells: (r) => [
            `<strong>${escapeHtml(r.cropName)}</strong>`,
            `<span class="badge">${escapeHtml(r.cropType)}</span>`,
            `<span class="badge badge-amber">${escapeHtml(r.season)}</span>`,
            `${escapeHtml(r.durationDays)} days`,
            escapeHtml(r.recommendedFertilizerName || '—')
        ],
        matchText: (r) => `${r.cropName} ${r.cropType} ${r.season} ${r.soilType}`.toLowerCase(),
        displayName: (r) => r.cropName,
        fields: [
            { name: 'cropName', label: 'Crop Name', type: 'text', required: true },
            { name: 'cropType', label: 'Crop Type', type: 'select', required: true,
              options: ['Cereal', 'Vegetable', 'Fruit', 'Pulse', 'Spice', 'Oilseed'] },
            { name: 'season', label: 'Season', type: 'select', required: true,
              options: ['Kharif', 'Rabi', 'Zaid', 'Year-Round'] },
            { name: 'durationDays', label: 'Duration (Days)', type: 'number', required: true, min: 15, max: 730 },
            { name: 'soilType', label: 'Soil Type', type: 'text', full: true, required: true },
            { name: 'waterRequirement', label: 'Water Requirement', type: 'text', required: true },
            { name: 'spacing', label: 'Spacing', type: 'text', required: true },
            { name: 'recommendedFertilizerId', label: 'Recommended Fertilizer (optional)', type: 'relation-fertilizer' },
            { name: 'recommendedPestControlId', label: 'Recommended Pest Control (optional)', type: 'relation-pest' },
            { name: 'organicNutrientPlan', label: 'Organic Nutrient Plan', type: 'textarea', full: true, required: true },
            { name: 'pestManagementTips', label: 'Pest Management Tips', type: 'textarea', full: true, required: true },
            { name: 'harvestNotes', label: 'Harvest Notes', type: 'textarea', full: true, required: true },
            { name: 'imageUrl', label: 'Image URL (optional)', type: 'text', full: true,
              hint: 'Leave blank to use the default AgroMitra illustration.' }
        ],
        list: () => api.getCrops(),
        create: (body) => api.createCrop(body),
        update: (id, body) => api.updateCrop(id, body),
        remove: (id) => api.deleteCrop(id)
    }
};

let currentModule = 'fertilizers';
let cachedRecords = [];
let editingRecord = null;
let pendingDeleteRecord = null;
let fertilizerOptions = [];
let pestOptions = [];

const tableHead = document.getElementById('table-head');
const tableBody = document.getElementById('table-body');
const adminSearch = document.getElementById('admin-search');
const addBtn = document.getElementById('add-record-btn');
const tabs = Array.from(document.querySelectorAll('.admin-tab'));

const crudModal = document.getElementById('crud-modal');
const crudForm = document.getElementById('crud-form');
const crudFields = document.getElementById('crud-fields');
const crudError = document.getElementById('crud-form-error');
const crudTitle = document.getElementById('crud-modal-title');
const crudSubtitle = document.getElementById('crud-modal-subtitle');
const crudSaveBtn = document.getElementById('crud-save-btn');

const deleteModal = document.getElementById('delete-modal');
const deleteMsg = document.getElementById('delete-message');
const deleteConfirmBtn = document.getElementById('delete-confirm-btn');

async function verifySession() {
    try {
        const user = await api.me();
        document.getElementById('admin-greeting').textContent = `Signed in as ${user.fullName}`;
        return true;
    } catch {
        window.location.replace('/admin-login.html');
        return false;
    }
}

async function refreshKpis() {
    try {
        const stats = await api.getStats();
        document.getElementById('kpi-fertilizers').textContent = stats.fertilizerCount;
        document.getElementById('kpi-pests').textContent = stats.pestControlCount;
        document.getElementById('kpi-techniques').textContent = stats.techniqueCount;
        document.getElementById('kpi-crops').textContent = stats.cropCount;
    } catch (error) {
        showToast(error.message, 'error');
    }
}

async function refreshRelationOptions() {
    try {
        const [ferts, pests] = await Promise.all([api.getFertilizers(), api.getPestControls()]);
        fertilizerOptions = ferts;
        pestOptions = pests;
    } catch {
        fertilizerOptions = [];
        pestOptions = [];
    }
}

async function loadModuleTable() {
    const cfg = MODULE_CONFIG[currentModule];
    tabs.forEach(t => t.classList.toggle('active', t.dataset.module === currentModule));
    addBtn.textContent = `+ Add ${cfg.label}`;

    tableHead.innerHTML = `<tr>${cfg.columns.map(c => `<th>${escapeHtml(c)}</th>`).join('')}<th>Actions</th></tr>`;
    tableBody.innerHTML = `<tr><td colspan="${cfg.columns.length + 1}" class="empty-row">Loading records...</td></tr>`;

    try {
        cachedRecords = await cfg.list();
        renderTableRows();
    } catch (error) {
        tableBody.innerHTML = `<tr><td colspan="${cfg.columns.length + 1}" class="empty-row" style="color:var(--danger);">${escapeHtml(error.message)}</td></tr>`;
    }
}

function renderTableRows() {
    const cfg = MODULE_CONFIG[currentModule];
    const term = adminSearch.value.trim().toLowerCase();
    const filtered = term ? cachedRecords.filter(r => cfg.matchText(r).includes(term)) : cachedRecords;

    if (!filtered.length) {
        tableBody.innerHTML = `<tr><td colspan="${cfg.columns.length + 1}" class="empty-row">No matching records found.</td></tr>`;
        return;
    }

    tableBody.innerHTML = filtered.map(record => `
        <tr>
            ${cfg.rowCells(record).map(cell => `<td>${cell}</td>`).join('')}
            <td>
                <div class="actions-cell">
                    <button type="button" class="btn btn-secondary btn-sm" data-edit-id="${record.id}">Edit</button>
                    <button type="button" class="btn btn-danger btn-sm" data-delete-id="${record.id}">Delete</button>
                </div>
            </td>
        </tr>
    `).join('');
}

async function openCrudModal(record = null) {
    const cfg = MODULE_CONFIG[currentModule];
    editingRecord = record;
    crudError.hidden = true;
    crudTitle.textContent = record ? `Edit ${cfg.label}` : `Add ${cfg.label}`;
    crudSubtitle.textContent = record
        ? `Updating "${cfg.displayName(record)}"`
        : 'All fields marked required are validated by the server.';

    if (currentModule === 'crops') {
        await refreshRelationOptions();
    }

    crudFields.innerHTML = cfg.fields.map(field => {
        const value = record?.[field.name] ?? '';
        const spanClass = field.full ? 'full-span' : '';
        const reqAttr = field.required ? 'required' : '';
        const hintHtml = field.hint ? `<span class="field-hint">${escapeHtml(field.hint)}</span>` : '';

        if (field.type === 'textarea') {
            return `
                <div class="form-group ${spanClass}">
                    <label for="f-${field.name}">${escapeHtml(field.label)}</label>
                    <textarea id="f-${field.name}" name="${field.name}" class="form-control" ${reqAttr}>${escapeHtml(value)}</textarea>
                    ${hintHtml}
                </div>
            `;
        }

        if (field.type === 'select') {
            return `
                <div class="form-group ${spanClass}">
                    <label for="f-${field.name}">${escapeHtml(field.label)}</label>
                    <select id="f-${field.name}" name="${field.name}" class="form-control" style="width:100%;" ${reqAttr}>
                        <option value="">Select ${escapeHtml(field.label)}</option>
                        ${field.options.map(opt => `
                            <option value="${escapeHtml(opt)}" ${value === opt ? 'selected' : ''}>${escapeHtml(opt)}</option>
                        `).join('')}
                    </select>
                </div>
            `;
        }

        if (field.type === 'relation-fertilizer') {
            return `
                <div class="form-group ${spanClass}">
                    <label for="f-${field.name}">${escapeHtml(field.label)}</label>
                    <select id="f-${field.name}" name="${field.name}" class="form-control" style="width:100%;">
                        <option value="">None</option>
                        ${fertilizerOptions.map(opt => `
                            <option value="${opt.id}" ${Number(value) === opt.id ? 'selected' : ''}>${escapeHtml(opt.name)} (${escapeHtml(opt.category)})</option>
                        `).join('')}
                    </select>
                </div>
            `;
        }

        if (field.type === 'relation-pest') {
            return `
                <div class="form-group ${spanClass}">
                    <label for="f-${field.name}">${escapeHtml(field.label)}</label>
                    <select id="f-${field.name}" name="${field.name}" class="form-control" style="width:100%;">
                        <option value="">None</option>
                        ${pestOptions.map(opt => `
                            <option value="${opt.id}" ${Number(value) === opt.id ? 'selected' : ''}>${escapeHtml(opt.name)} (${escapeHtml(opt.category)})</option>
                        `).join('')}
                    </select>
                </div>
            `;
        }

        const extraAttrs = field.type === 'number'
            ? `min="${field.min ?? 1}" max="${field.max ?? 9999}"`
            : '';

        return `
            <div class="form-group ${spanClass}">
                <label for="f-${field.name}">${escapeHtml(field.label)}</label>
                <input id="f-${field.name}" name="${field.name}" type="${field.type}" class="form-control" value="${escapeHtml(value)}" ${extraAttrs} ${reqAttr}>
                ${hintHtml}
            </div>
        `;
    }).join('');

    crudModal.showModal();
}

function buildPayloadFromForm() {
    const cfg = MODULE_CONFIG[currentModule];
    const formData = new FormData(crudForm);
    const payload = {};

    cfg.fields.forEach(field => {
        const raw = (formData.get(field.name) ?? '').toString().trim();
        if (field.type === 'number') {
            payload[field.name] = raw === '' ? null : Number(raw);
        } else if (field.type === 'relation-fertilizer' || field.type === 'relation-pest') {
            payload[field.name] = raw === '' ? null : Number(raw);
        } else {
            payload[field.name] = raw === '' ? null : raw;
        }
    });

    return payload;
}

crudForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    const cfg = MODULE_CONFIG[currentModule];
    crudError.hidden = true;
    crudSaveBtn.disabled = true;
    crudSaveBtn.textContent = 'Saving...';

    try {
        const payload = buildPayloadFromForm();
        if (editingRecord) {
            await cfg.update(editingRecord.id, payload);
            showToast(`${cfg.label} updated successfully.`, 'success');
        } else {
            await cfg.create(payload);
            showToast(`${cfg.label} created successfully.`, 'success');
        }
        crudModal.close();
        await Promise.all([loadModuleTable(), refreshKpis()]);
    } catch (error) {
        if (error instanceof ApiError && error.status === 401) {
            window.location.replace('/admin-login.html');
            return;
        }
        const fieldMsgs = error.fieldErrors ? Object.values(error.fieldErrors).join(' ') : '';
        crudError.textContent = fieldMsgs ? `${error.message} ${fieldMsgs}` : error.message;
        crudError.hidden = false;
    } finally {
        crudSaveBtn.disabled = false;
        crudSaveBtn.textContent = 'Save Record';
    }
});

// Delete flow
function openDeleteModal(record) {
    const cfg = MODULE_CONFIG[currentModule];
    pendingDeleteRecord = record;
    deleteMsg.textContent = `Are you sure you want to permanently delete "${cfg.displayName(record)}"? This action cannot be undone.`;
    deleteModal.showModal();
}

deleteConfirmBtn.addEventListener('click', async () => {
    if (!pendingDeleteRecord) return;
    const cfg = MODULE_CONFIG[currentModule];
    deleteConfirmBtn.disabled = true;
    deleteConfirmBtn.textContent = 'Deleting...';

    try {
        await cfg.remove(pendingDeleteRecord.id);
        deleteModal.close();
        showToast(`${cfg.label} deleted.`, 'success');
        pendingDeleteRecord = null;
        await Promise.all([loadModuleTable(), refreshKpis()]);
    } catch (error) {
        if (error instanceof ApiError && error.status === 401) {
            window.location.replace('/admin-login.html');
            return;
        }
        showToast(error.message, 'error');
    } finally {
        deleteConfirmBtn.disabled = false;
        deleteConfirmBtn.textContent = 'Delete';
    }
});

// Event Wiring
tabs.forEach(tab => {
    tab.addEventListener('click', () => {
        currentModule = tab.dataset.module;
        adminSearch.value = '';
        loadModuleTable();
    });
});

adminSearch.addEventListener('input', renderTableRows);
addBtn.addEventListener('click', () => openCrudModal(null));

tableBody.addEventListener('click', (event) => {
    const editBtn = event.target.closest('[data-edit-id]');
    if (editBtn) {
        const rec = cachedRecords.find(r => r.id === Number(editBtn.dataset.editId));
        if (rec) openCrudModal(rec);
        return;
    }
    const delBtn = event.target.closest('[data-delete-id]');
    if (delBtn) {
        const rec = cachedRecords.find(r => r.id === Number(delBtn.dataset.deleteId));
        if (rec) openDeleteModal(rec);
    }
});

document.getElementById('crud-close-btn').addEventListener('click', () => crudModal.close());
document.getElementById('crud-cancel-btn').addEventListener('click', () => crudModal.close());
crudModal.addEventListener('click', (e) => { if (e.target === crudModal) crudModal.close(); });

document.getElementById('delete-close-btn').addEventListener('click', () => deleteModal.close());
document.getElementById('delete-cancel-btn').addEventListener('click', () => deleteModal.close());
deleteModal.addEventListener('click', (e) => { if (e.target === deleteModal) deleteModal.close(); });

document.getElementById('logout-btn').addEventListener('click', async () => {
    try {
        await api.logout();
    } finally {
        window.location.replace('/admin-login.html');
    }
});

// Change password modal wiring
const passwordModal = document.getElementById('password-modal');
const passwordForm = document.getElementById('password-form');
const passwordError = document.getElementById('password-error');
const passwordSaveBtn = document.getElementById('password-save-btn');

document.getElementById('change-password-btn').addEventListener('click', () => {
    passwordForm.reset();
    passwordError.hidden = true;
    passwordModal.showModal();
});
document.getElementById('password-close-btn').addEventListener('click', () => passwordModal.close());
document.getElementById('password-cancel-btn').addEventListener('click', () => passwordModal.close());
passwordModal.addEventListener('click', (e) => { if (e.target === passwordModal) passwordModal.close(); });

passwordForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    passwordError.hidden = true;

    const currentPassword = document.getElementById('pw-current').value;
    const newPassword = document.getElementById('pw-new').value;
    const confirmPassword = document.getElementById('pw-confirm').value;

    if (newPassword !== confirmPassword) {
        passwordError.textContent = 'New password and confirmation do not match.';
        passwordError.hidden = false;
        return;
    }

    passwordSaveBtn.disabled = true;
    passwordSaveBtn.textContent = 'Updating...';

    try {
        await api.changePassword(currentPassword, newPassword, confirmPassword);
        passwordModal.close();
        passwordForm.reset();
        showToast('Password updated successfully.', 'success');
    } catch (error) {
        const fieldMsgs = error.fieldErrors ? Object.values(error.fieldErrors).join(' ') : '';
        passwordError.textContent = fieldMsgs ? `${error.message} ${fieldMsgs}` : error.message;
        passwordError.hidden = false;
    } finally {
        passwordSaveBtn.disabled = false;
        passwordSaveBtn.textContent = 'Update Password';
    }
});

async function initAdmin() {
    const ok = await verifySession();
    if (!ok) return;
    await Promise.all([refreshKpis(), loadModuleTable()]);
}

initAdmin();
