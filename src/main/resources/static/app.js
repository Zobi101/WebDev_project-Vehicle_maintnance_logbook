'use strict';

// Fleet Logbook frontend: talks to the REST API with fetch().
// Views are switched with hash routes (#/vehicles, #/vehicles/ABC-123, #/records?status=PENDING), so the back/forward buttons and page refresh keep working.

const STATUS_LABELS = {
    PENDING: 'Pending',
    IN_PROGRESS: 'In progress',
    COMPLETED: 'Completed',
};

const $ = (id) => document.getElementById(id);


// The Basic auth token (base64 of "username:password") is kept in sessionStorage so a page refresh doesn't log you out

const CREDENTIALS_KEY = 'logbook.credentials';

let currentUser = null; // { username, role } from GET /api/me

function getCredentials() {
    try {
        return sessionStorage.getItem(CREDENTIALS_KEY);
    } catch {
        return null;
    }
}

function setCredentials(value) {
    try {
        if (value) {
            sessionStorage.setItem(CREDENTIALS_KEY, value);
        } else {
            sessionStorage.removeItem(CREDENTIALS_KEY);
        }
    } catch {
        // Storage blocked: login still works until the page is reloaded
    }
    memoryCredentials = value;
}

let memoryCredentials = getCredentials();

function isAdmin() {
    return currentUser?.role === 'ROLE_ADMIN';
}

function toBasicToken(username, password) {
    const bytes = new TextEncoder().encode(`${username}:${password}`);
    return btoa(String.fromCharCode(...bytes)); // Only accepts Latin-1
}


// API helper: calls fetch()

class ApiError extends Error {
    constructor(status, problem) {
        super(problem?.detail || `Request failed (HTTP ${status})`);
        this.status = status;
        this.fieldErrors = problem?.errors || {}; // field -> message, from GlobalExceptionHandler
    }
}

async function api(method, path, body) {
    const headers = {
        Accept: 'application/json',
        // Makes Spring answer 401 without a WWW-Authenticate header, so the browser's own login popup never appears
        'X-Requested-With': 'XMLHttpRequest',
    };
    if (memoryCredentials) {
        headers.Authorization = `Basic ${memoryCredentials}`;
    }
    if (body !== undefined) {
        headers['Content-Type'] = 'application/json';
    }

    const response = await fetch(path, {
        method,
        headers,
        body: body === undefined ? undefined : JSON.stringify(body),
    });

    if (response.status === 204) {
        return null;
    }

    const text = await response.text();
    let data = null;
    if (text) {
        try {
            data = JSON.parse(text);
        } catch {
            data = null;
        }
    }

    if (response.status === 401) {
        logout();
        throw new ApiError(401, { detail: 'Please log in again.' });
    }
    if (response.status === 403) {
        throw new ApiError(403, { detail: 'You do not have permission to do that.' });
    }
    if (!response.ok) {
        throw new ApiError(response.status, data);
    }
    return data;
}


// Messages

let messageTimer = null;

function showMessage(text, isError = false) {
    const el = $('message');
    el.textContent = text;
    el.dataset.type = isError ? 'error' : 'success';
    clearTimeout(messageTimer);
    messageTimer = setTimeout(() => {
        el.textContent = '';
    }, 5000);
}

function showError(error) {
    showMessage(error.message || String(error), true);
}


// Login / logout

function showLogin() {
    $('app').hidden = true;
    $('login-view').hidden = false;
    $('login-username').focus();
}

function showApp() {
    $('login-view').hidden = true;
    $('app').hidden = false;
    $('current-username').textContent = currentUser.username;
    $('current-role').textContent = isAdmin() ? 'Admin' : 'User';
    // Hiding buttons is only a convenience: the server enforces every rule anyway
    document.querySelectorAll('.admin-only').forEach((el) => {
        el.hidden = !isAdmin();
    });
}

async function handleLogin(event) {
    event.preventDefault();
    const username = $('login-username').value.trim();
    const password = $('login-password').value;
    $('login-error').textContent = '';

    setCredentials(toBasicToken(username, password));
    try {
        currentUser = await api('GET', '/api/me');
    } catch (error) {
        setCredentials(null);
        $('login-error').textContent = error.status === 401
            ? 'Wrong username or password.'
            : error.message;
        return;
    }

    $('login-form').reset();
    showApp();
    if (!location.hash || location.hash === '#/') {
        location.hash = '#/vehicles';
    } else {
        renderRoute();
    }
}

// Stateless Basic auth, no server session, logging out just means forgetting the credentials
function logout() {
    setCredentials(null);
    currentUser = null;
    document.querySelectorAll('dialog[open]').forEach((d) => d.close());
    showLogin();
}


// Routing

const VIEWS = ['vehicles-view', 'vehicle-detail-view', 'records-view'];

