(() => {
    const scopeText = document.getElementById('managerScopeText');
    const cards = {
        establishments: document.querySelector('a[href="/manager/establishments"]'),
        RESTAURANT:     document.querySelector('a[href="/manager/food"]'),
        GROCERY_STORE:  document.querySelector('a[href="/manager/product"]'),
        PHARMACY:       document.querySelector('a[href="/manager/medicine"]'),
        FLOWER_SHOP:    document.querySelector('a[href="/manager/flower"]'),
        PACKAGE:        document.querySelector('a[href="/manager/package"]'),
        FREIGHT:        document.querySelector('a[href="/manager/freight"]')
    };

    async function initHub() {
        try {
            const res = window.authPromise
                ? await window.authPromise
                : await API.get('/auth/profile');

            const auth = res?.data?.auth || res;
            if (!auth) return;

            const est = auth.establishment;

            if (est) {
                if (scopeText) {
                    scopeText.textContent = `Заведение: ${est.name}`;
                }

                if (cards.establishments) {
                    cards.establishments.style.display = 'none';
                }

                Object.entries(cards).forEach(([key, card]) => {
                    if (key !== 'establishments' && key !== est.type && card) {
                        card.style.display = 'none';
                    }
                });
            }
        } catch (err) {
            console.error('Ошибка инициализации панели менеджера:', err);
        }
    }

    initHub();
})();
