(() => {
    const CATEGORIES = {
        FOOD:     { title: 'Еда из ресторанов',    icon: '🍕', pill: 'pill--peach',    subtitle: 'Блюда, меню, калорийность и вес порций' },
        PRODUCT:  { title: 'Продукты',             icon: '🛒', pill: 'pill--sky',      subtitle: 'Товары магазинов, вес и остатки на складе' },
        MEDICINE: { title: 'Аптека',               icon: '💊', pill: 'pill--rose',     subtitle: 'Лекарства, медицинские изделия и фасовка' },
        FLOWER:   { title: 'Цветы',                icon: '💐', pill: 'pill--lavender', subtitle: 'Букеты, штучные цветы и наличие' },
        PACKAGE:  { title: 'Посылки и документы',  icon: '📦', pill: 'pill--mint',     subtitle: 'Тарифы и услуги доставки отправлений' },
        FREIGHT:  { title: 'Грузоперевозки',       icon: '🚚', pill: 'pill--butter',   subtitle: 'Тарифы на грузовой транспорт и перевозки' }
    };

    const params = new URLSearchParams(window.location.search);
    const pathSegment = window.location.pathname.split('/').filter(Boolean).pop()?.toUpperCase();
    const paramType = params.get('type')?.toUpperCase();
    const currentType = (CATEGORIES[paramType] ? paramType : (CATEGORIES[pathSegment] ? pathSegment : 'FOOD'));
    const meta = CATEGORIES[currentType];

    const els = {
        icon:        document.getElementById('categoryIcon'),
        title:       document.getElementById('categoryTitle'),
        subtitle:    document.getElementById('categorySubtitle'),
        scopeText:   document.getElementById('managerScopeText'),
        search:      document.getElementById('searchInput'),
        estFilter:   document.getElementById('establishmentFilter'),
        count:       document.getElementById('itemsCount'),
        tbody:       document.getElementById('catalogTableBody')
    };

    let allItems = [];
    let managerEstId = null;

    function setupHeader() {
        document.title = meta.title + ' — Панель менеджера';
        els.icon.textContent = meta.icon;
        els.title.textContent = meta.title;
        els.subtitle.textContent = meta.subtitle;
    }

    function formatSpecs(item) {
        const parts = [];
        if (item.weight != null)      parts.push(item.weight + ' г');
        if (item.calories != null)    parts.push(item.calories + ' ккал');
        if (item.count != null)       parts.push(item.count + ' шт. в уп.');
        if (item.vegetarian === true) parts.push('🌱 Веган');
        return parts.length ? parts.join(' • ') : '—';
    }

    function escapeHtml(str) {
        return String(str ?? '').replace(/[&<>"']/g, s => ({
            '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
        })[s]);
    }

    function populateEstablishmentFilter(items) {
        if (managerEstId !== null) return;

        const estMap = new Map();
        items.forEach(item => {
            if (item.establishment && item.establishment.id) {
                estMap.set(item.establishment.id, item.establishment.name);
            }
        });

        if (estMap.size > 0) {
            els.estFilter.style.display = 'inline-block';
            els.estFilter.innerHTML = '<option value="ALL">Все предприятия</option>' +
                Array.from(estMap.entries())
                    .map(([id, name]) => '<option value="' + id + '">' + escapeHtml(name) + '</option>')
                    .join('');
        }
    }

    function renderTable() {
        const query = els.search.value.trim().toLowerCase();
        const selectedEst = els.estFilter.value;

        const filtered = allItems.filter(item => {
            if (managerEstId !== null && item.establishment?.id !== managerEstId) {
                return false;
            }
            if (managerEstId === null && selectedEst !== 'ALL' && String(item.establishment?.id) !== selectedEst) {
                return false;
            }
            if (query) {
                const inName = (item.name || '').toLowerCase().includes(query);
                const inSku  = (item.sku || '').toLowerCase().includes(query);
                return inName || inSku;
            }
            return true;
        });

        els.count.textContent = filtered.length;

        if (filtered.length === 0) {
            els.tbody.innerHTML = '<tr><td colspan="7" class="manager-empty">Позиции не найдены</td></tr>';
            return;
        }

        els.tbody.innerHTML = filtered.map(item => {
            const isInactive = item.active === false;
            const rowStyle = isInactive ? ' style="opacity: 0.48; background: #fafafa;"' : '';
            const deleteBtnHtml = isInactive
                ? ''
                : '<button type="button" class="btn-icon btn-icon--danger" title="Удалить" data-delete-sku="' + escapeHtml(item.sku) + '">🗑</button>';

            return '<tr' + rowStyle + '>' +
                '<td><span class="pill ' + meta.pill + '">' + escapeHtml(item.sku) + '</span></td>' +
                '<td>' +
                '<div style="font-weight: 700; margin-bottom: 2px;">' + escapeHtml(item.name) + '</div>' +
                '<div style="font-size: 12.5px; color: var(--text-muted);">' + escapeHtml(item.description) + '</div>' +
                '</td>' +
                '<td>' + escapeHtml(item.establishment?.name || '—') + '</td>' +
                '<td style="font-size: 13px; color: var(--text-muted);">' + formatSpecs(item) + '</td>' +
                '<td style="font-weight: 700; white-space: nowrap;">' + item.price + ' ₽</td>' +
                '<td style="white-space: nowrap;">' + item.stockQuantity + ' шт.</td>' +
                '<td>' +
                '<div class="table-actions">' +
                '<button type="button" class="btn-icon" title="Редактировать" data-edit-sku="' + escapeHtml(item.sku) + '">✎</button>' +
                deleteBtnHtml +
                '</div>' +
                '</td>' +
                '</tr>';
        }).join('');

    }

    function openEditModal(item) {
        const existing = document.getElementById('editItemModal');
        if (existing) existing.remove();

        const hasWeight   = ['FOOD', 'PRODUCT', 'PACKAGE', 'FREIGHT'].includes(currentType);
        const hasCalories = currentType === 'FOOD';
        const hasCount    = ['MEDICINE', 'FLOWER'].includes(currentType);
        const hasVegan    = currentType === 'FOOD';

        const modal = document.createElement('div');
        modal.id = 'editItemModal';
        modal.style.cssText = 'position:fixed;inset:0;background:rgba(0,0,0,0.45);display:flex;align-items:center;justify-content:center;z-index:1000;padding:16px;';

        let fieldsHtml =
            '<label style="display:flex;flex-direction:column;gap:4px;font-size:13px;font-weight:600;">' +
            'Название' +
            '<input type="text" name="name" value="' + escapeHtml(item.name) + '" style="padding:8px 12px;border:1px solid #ddd;border-radius:8px;">' +
            '</label>' +
            '<label style="display:flex;flex-direction:column;gap:4px;font-size:13px;font-weight:600;">' +
            'Описание' +
            '<textarea name="description" rows="2" style="padding:8px 12px;border:1px solid #ddd;border-radius:8px;resize:vertical;">' + escapeHtml(item.description || '') + '</textarea>' +
            '</label>' +
            '<label style="display:flex;flex-direction:column;gap:4px;font-size:13px;font-weight:600;">' +
            'Цена (₽, мин. 1)' +
            '<input type="number" name="price" step="any" min="1" value="' + (item.price ?? '') + '" style="padding:8px 12px;border:1px solid #ddd;border-radius:8px;">' +
            '</label>';

        if (hasWeight) {
            fieldsHtml +=
                '<label style="display:flex;flex-direction:column;gap:4px;font-size:13px;font-weight:600;">' +
                'Вес (г)' +
                '<input type="number" name="weight" min="1" value="' + (item.weight ?? '') + '" style="padding:8px 12px;border:1px solid #ddd;border-radius:8px;">' +
                '</label>';
        }
        if (hasCalories) {
            fieldsHtml +=
                '<label style="display:flex;flex-direction:column;gap:4px;font-size:13px;font-weight:600;">' +
                'Калорийность (ккал)' +
                '<input type="number" name="calories" min="0" value="' + (item.calories ?? '') + '" style="padding:8px 12px;border:1px solid #ddd;border-radius:8px;">' +
                '</label>';
        }
        if (hasCount) {
            fieldsHtml +=
                '<label style="display:flex;flex-direction:column;gap:4px;font-size:13px;font-weight:600;">' +
                'Количество в упаковке / букете (шт.)' +
                '<input type="number" name="count" min="1" value="' + (item.count ?? '') + '" style="padding:8px 12px;border:1px solid #ddd;border-radius:8px;">' +
                '</label>';
        }
        if (hasVegan) {
            fieldsHtml +=
                '<label style="display:flex;align-items:center;gap:8px;font-size:13px;font-weight:600;cursor:pointer;">' +
                '<input type="checkbox" name="vegetarian"' + (item.vegetarian ? ' checked' : '') + '>' +
                'Вегетарианское блюдо' +
                '</label>';
        }

        modal.innerHTML =
            '<div style="background:#fff;border-radius:16px;max-width:460px;width:100%;padding:24px;box-shadow:0 20px 40px rgba(0,0,0,0.15);pointer-events:auto;">' +
            '<div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px;">' +
            '<h3 style="margin:0;font-size:18px;">Редактировать (' + escapeHtml(item.sku) + ')</h3>' +
            '<button type="button" id="closeEditModal" style="border:none;background:none;font-size:20px;cursor:pointer;">✕</button>' +
            '</div>' +
            '<form id="editItemForm" novalidate style="display:flex;flex-direction:column;gap:12px;">' +
            fieldsHtml +
            '<div id="editFormError" style="color:#d32f2f;font-size:13px;display:none;"></div>' +
            '<div id="editModalActions" style="display:flex;justify-content:flex-end;gap:8px;margin-top:8px;"></div>' +
            '</form>' +
            '</div>';

        const actionsBox = modal.querySelector('#editModalActions');
        const cancelBtn = document.createElement('button');
        cancelBtn.type = 'button';
        cancelBtn.id = 'cancelEditBtn';
        cancelBtn.textContent = 'Отмена';
        cancelBtn.style.cssText = 'padding:8px 16px;border:1px solid #ddd;background:#fff;border-radius:8px;cursor:pointer;pointer-events:auto;';

        const saveBtn = document.createElement('button');
        saveBtn.type = 'submit';
        saveBtn.id = 'saveEditBtn';
        saveBtn.disabled = false;
        saveBtn.textContent = 'Сохранить';
        saveBtn.style.cssText = 'padding:8px 16px;border:none;background:#111;color:#fff;border-radius:8px;cursor:pointer;font-weight:600;pointer-events:auto;position:relative;z-index:1;';

        actionsBox.append(cancelBtn, saveBtn);
        document.body.appendChild(modal);

        const close = () => modal.remove();
        modal.querySelector('#closeEditModal').addEventListener('click', close);
        modal.querySelector('#cancelEditBtn').addEventListener('click', close);
        modal.addEventListener('click', e => {
            if (e.target === modal) close();
        });

        const formEl = modal.querySelector('#editItemForm');
        const errEl = modal.querySelector('#editFormError');
        let isSaving = false;

        async function handleSave(e) {
            if (e) e.preventDefault();
            if (isSaving) return;

            const nameVal = formEl.name.value.trim();
            const descVal = formEl.description.value.trim();
            const priceNum = formEl.price.value !== '' ? Number(formEl.price.value) : NaN;

            if (!nameVal) {
                errEl.textContent = 'Введите название товара';
                errEl.style.display = 'block';
                return;
            }
            if (!Number.isFinite(priceNum) || priceNum < 1) {
                errEl.textContent = 'Цена должна быть не меньше 1 ₽';
                errEl.style.display = 'block';
                return;
            }

            const payload = {
                sku: item.sku,
                type: currentType,
                name: nameVal,
                description: descVal,
                price: priceNum,
                weight: hasWeight && formEl.weight.value !== '' ? Number(formEl.weight.value) : null,
                calories: hasCalories && formEl.calories.value !== '' ? Number(formEl.calories.value) : null,
                count: hasCount && formEl.count.value !== '' ? Number(formEl.count.value) : null,
                vegetarian: hasVegan ? formEl.vegetarian.checked : null
            };

            try {
                isSaving = true;
                errEl.style.display = 'none';
                saveBtn.disabled = true;
                saveBtn.textContent = 'Сохранение...';

                const res = await API.patch('/api/manager/edit', payload);
                if (res && res.success) {
                    Object.assign(item, {
                        name: payload.name,
                        description: payload.description,
                        price: payload.price,
                        weight: hasWeight ? payload.weight : item.weight,
                        calories: hasCalories ? payload.calories : item.calories,
                        count: hasCount ? payload.count : item.count,
                        vegetarian: hasVegan ? payload.vegetarian : item.vegetarian
                    });
                    renderTable();
                    close();
                } else {
                    throw new Error(res?.message || 'Не удалось сохранить изменения');
                }
            } catch (err) {
                errEl.textContent = err.message || 'Ошибка при сохранении';
                errEl.style.display = 'block';
                isSaving = false;
                saveBtn.disabled = false;
                saveBtn.textContent = 'Сохранить';
            }
        }

        formEl.addEventListener('submit', handleSave);
        saveBtn.addEventListener('click', e => {
            if (saveBtn.type !== 'submit') handleSave(e);
        });
    }
    els.tbody.addEventListener('click', e => {
        const editBtn = e.target.closest('[data-edit-sku]');
        if (editBtn) {
            const sku = editBtn.dataset.editSku;
            const item = allItems.find(i => i.sku === sku);
            if (item) openEditModal(item);
            return;
        }

        const deleteBtn = e.target.closest('[data-delete-sku]');
        if (deleteBtn) {
            const sku = deleteBtn.dataset.deleteSku;
            const item = allItems.find(i => i.sku === sku);
            if (item) openDeleteModal(item);
        }
    });

    async function loadCatalog() {
        const res = await API.get('/api/manager/data?type=' + encodeURIComponent(currentType));
        if (res && res.success && Array.isArray(res.data?.data)) {
            allItems = res.data.data;
            populateEstablishmentFilter(allItems);
            renderTable();
        } else {
            els.tbody.innerHTML = '<tr><td colspan="7" class="manager-empty">' + escapeHtml(res?.message || 'Нет доступных товаров') + '</td></tr>';
        }
    }
    async function init() {
        setupHeader();
        try {
            const authRes = window.authPromise
                ? await window.authPromise
                : await API.get('/auth/profile');
            const auth = authRes?.data?.auth || authRes;
            if (!auth) return;
            if (auth.establishment) {
                managerEstId = auth.establishment.id;
                els.scopeText.textContent = 'Заведение: ' + auth.establishment.name;
            } else {
                els.scopeText.textContent = 'Режим: Супер-менеджер';
            }
        } catch (err) {
            console.error('Ошибка проверки доступа:', err);
            return;
        }
        try {
            await loadCatalog();
        } catch (err) {
            els.tbody.innerHTML = '' + escapeHtml(err.message || 'Ошибка загрузки каталога') + '';
        }
    }
    els.search.addEventListener('input', renderTable);
    els.estFilter.addEventListener('change', renderTable);
    init();

    function openDeleteModal(item) {
        const existing = document.getElementById('deleteItemModal');
        if (existing) existing.remove();

        const modal = document.createElement('div');
        modal.id = 'deleteItemModal';
        modal.style.cssText = 'position:fixed;inset:0;background:rgba(0,0,0,0.45);display:flex;align-items:center;justify-content:center;z-index:1000;padding:16px;';

        modal.innerHTML =
            '<div style="background:#fff;border-radius:16px;max-width:400px;width:100%;padding:24px;box-shadow:0 20px 40px rgba(0,0,0,0.15);">' +
            '<div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;">' +
            '<h3 style="margin:0;font-size:18px;">Удалить позицию?</h3>' +
            '<button type="button" id="closeDeleteModal" style="border:none;background:none;font-size:20px;cursor:pointer;">✕</button>' +
            '</div>' +
            '<p style="margin:0 0 12px;font-size:14px;color:#444;">' +
            'Вы действительно хотите удалить <strong>' + escapeHtml(item.name) + '</strong> (' + escapeHtml(item.sku) + ')? Это действие нельзя отменить.' +
            '</p>' +
            '<div id="deleteFormError" style="color:#d32f2f;font-size:13px;margin-bottom:12px;display:none;"></div>' +
            '<div id="deleteModalActions" style="display:flex;justify-content:flex-end;gap:8px;"></div>' +
            '</div>';

        const actionsBox = modal.querySelector('#deleteModalActions');

        const cancelBtn = document.createElement('button');
        cancelBtn.type = 'button';
        cancelBtn.textContent = 'Отмена';
        cancelBtn.style.cssText = 'padding:8px 16px;border:1px solid #ddd;background:#fff;border-radius:8px;cursor:pointer;';

        const confirmBtn = document.createElement('button');
        confirmBtn.type = 'button';
        confirmBtn.textContent = 'Удалить';
        confirmBtn.style.cssText = 'padding:8px 16px;border:none;background:#d32f2f;color:#fff;border-radius:8px;cursor:pointer;font-weight:600;';

        actionsBox.append(cancelBtn, confirmBtn);
        document.body.appendChild(modal);

        const close = () => modal.remove();
        modal.querySelector('#closeDeleteModal').addEventListener('click', close);
        cancelBtn.addEventListener('click', close);
        modal.addEventListener('click', e => { if (e.target === modal) close(); });

        const errEl = modal.querySelector('#deleteFormError');
        let isDeleting = false;

        confirmBtn.addEventListener('click', async () => {
            if (isDeleting) return;

            const payload = {
                type: currentType,
                sku: item.sku
            };

            try {
                isDeleting = true;
                errEl.style.display = 'none';
                confirmBtn.disabled = true;
                confirmBtn.textContent = 'Удаление...';

                const res = await API.del('/api/manager/delete', payload);
                if (res && res.success) {
                    item.active = false;
                    renderTable();
                    close();
                } else {
                    throw new Error(res?.message || 'Не удалось удалить товар');
                }

            } catch (err) {
                errEl.textContent = err.message || 'Ошибка при удалении';
                errEl.style.display = 'block';
                isDeleting = false;
                confirmBtn.disabled = false;
                confirmBtn.textContent = 'Удалить';
            }
        });
    }

})();