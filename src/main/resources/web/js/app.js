
const endpoints = {
    hookahs: "/api/catalog/hookahs",
    tobaccos: "/api/catalog/tobaccos",
    services: "/api/catalog/services",
    customers: "/api/customers",
    orders: "/api/orders",
    login: "/api/auth/login",
    register: "/api/auth/register",
    logout: "/api/auth/logout",
    me: "/api/auth/me"
};

let currentUser = null;

function showMessage(message, success = false) {
    const element = document.getElementById("message");
    element.textContent = message;
    element.className = success ? "success" : "";
}

async function apiRequest(url, options = {}) {
    const response = await fetch(url, {
        credentials: "same-origin",
        ...options
    });

    if (!response.ok) {
        let message = "Ошибка HTTP: " + response.status;

        try {
            const error = await response.json();
            message = error.error || message;
        } catch (_) {
            // Сервер вернул ответ без JSON.
        }

        throw new Error(message);
    }

    if (response.status === 204) {
        return null;
    }

    const contentType = response.headers.get("content-type") || "";

    if (!contentType.includes("application/json")) {
        return null;
    }

    return response.json();
}

function setNavigation() {
    const guestNav = document.getElementById("guest-nav");
    const userNav = document.getElementById("user-nav");
    const adminNav = document.getElementById("admin-nav");

    guestNav.hidden = true;
    userNav.hidden = true;
    adminNav.hidden = true;

    if (!currentUser) {
        guestNav.hidden = false;
        return;
    }

    if (currentUser.role === "ADMIN") {
        adminNav.hidden = false;
        document.getElementById("user-label-admin").textContent =
            currentUser.username;
    } else {
        userNav.hidden = false;
        document.getElementById("user-label").textContent =
            currentUser.username;
    }
}

function updateRoleInterface() {
    const isAdmin = currentUser && currentUser.role === "ADMIN";
    const isUser = currentUser && currentUser.role === "USER";

    document.getElementById("customers").hidden = !isAdmin;

    document.getElementById("create-order-button").hidden =
        !(isAdmin || isUser);

    document.getElementById("admin-customer-field").hidden = !isAdmin;

    document.getElementById("orders-title").textContent =
        isAdmin ? "Все заказы" : "Мои заказы";
}

async function loadCurrentUser() {
    try {
        currentUser = await apiRequest(endpoints.me);
    } catch (error) {
        currentUser = null;
    }

    setNavigation();
    updateRoleInterface();
}

function switchAuth(mode) {
    const loginForm = document.getElementById("login-form");
    const registerForm = document.getElementById("register-form");

    const loginTab = document.getElementById("login-tab");
    const registerTab = document.getElementById("register-tab");

    const isLogin = mode === "login";

    loginForm.hidden = !isLogin;
    registerForm.hidden = isLogin;

    loginTab.classList.toggle("active", isLogin);
    registerTab.classList.toggle("active", !isLogin);

    showMessage("");
}

async function showSection(section) {
    const target = document.getElementById(section);

    if (!target) {
        showMessage("Раздел не найден.");
        return;
    }

    const adminOnly = ["customers"];
    const authOnly = ["orders", "create-order"];

    if (adminOnly.includes(section) &&
        (!currentUser || currentUser.role !== "ADMIN")) {
        showMessage("У вас нет доступа к этому разделу.");
        return;
    }

    if (authOnly.includes(section) && !currentUser) {
        showMessage("Для продолжения необходимо войти.");
        switchAuth("login");
        section = "auth";
    }

    document.querySelectorAll(".section").forEach(element => {
        element.classList.remove("active");
    });

    document.getElementById(section).classList.add("active");
    showMessage("");

    if (endpoints[section]) {
        await loadItems(section);
    }

    if (section === "create-order") {
        await loadOrderFormData();
    }
}

async function login(username, password) {
    const result = await apiRequest(endpoints.login, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({ username, password })
    });

    currentUser = {
        id: result.id,
        username: result.username,
        role: String(result.role)
    };

    setNavigation();
    updateRoleInterface();

    showMessage("Добро пожаловать, " + currentUser.username + "!", true);
    await showSection("home");
}

document.getElementById("login-form")
    .addEventListener("submit", async event => {
        event.preventDefault();

        const username =
            document.getElementById("login-username").value.trim();

        const password =
            document.getElementById("login-password").value;

        try {
            await login(username, password);
            event.target.reset();
        } catch (error) {
            showMessage(error.message);
        }
    });

