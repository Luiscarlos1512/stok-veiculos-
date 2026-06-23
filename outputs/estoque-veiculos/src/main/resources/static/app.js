const api = {
    async request(path, options = {}) {
        const response = await fetch(path, {
            headers: { "Content-Type": "application/json", ...options.headers },
            ...options
        });
        if (response.status === 204) return null;
        const body = await response.json().catch(() => ({}));
        if (!response.ok) {
            const details = body.fields ? Object.values(body.fields).join("; ") : "";
            throw new Error(details || body.message || "Não foi possível concluir a operação");
        }
        return body;
    },
    get: path => api.request(path),
    save: (path, data, method = "POST") => api.request(path, { method, body: JSON.stringify(data) }),
    delete: path => api.request(path, { method: "DELETE" })
};

const state = { brands: [], models: [], vehicles: [] };
const $ = selector => document.querySelector(selector);
const statusLabel = { AVAILABLE: "Disponível", RESERVED: "Reservado", SOLD: "Vendido", DISCONTINUED: "Descontinuado" };
const money = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });
const number = new Intl.NumberFormat("pt-BR");
const escapeHtml = value => String(value).replace(/[&<>'"]/g, char => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", "'": "&#39;", '"': "&quot;" })[char]);

function toast(message, error = false) {
    const element = $("#toast");
    element.textContent = message;
    element.className = error ? "show error" : "show";
    clearTimeout(toast.timer);
    toast.timer = setTimeout(() => element.className = "", 3200);
}

function options(items, placeholder, selected = "") {
    return `<option value="">${placeholder}</option>` + items.map(item =>
        `<option value="${item.id}" ${String(item.id) === String(selected) ? "selected" : ""}>${escapeHtml(item.name)}</option>`
    ).join("");
}

async function loadCatalog() {
    [state.brands, state.models] = await Promise.all([api.get("/api/brands"), api.get("/api/models")]);
    renderCatalog();
}

function renderCatalog() {
    $("#model-brand").innerHTML = options(state.brands, "Marca", $("#model-brand").value);
    $("#vehicle-brand").innerHTML = options(state.brands, "Selecione", $("#vehicle-brand").value);
    $("#filter-brand").innerHTML = options(state.brands, "Todas as marcas", $("#filter-brand").value);

    $("#brand-list").innerHTML = state.brands.map(brand =>
        `<span class="chip" data-brand-edit="${brand.id}">${escapeHtml(brand.name)} <button type="button" data-brand-delete="${brand.id}" aria-label="Excluir">×</button></span>`
    ).join("");
    $("#model-list").innerHTML = state.models.map(model =>
        `<span class="chip" data-model-edit="${model.id}">${escapeHtml(model.brandName)} · ${escapeHtml(model.name)} <button type="button" data-model-delete="${model.id}" aria-label="Excluir">×</button></span>`
    ).join("");
    updateVehicleModels();
    updateFilterModels();
}

function updateVehicleModels(selected = "") {
    const brandId = $("#vehicle-brand").value;
    const models = state.models.filter(model => !brandId || String(model.brandId) === brandId);
    $("#vehicle-model").innerHTML = options(models, brandId ? "Selecione" : "Selecione a marca", selected);
}

function updateFilterModels() {
    const selected = $("#filter-model").value;
    const brandId = $("#filter-brand").value;
    const models = state.models.filter(model => !brandId || String(model.brandId) === brandId);
    $("#filter-model").innerHTML = options(models, "Todos os modelos", selected);
}

async function loadVehicles() {
    const params = new URLSearchParams();
    const filters = {
        brandId: $("#filter-brand").value, modelId: $("#filter-model").value,
        year: $("#filter-year").value, minPrice: $("#filter-min-price").value,
        maxPrice: $("#filter-max-price").value, status: $("#filter-status").value
    };
    Object.entries(filters).forEach(([key, value]) => value && params.set(key, value));
    params.set("size", "100");
    const page = await api.get(`/api/vehicles?${params}`);
    state.vehicles = page.content;
    $("#vehicle-count").textContent = page.totalElements;
    renderVehicles();
}

function renderVehicles() {
    $("#empty-state").classList.toggle("hidden", state.vehicles.length > 0);
    $("#vehicle-table").innerHTML = state.vehicles.map(vehicle => `
        <tr>
            <td><strong>${escapeHtml(vehicle.modelName)}</strong><small>${escapeHtml(vehicle.brandName)}</small></td>
            <td>${vehicle.year}</td><td>${escapeHtml(vehicle.color)}</td>
            <td>${money.format(vehicle.price)}</td><td>${number.format(vehicle.mileage)}</td>
            <td><span class="status ${vehicle.status}">${statusLabel[vehicle.status]}</span></td>
            <td class="row-actions"><button type="button" data-vehicle-edit="${vehicle.id}">Editar</button><button type="button" class="delete" data-vehicle-delete="${vehicle.id}">Excluir</button></td>
        </tr>`).join("");
}

function resetBrand() {
    $("#brand-form").reset(); $("#brand-id").value = ""; $("#cancel-brand").classList.add("hidden");
}
function resetModel() {
    $("#model-form").reset(); $("#model-id").value = ""; $("#cancel-model").classList.add("hidden");
}
function resetVehicle() {
    $("#vehicle-form").reset(); $("#vehicle-id").value = ""; $("#vehicle-form-title").textContent = "Novo veículo";
    $("#cancel-vehicle").classList.add("hidden"); updateVehicleModels();
}

$("#brand-form").addEventListener("submit", async event => {
    event.preventDefault();
    const id = $("#brand-id").value;
    try {
        await api.save(`/api/brands${id ? `/${id}` : ""}`, { name: $("#brand-name").value }, id ? "PUT" : "POST");
        resetBrand(); await loadCatalog(); toast("Marca salva com sucesso");
    } catch (error) { toast(error.message, true); }
});

$("#model-form").addEventListener("submit", async event => {
    event.preventDefault();
    const id = $("#model-id").value;
    try {
        await api.save(`/api/models${id ? `/${id}` : ""}`, { name: $("#model-name").value, brandId: Number($("#model-brand").value) }, id ? "PUT" : "POST");
        resetModel(); await loadCatalog(); toast("Modelo salvo com sucesso");
    } catch (error) { toast(error.message, true); }
});

$("#vehicle-form").addEventListener("submit", async event => {
    event.preventDefault();
    const id = $("#vehicle-id").value;
    const body = {
        modelId: Number($("#vehicle-model").value), year: Number($("#vehicle-year").value),
        color: $("#vehicle-color").value, price: Number($("#vehicle-price").value),
        mileage: Number($("#vehicle-mileage").value), status: $("#vehicle-status").value
    };
    try {
        await api.save(`/api/vehicles${id ? `/${id}` : ""}`, body, id ? "PUT" : "POST");
        resetVehicle(); await loadVehicles(); toast("Veículo salvo com sucesso");
    } catch (error) { toast(error.message, true); }
});

$("#brand-list").addEventListener("click", async event => {
    const deleteId = event.target.dataset.brandDelete;
    if (deleteId) {
        event.stopPropagation();
        if (!confirm("Excluir esta marca? Ela não pode estar associada a modelos.")) return;
        try { await api.delete(`/api/brands/${deleteId}`); await loadCatalog(); toast("Marca excluída"); } catch (error) { toast(error.message, true); }
        return;
    }
    const chip = event.target.closest("[data-brand-edit]");
    if (chip) {
        const brand = state.brands.find(item => String(item.id) === chip.dataset.brandEdit);
        $("#brand-id").value = brand.id; $("#brand-name").value = brand.name; $("#cancel-brand").classList.remove("hidden");
    }
});

$("#model-list").addEventListener("click", async event => {
    const deleteId = event.target.dataset.modelDelete;
    if (deleteId) {
        event.stopPropagation();
        if (!confirm("Excluir este modelo? Ele não pode estar associado a veículos.")) return;
        try { await api.delete(`/api/models/${deleteId}`); await loadCatalog(); toast("Modelo excluído"); } catch (error) { toast(error.message, true); }
        return;
    }
    const chip = event.target.closest("[data-model-edit]");
    if (chip) {
        const model = state.models.find(item => String(item.id) === chip.dataset.modelEdit);
        $("#model-id").value = model.id; $("#model-name").value = model.name; $("#model-brand").value = model.brandId; $("#cancel-model").classList.remove("hidden");
    }
});

$("#vehicle-table").addEventListener("click", async event => {
    const deleteId = event.target.dataset.vehicleDelete;
    if (deleteId) {
        if (!confirm("Excluir este veículo do estoque?")) return;
        try { await api.delete(`/api/vehicles/${deleteId}`); await loadVehicles(); toast("Veículo excluído"); } catch (error) { toast(error.message, true); }
        return;
    }
    const editId = event.target.dataset.vehicleEdit;
    if (editId) {
        const vehicle = state.vehicles.find(item => String(item.id) === editId);
        $("#vehicle-id").value = vehicle.id; $("#vehicle-brand").value = vehicle.brandId; updateVehicleModels(vehicle.modelId);
        $("#vehicle-year").value = vehicle.year; $("#vehicle-color").value = vehicle.color; $("#vehicle-price").value = vehicle.price;
        $("#vehicle-mileage").value = vehicle.mileage; $("#vehicle-status").value = vehicle.status;
        $("#vehicle-form-title").textContent = "Editar veículo"; $("#cancel-vehicle").classList.remove("hidden");
        $("#vehicle-form").scrollIntoView({ behavior: "smooth" });
    }
});

$("#vehicle-brand").addEventListener("change", () => updateVehicleModels());
$("#filter-brand").addEventListener("change", updateFilterModels);
$("#filter-form").addEventListener("submit", event => { event.preventDefault(); loadVehicles().catch(error => toast(error.message, true)); });
$("#clear-filters").addEventListener("click", () => { $("#filter-form").reset(); updateFilterModels(); loadVehicles().catch(error => toast(error.message, true)); });
$("#cancel-brand").addEventListener("click", resetBrand);
$("#cancel-model").addEventListener("click", resetModel);
$("#cancel-vehicle").addEventListener("click", resetVehicle);

Promise.all([loadCatalog(), loadVehicles()]).catch(error => toast(error.message, true));
