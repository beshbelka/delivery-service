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
        document.title = `${meta.title} — Панель менеджера`;
        els.icon.textContent = meta.icon;
        els.title.textContent = meta.title;
        els.subtitle.textContent = meta.subtitle;
    }

    function formatSpecs(item) {
        const parts = [];
        if (item.weight != null)      parts.push(`${item.weight} г`);
        if (item.calories != null)    parts.push(`${item.calories} ккал`);
        if (item.count != null)       parts.push(`${item.count} шт. в уп.`);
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
                    .map(([id, name]) => `<option value="${id}">${escapeHtml(name)}</option>`)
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
            els.tbody.innerHTML = `<tr><td colspan="7" class="manager-empty">Позиции не найдены</td></tr>`;
            return;
        }

        els.tbody.innerHTML = filtered.map(item => `
            <tr>
                <td><span class="pill ${meta.pill}">${escapeHtml(item.sku)}</span></td>
                <td>
                    <div style="font-weight: 700; margin-bottom: 2px;">${escapeHtml(item.name)}</div>
                    <div style="font-size: 12.5px; color: var(--text-muted);">${escapeHtml(item.description)}</div>
                </td>
                <td>${escapeHtml(item.establishment?.name || '—')}</td>
                <td style="font-size: 13px; color: var(--text-muted);">${formatSpecs(item)}</td>
                <td style="font-weight: 700; white-space: nowrap;">${item.price} ₽</td>
                <td style="white-space: nowrap;">${item.stockQuantity} шт.</td>
                <td>
                    <div class="table-actions">
                        <button type="button" class="btn-icon" title="Редактировать" data-edit="${item.id}">✎</button>
                        <button type="button" class="btn-icon btn-icon--danger" title="Удалить" data-delete="${item.id}">🗑</button>
                    </div>
                </td>
            </tr>
        `).join('');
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
                els.scopeText.textContent = `Заведение: ${auth.establishment.name}`;
            }
        } catch (err) {
            console.error('Ошибка проверки доступа:', err);
            return;
        }

        try {
            const res = await API.get(`/api/manager/data?type=${encodeURIComponent(currentType)}`);

            if (res && res.success && Array.isArray(res.data?.data)) {
                allItems = res.data.data;
                populateEstablishmentFilter(allItems);
                renderTable();
            } else {
                els.tbody.innerHTML = `<tr><td colspan="7" class="manager-empty">${escapeHtml(res?.message || 'Нет доступных товаров')}</td></tr>`;
            }
        } catch (err) {
            els.tbody.innerHTML = `<tr><td colspan="7" class="manager-empty">${escapeHtml(err.message || 'Ошибка загрузки каталога')}</td></tr>`;
        }
    }

    els.search.addEventListener('input', renderTable);
    els.estFilter.addEventListener('change', renderTable);

    init();
})();