document.getElementById("register-form")
    .addEventListener("submit", async event => {
        event.preventDefault();

        const name =
            document.getElementById("register-name").value.trim();

        const phone =
            document.getElementById("register-phone").value.trim();

        const username =
            document.getElementById("register-username").value.trim();

        const password =
            document.getElementById("register-password").value;

        try {
            const result = await apiRequest(endpoints.register, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    name,
                    phone,
                    username,
                    password
                })
            });

            event.target.reset();
            document.getElementById("login-username").value = username;

            switchAuth("login");
            showMessage(
                result.message || "Регистрация прошла успешно. Теперь войдите.",
                true
            );
        } catch (error) {
            showMessage(error.message);
        }
    });

async function logout() {
    try {
        await apiRequest(endpoints.logout, {
            method: "POST"
        });
    } catch (error) {
        // Даже если серверная сессия уже истекла,
        // очищаем состояние интерфейса.
    }

    currentUser = null;
    setNavigation();
    updateRoleInterface();

    switchAuth("login");
    await showSection("home");

    showMessage("Вы вышли из аккаунта.", true);
}

async function loadItems(section) {
    const container = document.getElementById(section + "-list");

    if (!container) {
        return;
    }

    container.textContent = "Загрузка...";

    try {
        const items = await apiRequest(endpoints[section]);

        container.replaceChildren();

        if (!Array.isArray(items) || items.length === 0) {
            container.textContent = "Пока нет записей.";
            return;
        }

        items.forEach(item => {
            container.appendChild(createCard(section, item));
        });
    } catch (error) {
        container.textContent = "Не удалось загрузить данные.";
        showMessage(error.message);
    }
}

function createCard(section, item) {
    const card = document.createElement("article");
    card.className = "card";

    const title = document.createElement("h3");

    if (section === "tobaccos") {
        title.textContent =
            (item.brand || "Табак") + " — " + (item.flavor || "");
    } else if (section === "orders") {
        title.textContent = "Заказ " + (item.id || "");
    } else {
        title.textContent = item.name || "Запись";
    }

    card.appendChild(title);

    if (item.description) {
        addLine(card, item.description);
    }

    if (item.weight != null) {
        addLine(card, "Вес: " + item.weight + " г");
    }

    if (item.phone) {
        addLine(card, "Телефон: " + item.phone);
    }

    if (section === "orders") {
        if (item.status) {
            const status = document.createElement("span");
            status.className = "status";
            status.textContent = "Статус: " + item.status;
            card.appendChild(status);
        }

        if (item.customer) {
            addLine(card, "Клиент: " + item.customer.name);
        }

        if (item.hookah) {
            addLine(card, "Кальян: " + item.hookah.name);
        }

        if (item.address) {
            const address = item.address;

            addLine(card, "Адрес: " + [
                address.city,
                address.street,
                address.house,
                address.apartment
            ].filter(Boolean).join(", "));
        }

        if (item.startDate) {
            addLine(card, "Начало: " + formatDate(item.startDate));
        }

        if (item.endDate) {
            addLine(card, "Окончание: " + formatDate(item.endDate));
        }

        if (item.tobaccos && item.tobaccos.length > 0) {
            addLine(
                card,
                "Табаки: " + item.tobaccos
                    .map(tobacco => tobacco.brand + " " + tobacco.flavor)
                    .join(", ")
            );
        }

        if (item.additionalServices &&
            item.additionalServices.length > 0) {
            addLine(
                card,
                "Услуги: " + item.additionalServices
                    .map(service => service.name)
                    .join(", ")
            );
        }

        if (currentUser && currentUser.role === "ADMIN") {
            addOrderActions(card, item);
        }
    }

    const itemPrice = item.rentalPrice ?? item.price;

    if (itemPrice != null) {
        const price = document.createElement("div");
        price.className = "price";
        price.textContent = itemPrice + " ₽";
        card.appendChild(price);
    }

    return card;
}

function addLine(card, value) {
    const line = document.createElement("p");
    line.className = "muted";
    line.textContent = value;
    card.appendChild(line);
}

function formatDate(value) {
    return String(value).replace("T", " ");
}

function addOrderActions(card, order) {
    const actions = document.createElement("div");
    actions.className = "card-actions";

    const status = String(order.status || "").toUpperCase();

    if (status === "NEW") {
        actions.appendChild(
            createActionButton("Подтвердить", () =>
                changeOrderStatus(order.id, "confirm")
            )
        );

        actions.appendChild(
            createActionButton("Отменить", () =>
                changeOrderStatus(order.id, "cancel"), true
            )
        );
    }

    if (status === "CONFIRMED") {
        actions.appendChild(
            createActionButton("Завершить", () =>
                changeOrderStatus(order.id, "complete")
            )
        );

        actions.appendChild(
            createActionButton("Отменить", () =>
                changeOrderStatus(order.id, "cancel"), true
            )
        );
    }

    if (actions.children.length > 0) {
        card.appendChild(actions);
    }
}