function showView(id) {
    VIEWS.forEach((view) => {
        $(view).hidden = view !== id;
    });
}

function parseRoute() {
    const hash = location.hash.replace(/^#/, '') || '/vehicles';
    const [path, query = ''] = hash.split('?');
    const parts = path.split('/').filter(Boolean).map(decodeURIComponent);
    return { parts, params: new URLSearchParams(query) };
}

async function renderRoute() {
    if (!currentUser) {
        return;
    }
    const { parts, params } = parseRoute();

    // Highlight the current section in the top navigation (a vehicle's page belongs to "Vehicles")
    const section = parts[0] === 'records' ? 'records' : 'vehicles';
    document.querySelectorAll('.nav a').forEach((a) => {
        if (a.dataset.nav === section) {
            a.setAttribute('aria-current', 'page');
        } else {
            a.removeAttribute('aria-current');
        }
    });

    try {
        if (parts[0] === 'vehicles' && parts[1]) {
            showView('vehicle-detail-view');
            await renderVehicleDetail(parts[1]);
        } else if (parts[0] === 'records') {
            showView('records-view');
            await renderRecords(params.get('status') || '');
        } else {
            showView('vehicles-view');
            await renderVehicles();
        }
    } catch (error) {
        showError(error);
    }
}

// Re-render the current view after a change
function refresh() {
    return renderRoute();
}


// Small DOM helpers. Data from the API is  set with textContent

function cell(content, className) {
    const td = document.createElement('td');
    if (content instanceof Node) {
        td.append(content);
    } else {
        td.textContent = content ?? '';
    }
    if (className) {
        td.className = className;
    }
    return td;
}

// variant: '' for a normal button, or 'btn-danger' for destructive actions (see style.css)
function button(label, onClick, variant = '') {
    const b = document.createElement('button');
    b.type = 'button';
    b.className = `btn btn-sm ${variant}`.trim();
    b.textContent = label;
    b.addEventListener('click', onClick);
    return b;
}

function link(label, href, className) {
    const a = document.createElement('a');
    a.href = href;
    a.textContent = label;
    if (className) {
        a.className = className;
    }
    return a;
}

// Wraps row buttons so they sit in one line with even spacing
function actionGroup(...children) {
    const div = document.createElement('div');
    div.className = 'row-actions';
    div.append(...children);
    return div;
}

function vehicleHref(plate) {
    return `#/vehicles/${encodeURIComponent(plate)}`;
}

function formatCost(cost) {
    return Number(cost).toFixed(2);
}

function emptyRow(tbody, columns, text) {
    const tr = document.createElement('tr');
    const td = cell(text, 'empty');
    td.colSpan = columns;
    tr.append(td);
    tbody.append(tr);
}


// Vehicles

async function renderVehicles() {
    const vehicles = await api('GET', '/api/vehicles');
    const tbody = $('vehicles-body');
    tbody.replaceChildren();

    if (vehicles.length === 0) {
        emptyRow(tbody, 5, 'No vehicles yet.');
        return;
    }

    for (const v of vehicles) {
        const actions = actionGroup(link('History', vehicleHref(v.licensePlate), 'btn btn-sm'));
        if (isAdmin()) {
            actions.append(
                button('Edit', () => openVehicleDialog(v)),
                button('Delete', () => deleteVehicle(v.licensePlate), 'btn-danger'),
            );
        }

        const tr = document.createElement('tr');
        tr.append(
            cell(link(v.licensePlate, vehicleHref(v.licensePlate)), 'plate'),
            cell(v.brand),
            cell(v.model),
            cell(String(v.yearOfManufacture), 'num'),
            cell(actions, 'actions'),
        );
        tbody.append(tr);
    }
}

let detailVehicle = null; // the vehicle shown on the detail view

async function renderVehicleDetail(plate) {
    const [vehicle, records] = await Promise.all([
        api('GET', `/api/vehicles/${encodeURIComponent(plate)}`),
        api('GET', `/api/vehicles/${encodeURIComponent(plate)}/service-records`),
    ]);
    detailVehicle = vehicle;

    $('detail-title').textContent = vehicle.licensePlate;
    $('detail-brand').textContent = vehicle.brand;
    $('detail-model').textContent = vehicle.model;
    $('detail-year').textContent = String(vehicle.yearOfManufacture);

    renderRecordRows($('detail-records-body'), records, { showVehicle: false });
}

async function deleteVehicle(plate) {
    const ok = confirm(`Delete vehicle ${plate}?\n\nIts whole service history will be deleted too. This cannot be undone.`);
    if (!ok) {
        return;
    }
    try {
        await api('DELETE', `/api/vehicles/${encodeURIComponent(plate)}`);
        showMessage(`Vehicle ${plate} deleted.`);
        if (parseRoute().parts[0] === 'vehicles' && parseRoute().parts[1]) {
            location.hash = '#/vehicles';
        } else {
            await refresh();
        }
    } catch (error) {
        showError(error);
    }
}

// The plate the dialog is editing, or null when adding a new vehicle
let editingPlate = null;

function openVehicleDialog(vehicle) {
    const form = $('vehicle-form');
    form.reset();
    clearFormErrors(form);
    editingPlate = vehicle ? vehicle.licensePlate : null;
    $('vehicle-form-title').textContent = vehicle ? `Edit vehicle ${vehicle.licensePlate}` : 'Add vehicle';

    if (vehicle) {
        form.elements.licensePlate.value = vehicle.licensePlate;
        form.elements.brand.value = vehicle.brand;
        form.elements.model.value = vehicle.model;
        form.elements.yearOfManufacture.value = vehicle.yearOfManufacture;
    }
    $('vehicle-dialog').showModal();
}

async function submitVehicle(event) {
    event.preventDefault();
    const form = event.target;
    clearFormErrors(form);

    const year = form.elements.yearOfManufacture.value;
    const body = {
        licensePlate: form.elements.licensePlate.value,
        brand: form.elements.brand.value,
        model: form.elements.model.value,
        yearOfManufacture: year === '' ? null : Number(year),
    };

    try {
        const saved = editingPlate
            ? await api('PUT', `/api/vehicles/${encodeURIComponent(editingPlate)}`, body)
            : await api('POST', '/api/vehicles', body);
        $('vehicle-dialog').close();
        showMessage(editingPlate ? `Vehicle ${saved.licensePlate} updated.` : `Vehicle ${saved.licensePlate} added.`);

        // If the plate was renamed while looking at its detail page, follow it to the new URL
        const { parts } = parseRoute();
        if (editingPlate && parts[0] === 'vehicles' && parts[1] && saved.licensePlate !== editingPlate) {
            location.hash = vehicleHref(saved.licensePlate);
        } else {
            await refresh();
        }
    } catch (error) {
        showFormErrors(form, error);
    }
}


// Service records

async function renderRecords(status) {
    $('status-filter').value = status;
    const query = status ? `?status=${encodeURIComponent(status)}` : '';
    const records = await api('GET', `/api/service-records${query}`);
    renderRecordRows($('records-body'), records, { showVehicle: true });
}

function renderRecordRows(tbody, records, { showVehicle }) {
    tbody.replaceChildren();
    const columns = showVehicle ? 6 : 5;

    if (records.length === 0) {
        emptyRow(tbody, columns, 'No service records.');
        return;
    }

    for (const r of records) {
        const tr = document.createElement('tr');
        tr.append(cell(r.serviceDate, 'date'));
        if (showVehicle) {
            tr.append(cell(link(r.vehicleLicensePlate, vehicleHref(r.vehicleLicensePlate)), 'plate'));
        }
        tr.append(cell(r.description, 'desc'), cell(formatCost(r.cost), 'num'), cell(statusSelect(r)));

        const actions = actionGroup();
        if (isAdmin()) {
            actions.append(
                button('Edit', () => openRecordDialog(r)),
                button('Delete', () => deleteRecord(r), 'btn-danger'),
            );
        }
        tr.append(cell(actions, 'actions'));
        tbody.append(tr);
    }
}

// Both roles may change the status. If the server refuses (e.g. completing a future-dated service),
// the select goes back to the old value and the reason is shown.
function statusSelect(record) {
    const select = document.createElement('select');
    select.className = 'status-select';
    select.setAttribute('aria-label', `Status of record ${record.id}`);
    for (const [value, label] of Object.entries(STATUS_LABELS)) {
        select.append(new Option(label, value, false, value === record.status));
    }

    // data-status picks the colour in style.css; it only changes once the server has accepted the value
    let current = record.status;
    select.dataset.status = current;
    select.addEventListener('change', async () => {
        const wanted = select.value;
        select.disabled = true;
        try {
            await api('PATCH', `/api/service-records/${record.id}/status`, { status: wanted });
            current = wanted;
            record.status = wanted;
            select.dataset.status = wanted;
            showMessage(`Status changed to ${STATUS_LABELS[wanted]}.`);
            // On the filtered list the record may no longer belong there
            if (parseRoute().parts[0] === 'records' && $('status-filter').value) {
                await refresh();
            }
        } catch (error) {
            select.value = current;
            showError(error);
        } finally {
            select.disabled = false;
        }
    });
    return select;
}

async function deleteRecord(record) {
    const ok = confirm(`Delete the service record "${record.description}" (${record.serviceDate})?\n\nThis cannot be undone.`);
    if (!ok) {
        return;
    }
    try {
        await api('DELETE', `/api/service-records/${record.id}`);
        showMessage('Service record deleted.');
        await refresh();
    } catch (error) {
        showError(error);
    }
}

// The id the dialog is editing, or null when adding a new record
let editingRecordId = null;

async function openRecordDialog(record, presetPlate) {
    const form = $('record-form');
    form.reset();
    clearFormErrors(form);
    editingRecordId = record ? record.id : null;
    $('record-form-title').textContent = record ? 'Edit service record' : 'Add service record';

    // Fill the vehicle choices fresh each time, so newly added vehicles show up
    let vehicles;
    try {
        vehicles = await api('GET', '/api/vehicles');
    } catch (error) {
        showError(error);
        return;
    }
    const select = form.elements.vehicleLicensePlate;
    select.replaceChildren(new Option('-- choose a vehicle --', ''));
    for (const v of vehicles) {
        select.append(new Option(`${v.licensePlate} (${v.brand} ${v.model})`, v.licensePlate));
    }

    if (record) {
        select.value = record.vehicleLicensePlate;
        form.elements.description.value = record.description;
        form.elements.cost.value = formatCost(record.cost);
        form.elements.serviceDate.value = record.serviceDate;
        form.elements.status.value = record.status;
    } else {
        select.value = presetPlate || '';
        form.elements.serviceDate.value = new Date().toISOString().slice(0, 10);
        form.elements.status.value = 'PENDING';
    }
    $('record-dialog').showModal();
}

async function submitRecord(event) {
    event.preventDefault();
    const form = event.target;
    clearFormErrors(form);

    const valueOrNull = (name) => (form.elements[name].value === '' ? null : form.elements[name].value);
    const body = {
        vehicleLicensePlate: form.elements.vehicleLicensePlate.value,
        description: form.elements.description.value,
        // Sent as a string so the decimal reaches the server's BigDecimal without float rounding
        cost: valueOrNull('cost'),
        serviceDate: valueOrNull('serviceDate'),
        status: form.elements.status.value,
    };

    try {
        if (editingRecordId) {
            await api('PUT', `/api/service-records/${editingRecordId}`, body);
        } else {
            await api('POST', '/api/service-records', body);
        }
        $('record-dialog').close();
        showMessage(editingRecordId ? 'Service record updated.' : 'Service record added.');
        await refresh();
    } catch (error) {
        showFormErrors(form, error);
    }
}


// Form errors: field messages go under their input, everything else above the buttons

function clearFormErrors(form) {
    form.querySelectorAll('.field-error, .form-error').forEach((el) => {
        el.textContent = '';
    });
    form.querySelectorAll('[aria-invalid]').forEach((el) => el.removeAttribute('aria-invalid'));
}

// aria-invalid marks the input red (style.css) and tells screen readers the field is wrong
function showFormErrors(form, error) {
    let placed = false;
    for (const [field, message] of Object.entries(error.fieldErrors || {})) {
        const el = form.querySelector(`.field-error[data-field="${field}"]`);
        if (el) {
            el.textContent = message;
            form.elements[field]?.setAttribute('aria-invalid', 'true');
            placed = true;
        }
    }
    if (!placed) {
        form.querySelector('.form-error').textContent = error.message;
    }
}


// Start-up

function wireEvents() {
    $('login-form').addEventListener('submit', handleLogin);
    $('logout-button').addEventListener('click', () => {
        logout();
        history.replaceState(null, '', location.pathname);
    });

    $('add-vehicle-button').addEventListener('click', () => openVehicleDialog(null));
    $('vehicle-form').addEventListener('submit', submitVehicle);

    $('add-record-button').addEventListener('click', () => openRecordDialog(null));
    $('detail-add-record-button').addEventListener('click', () => openRecordDialog(null, detailVehicle?.licensePlate));
    $('detail-edit-button').addEventListener('click', () => detailVehicle && openVehicleDialog(detailVehicle));
    $('detail-delete-button').addEventListener('click', () => detailVehicle && deleteVehicle(detailVehicle.licensePlate));
    $('record-form').addEventListener('submit', submitRecord);

    $('status-filter').addEventListener('change', (event) => {
        const status = event.target.value;
        location.hash = status ? `#/records?status=${status}` : '#/records';
    });

    document.querySelectorAll('.cancel-button').forEach((b) => {
        b.addEventListener('click', () => b.closest('dialog').close());
    });

    window.addEventListener('hashchange', renderRoute);
}

async function start() {
    wireEvents();

    // Still logged in from before a page refresh?
    if (memoryCredentials) {
        try {
            currentUser = await api('GET', '/api/me');
            showApp();
            await renderRoute();
            return;
        } catch {
            setCredentials(null);
        }
    }
    showLogin();
}

start();