function createActionButton(text, callback, danger = false) {
    const button = document.createElement("button");
    button.type = "button";
    button.textContent = text;

    if (danger) {
        button.classList.add("cancel-button");
    }

    button.addEventListener("click", callback);

    return button;
}

async function changeOrderStatus(orderId, action) {
    try {
        await apiRequest(
            endpoints.orders + "/" + encodeURIComponent(orderId) +
            "/" + action,
            { method: "PUT" }
        );

        showMessage("Статус заказа успешно изменён.", true);
        await loadItems("orders");
    } catch (error) {
        showMessage(error.message);
    }
}

// Добавление клиента доступно только администратору.

document.getElementById("customer-form")
    .addEventListener("submit", async event => {
        event.preventDefault();

        if (!currentUser || currentUser.role !== "ADMIN") {
            showMessage("Недостаточно прав.");
            return;
        }

        const name =
            document.getElementById("customer-name").value.trim();

        const phone =
            document.getElementById("customer-phone").value.trim();

        try {
            await apiRequest(endpoints.customers, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ name, phone })
            });

            event.target.reset();
            await loadItems("customers");

            showMessage("Клиент успешно добавлен.", true);
        } catch (error) {
            showMessage(error.message);
        }
    });

async function loadOrderFormData() {
    try {
        const [hookahs, tobaccos, services] = await Promise.all([
            apiRequest(endpoints.hookahs),
            apiRequest(endpoints.tobaccos),
            apiRequest(endpoints.services)
        ]);

        fillSelect(
            "order-hookah",
            hookahs,
            item => item.name + " — " + item.rentalPrice + " ₽"
        );

        fillSelect(
            "order-tobaccos",
            tobaccos,
            item => item.brand + " — " + item.flavor
        );

        fillSelect(
            "order-services",
            services,
            item => item.name + " — " + item.price + " ₽"
        );

        if (currentUser && currentUser.role === "ADMIN") {
            const customers = await apiRequest(endpoints.customers);

            fillSelect(
                "order-customer",
                customers,
                item => item.name + " (" + item.phone + ")"
            );
        }

    } catch (error) {
        showMessage("Не удалось загрузить данные формы: " + error.message);
    }
}

function fillSelect(id, items, getLabel) {
    const select = document.getElementById(id);
    select.replaceChildren();

    if (!items || items.length === 0) {
        const option = document.createElement("option");
        option.textContent = "Нет доступных записей";
        option.disabled = true;
        select.appendChild(option);
        return;
    }

    items.forEach(item => {
        const option = document.createElement("option");
        option.value = item.id;
        option.textContent = getLabel(item);
        select.appendChild(option);
    });
}

function getSelectedIds(selectId) {
    return Array.from(
        document.getElementById(selectId).selectedOptions
    ).map(option => option.value);
}

// Создание заказа.

document.getElementById("order-form")
    .addEventListener("submit", async event => {
        event.preventDefault();

        if (!currentUser) {
            showMessage("Сначала войдите в аккаунт.");
            return;
        }

        const startDate =
            document.getElementById("order-start").value;

        const endDate =
            document.getElementById("order-end").value;

        if (new Date(startDate) >= new Date(endDate)) {
            showMessage("Дата окончания должна быть позже даты начала.");
            return;
        }

        const order = {
            hookahId: document.getElementById("order-hookah").value,

            tobaccoIds: getSelectedIds("order-tobaccos"),

            additionalServiceIds: getSelectedIds("order-services"),

            address: {
                city: document.getElementById("address-city").value.trim(),
                street: document.getElementById("address-street").value.trim(),
                house: document.getElementById("address-house").value.trim(),
                apartment:
                    document.getElementById("address-apartment")
                        .value.trim() || null
            },

            startDate: startDate + ":00",
            endDate: endDate + ":00"
        };

        if (currentUser.role === "ADMIN") {
            order.customerId =
                document.getElementById("order-customer").value;

            if (!order.customerId) {
                showMessage("Выберите клиента.");
                return;
            }
        }

        if (!order.hookahId) {
            showMessage("Выберите кальян.");
            return;
        }

        try {
            const createdOrder = await apiRequest(endpoints.orders, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(order)
            });

            event.target.reset();

            showMessage(
                "Заказ успешно создан! ID: " + createdOrder.id,
                true
            );

            await showSection("orders");
        } catch (error) {
            showMessage("Не удалось создать заказ: " + error.message);
        }
    });


document.addEventListener("DOMContentLoaded", async () => {
    await loadCurrentUser();
    await showSection("home");
});
