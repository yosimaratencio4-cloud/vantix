// ===== Vantix - script.js =====
// Mejora los botones de navegación sin tocar el HTML ni el CSS existentes.
// Todo se genera e inyecta desde aquí: estilos, menú hamburguesa y estado activo.

document.addEventListener('DOMContentLoaded', () => {
    const navbar = document.querySelector('.navbar');
    const navLinks = document.querySelector('.nav-links');

    if (!navbar || !navLinks) return;

    // 1) Quitar los separadores "|" que están sueltos como texto entre los <a>
    Array.from(navLinks.childNodes).forEach(node => {
        if (node.nodeType === Node.TEXT_NODE) {
            node.textContent = '';
        }
    });

    const links = navLinks.querySelectorAll('a');

    // 2) Inyectar los estilos nuevos (botones tipo pastilla, menú móvil, scroll)
    const style = document.createElement('style');
    style.textContent = `
        .navbar {
            position: sticky;
            top: 0;
            z-index: 1000;
            transition: padding 0.3s ease, box-shadow 0.3s ease, background 0.3s ease;
        }

        .navbar.js-scrolled {
            padding-top: 15px;
            padding-bottom: 15px;
            background: rgba(10, 10, 10, 0.92);
            backdrop-filter: blur(10px);
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.35);
        }

        .nav-links {
            display: flex;
            align-items: center;
            gap: 8px;
        }

        .nav-links a {
            padding: 10px 20px;
            border-radius: 30px;
            font-weight: 600;
            transition: color 0.25s ease, background 0.25s ease, box-shadow 0.25s ease, transform 0.2s ease;
        }

        .nav-links a:hover {
            color: #ffffff;
            background: rgba(255, 140, 26, 0.12);
            box-shadow: 0 0 16px rgba(255, 140, 26, 0.35);
            transform: translateY(-1px);
            text-decoration: none;
        }

        .nav-links a.js-active {
            color: #0a0a0a;
            background: linear-gradient(90deg, #ff8c1a, #ffc700);
            box-shadow: 0 0 18px rgba(255, 199, 0, 0.45);
        }

        .nav-links a:focus-visible {
            outline: 2px solid #ff8c1a;
            outline-offset: 2px;
        }

        .js-menu-toggle {
            display: none;
            flex-direction: column;
            justify-content: center;
            gap: 5px;
            width: 34px;
            height: 34px;
            background: transparent;
            border: none;
            cursor: pointer;
            padding: 0;
            z-index: 1100;
        }

        .js-menu-toggle span {
            display: block;
            height: 2px;
            width: 100%;
            background: #ff8c1a;
            border-radius: 2px;
            transition: transform 0.3s ease, opacity 0.3s ease;
        }

        .js-menu-toggle.js-open span:nth-child(1) { transform: translateY(7px) rotate(45deg); }
        .js-menu-toggle.js-open span:nth-child(2) { opacity: 0; }
        .js-menu-toggle.js-open span:nth-child(3) { transform: translateY(-7px) rotate(-45deg); }

        .js-nav-overlay {
            display: none;
            position: fixed;
            inset: 0;
            background: rgba(0, 0, 0, 0.5);
            z-index: 900;
        }

        .js-nav-overlay.js-open { display: block; }

        html.js-no-scroll,
        html.js-no-scroll body {
            overflow: hidden !important;
            height: 100%;
        }

        body { position: relative; }

        body::before {
            content: '';
            position: fixed;
            inset: 0;
            z-index: -1;
            pointer-events: none;
            background:
                radial-gradient(ellipse 75% 45% at 50% 100%, rgba(255, 140, 26, 0.3), transparent 70%),
                radial-gradient(ellipse 55% 40% at 8% 95%, rgba(255, 199, 0, 0.22), transparent 70%),
                radial-gradient(ellipse 55% 40% at 92% 95%, rgba(255, 140, 26, 0.22), transparent 70%),
                radial-gradient(ellipse 55% 30% at 50% 0%, rgba(255, 140, 26, 0.08), transparent 65%);
        }

        body::after {
            content: '';
            position: fixed;
            top: -15%;
            left: -15%;
            right: -15%;
            height: 75vh;
            z-index: -1;
            pointer-events: none;
            background: radial-gradient(circle at 50% 35%, rgba(255, 199, 0, 0.28), transparent 60%);
            filter: blur(35px);
            animation: jsFlowPurple 14s ease-in-out infinite;
        }

        @keyframes jsFlowPurple {
            0%, 100% { transform: translate(-4%, -3%) scale(1); }
            50% { transform: translate(4%, 3%) scale(1.08); }
        }

        .logo-img,
        .logo-img-extra {
            filter: drop-shadow(0 0 18px rgba(255, 140, 26, 0.65)) drop-shadow(0 0 36px rgba(255, 199, 0, 0.4));
        }

        @media (max-width: 768px) {
            .navbar {
                padding: 16px 20px !important;
                flex-wrap: nowrap;
            }

            .logo-img {
                width: 90px !important;
                height: 90px !important;
            }

            .js-menu-toggle {
                display: flex;
                margin-left: auto;
                flex-shrink: 0;
            }

            .nav-links {
                position: fixed;
                top: 0;
                right: 0;
                height: 100vh;
                width: min(72vw, 280px);
                flex-direction: column;
                align-items: flex-start;
                justify-content: center;
                gap: 12px;
                padding: 40px 30px;
                background: linear-gradient(160deg, #0a0a0a, #2a1800);
                transform: translateX(100%);
                transition: transform 0.35s ease;
                box-shadow: -10px 0 30px rgba(0, 0, 0, 0.4);
                z-index: 950;
            }

            .nav-links.js-open { transform: translateX(0); }

            .nav-links a { width: 100%; }
        }

        .js-glow-card {
            border: 1px solid rgba(255, 140, 26, 0.7);
            box-shadow: 0 0 14px rgba(255, 140, 26, 0.4), inset 0 0 12px rgba(255, 140, 26, 0.06);
            transition: transform 0.3s ease, box-shadow 0.3s ease, border-color 0.3s ease;
        }

        .js-glow-card:hover {
            border-color: rgba(255, 140, 26, 0.9);
            box-shadow: 0 0 22px rgba(255, 140, 26, 0.55), inset 0 0 16px rgba(255, 140, 26, 0.1);
        }

        /* ---- WhatsApp flotante ---- */
        .js-whatsapp-btn {
            position: fixed;
            bottom: 24px;
            right: 24px;
            width: 56px;
            height: 56px;
            border-radius: 50%;
            background: #25D366;
            display: flex;
            align-items: center;
            justify-content: center;
            box-shadow: 0 4px 18px rgba(37, 211, 102, 0.5);
            z-index: 950;
            text-decoration: none;
            transition: transform 0.25s ease, box-shadow 0.25s ease;
        }

        .js-whatsapp-btn:hover {
            transform: scale(1.08);
            box-shadow: 0 6px 24px rgba(37, 211, 102, 0.7);
        }

        .js-whatsapp-btn svg { width: 28px; height: 28px; }

        /* ---- Contadores animados ---- */
        .js-stats-section {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
            gap: 20px;
            margin-bottom: 25px;
        }

        .js-stat-card {
            background-color: #161616;
            border: 1px solid rgba(255, 140, 26, 0.25);
            border-radius: 12px;
            padding: 25px 15px;
            text-align: center;
        }

        .js-stat-number {
            font-size: 34px;
            font-weight: 800;
            background: linear-gradient(90deg, #ff8c1a, #ffc700);
            -webkit-background-clip: text;
            background-clip: text;
            -webkit-text-fill-color: transparent;
        }

        .js-stat-label {
            color: #c9c0b0;
            font-size: 13px;
            margin-top: 6px;
        }

        /* ---- Cotizador rápido ---- */
        .js-quote-widget {
            background-color: #161616;
            border: 1px solid rgba(255, 140, 26, 0.35);
            border-radius: 12px;
            padding: 25px 30px;
            margin-bottom: 35px;
        }

        .js-quote-widget h2 {
            font-size: 20px;
            margin-bottom: 6px;
            color: #ffffff;
        }

        .js-quote-widget p.js-quote-sub {
            color: #c9c0b0;
            font-size: 14px;
            margin-bottom: 18px;
        }

        .js-quote-row {
            display: flex;
            flex-wrap: wrap;
            gap: 15px;
            margin-bottom: 15px;
        }

        .js-quote-row select {
            flex: 1;
            min-width: 200px;
            padding: 12px;
            border-radius: 8px;
            border: 1px solid #3a2f1f;
            background-color: #121212;
            color: #ffffff;
            font-size: 14px;
        }

        .js-quote-result {
            display: none;
            align-items: center;
            justify-content: space-between;
            flex-wrap: wrap;
            gap: 12px;
            background: rgba(255, 140, 26, 0.08);
            border-radius: 8px;
            padding: 15px 18px;
            margin-top: 10px;
        }

        .js-quote-result.js-show { display: flex; }

        .js-quote-price {
            font-size: 20px;
            font-weight: 700;
            color: #ff8c1a;
        }

        .js-quote-cta {
            background: #25D366;
            color: #ffffff;
            text-decoration: none;
            padding: 10px 18px;
            border-radius: 8px;
            font-weight: 600;
            font-size: 14px;
        }

        /* ---- Chatbot flotante ---- */
        .js-chat-toggle {
            position: fixed;
            bottom: 24px;
            right: 92px;
            width: 56px;
            height: 56px;
            border-radius: 50%;
            background: linear-gradient(135deg, #ff8c1a, #ffc700);
            border: none;
            cursor: pointer;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 26px;
            box-shadow: 0 4px 18px rgba(255, 199, 0, 0.5);
            z-index: 950;
            transition: transform 0.25s ease;
        }

        .js-chat-toggle:hover { transform: scale(1.08); }

        .js-chat-window {
            position: fixed;
            bottom: 92px;
            right: 24px;
            width: min(90vw, 320px);
            height: min(70vh, 420px);
            background: #121212;
            border: 1px solid rgba(255, 140, 26, 0.35);
            border-radius: 14px;
            box-shadow: 0 10px 40px rgba(0, 0, 0, 0.5);
            display: none;
            flex-direction: column;
            overflow: hidden;
            z-index: 950;
        }

        .js-chat-window.js-open { display: flex; }

        .js-chat-header {
            background: linear-gradient(90deg, #0a0a0a, #2a1800);
            padding: 14px 16px;
            font-size: 14px;
            font-weight: 700;
            color: #ffffff;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .js-chat-header span.js-chat-sub {
            display: block;
            font-weight: 400;
            font-size: 11px;
            color: #a8a095;
            margin-top: 2px;
        }

        .js-chat-close {
            background: none;
            border: none;
            color: #a8a095;
            font-size: 18px;
            cursor: pointer;
        }

        .js-chat-body {
            flex: 1;
            overflow-y: auto;
            padding: 14px;
            display: flex;
            flex-direction: column;
            gap: 10px;
        }

        .js-chat-msg {
            max-width: 85%;
            padding: 9px 12px;
            border-radius: 12px;
            font-size: 13px;
            line-height: 1.4;
        }

        .js-chat-msg.bot {
            background: #1f1b16;
            color: #f3ece0;
            align-self: flex-start;
            border-bottom-left-radius: 3px;
        }

        .js-chat-msg.user {
            background: linear-gradient(90deg, #ff8c1a, #ffc700);
            color: #0a0a0a;
            align-self: flex-end;
            border-bottom-right-radius: 3px;
            font-weight: 600;
        }

        .js-chat-footer {
            display: flex;
            border-top: 1px solid #2a2218;
            padding: 8px;
            gap: 8px;
        }

        .js-chat-footer input {
            flex: 1;
            background: #161616;
            border: 1px solid #3a2f1f;
            border-radius: 8px;
            padding: 8px 10px;
            color: #ffffff;
            font-size: 13px;
        }

        .js-chat-footer button {
            background: #ff8c1a;
            border: none;
            border-radius: 8px;
            padding: 0 14px;
            font-weight: 700;
            cursor: pointer;
            color: #0a0a0a;
        }

        @media (max-width: 480px) {
            .js-whatsapp-btn { right: 16px; bottom: 16px; }
            .js-chat-toggle { right: 78px; bottom: 16px; width: 48px; height: 48px; }
            .js-chat-window { right: 10px; bottom: 76px; }
        }
    `;
    document.head.appendChild(style);

    // 3b) Aplicar el borde luminiscente a las tarjetas .card (no a las cajas .box)
    document.querySelectorAll('.card').forEach(el => {
        el.classList.add('js-glow-card');
    });

    // 3) Resaltar el botón de la página actual
    const currentPage = window.location.pathname.split('/').pop() || 'index.html';
    links.forEach(link => {
        if (link.getAttribute('href') === currentPage) {
            link.classList.add('js-active');
            link.setAttribute('aria-current', 'page');
        }
    });

    // 4) Crear el botón hamburguesa y el overlay para móvil (no existen en el HTML)
    const menuToggle = document.createElement('button');
    menuToggle.className = 'js-menu-toggle';
    menuToggle.setAttribute('aria-label', 'Abrir menú');
    menuToggle.setAttribute('aria-expanded', 'false');
    menuToggle.innerHTML = '<span></span><span></span><span></span>';

    const overlay = document.createElement('div');
    overlay.className = 'js-nav-overlay';

    navbar.appendChild(menuToggle);
    navbar.appendChild(overlay);

    function toggleMenu() {
        const isOpen = navLinks.classList.toggle('js-open');
        menuToggle.classList.toggle('js-open', isOpen);
        overlay.classList.toggle('js-open', isOpen);
        menuToggle.setAttribute('aria-expanded', isOpen);
        document.documentElement.classList.toggle('js-no-scroll', isOpen);
    }

    function closeMenu() {
        navLinks.classList.remove('js-open');
        menuToggle.classList.remove('js-open');
        overlay.classList.remove('js-open');
        menuToggle.setAttribute('aria-expanded', 'false');
        document.documentElement.classList.remove('js-no-scroll');
    }

    // Seguro extra: si la página se restaura desde el historial (bfcache) o
    // se le da resize/orientación con el menú abierto, forzamos el cierre
    // para que el scroll nunca quede bloqueado.
    window.addEventListener('pageshow', closeMenu);
    window.addEventListener('orientationchange', closeMenu);
    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') closeMenu();
    });

    menuToggle.addEventListener('click', toggleMenu);
    overlay.addEventListener('click', closeMenu);
    links.forEach(link => link.addEventListener('click', closeMenu));

    window.addEventListener('resize', () => {
        if (window.innerWidth > 768) closeMenu();
    });

    // 5) Efecto de la barra al hacer scroll
    function handleScroll() {
        navbar.classList.toggle('js-scrolled', window.scrollY > 10);
    }

    window.addEventListener('scroll', handleScroll, { passive: true });
    handleScroll();

    // ===== 6) Formulario de contacto → EmailJS =====
    // ⚠️ Reemplaza estos 3 valores con los tuyos de tu cuenta de EmailJS:
    const EMAILJS_PUBLIC_KEY = 'TU_PUBLIC_KEY';
    const EMAILJS_SERVICE_ID = 'TU_SERVICE_ID';
    const EMAILJS_TEMPLATE_ID = 'TU_TEMPLATE_ID';

    const contactForm = document.querySelector('.form-contacto');

    if (contactForm) {
        // Cargar el SDK de EmailJS dinámicamente (no requiere tocar el HTML)
        function loadEmailJS(callback) {
            if (window.emailjs) { callback(); return; }
            const sdk = document.createElement('script');
            sdk.src = 'https://cdn.jsdelivr.net/npm/@emailjs/browser@4/dist/email.min.js';
            sdk.onload = () => {
                window.emailjs.init(EMAILJS_PUBLIC_KEY);
                callback();
            };
            document.head.appendChild(sdk);
        }

        loadEmailJS(() => {});

        // El formulario no tiene atributos "name", así que tomamos los campos por orden:
        // 1ro = Nombre, 2do = Correo, 3ro (textarea) = Mensaje
        const inputs = contactForm.querySelectorAll('input, textarea');
        const nameInput = inputs[0];
        const emailInput = inputs[1];
        const messageInput = inputs[2];
        const submitBtn = contactForm.querySelector('button[type="submit"]');

        // Creamos un mensaje de estado (éxito/error) sin tocar el HTML
        const statusMsg = document.createElement('p');
        statusMsg.style.marginTop = '10px';
        statusMsg.style.fontSize = '14px';
        statusMsg.style.display = 'none';
        contactForm.appendChild(statusMsg);

        contactForm.addEventListener('submit', (e) => {
            e.preventDefault();

            if (!window.emailjs) {
                statusMsg.textContent = 'Cargando, intenta de nuevo en un segundo…';
                statusMsg.style.color = '#f7b74f';
                statusMsg.style.display = 'block';
                return;
            }

            const originalText = submitBtn.textContent;
            submitBtn.disabled = true;
            submitBtn.textContent = 'Enviando…';

            window.emailjs.send(EMAILJS_SERVICE_ID, EMAILJS_TEMPLATE_ID, {
                from_name: nameInput.value,
                from_email: emailInput.value,
                message: messageInput.value
            }).then(() => {
                statusMsg.textContent = '✅ Mensaje enviado. Te responderemos pronto.';
                statusMsg.style.color = '#ffc700';
                statusMsg.style.display = 'block';
                contactForm.reset();
            }).catch(() => {
                statusMsg.textContent = '❌ Ocurrió un error. Intenta de nuevo o escríbenos directo.';
                statusMsg.style.color = '#f76c6c';
                statusMsg.style.display = 'block';
            }).finally(() => {
                submitBtn.disabled = false;
                submitBtn.textContent = originalText;
            });
        });
    }

    // ===== 7) Configuración compartida =====
    // Número de WhatsApp (código de país + número, sin + ni espacios)
    const WHATSAPP_NUMBER = '50763926715';

    function waLink(message) {
        return `https://wa.me/${WHATSAPP_NUMBER}?text=${encodeURIComponent(message)}`;
    }

    // ===== 8) Botón flotante de WhatsApp (todas las páginas) =====
    const waBtn = document.createElement('a');
    waBtn.className = 'js-whatsapp-btn';
    waBtn.href = waLink('Hola, vengo del sitio web de Vantix y quisiera más información.');
    waBtn.target = '_blank';
    waBtn.rel = 'noopener noreferrer';
    waBtn.setAttribute('aria-label', 'Escríbenos por WhatsApp');
    waBtn.innerHTML = `<svg viewBox="0 0 32 32" fill="#ffffff"><path d="M16.001 3C9.373 3 4 8.373 4 15c0 2.386.696 4.61 1.897 6.484L4 29l7.723-1.858A11.94 11.94 0 0 0 16.001 27C22.629 27 28 21.627 28 15S22.629 3 16.001 3zm0 21.818c-1.99 0-3.87-.55-5.47-1.507l-.392-.232-4.583 1.103 1.14-4.47-.255-.406A9.77 9.77 0 0 1 5.182 15c0-5.964 4.855-10.818 10.819-10.818S26.818 9.036 26.818 15 21.964 24.818 16.001 24.818zm5.978-8.14c-.328-.164-1.94-.957-2.24-1.067-.3-.11-.518-.164-.737.164-.219.328-.846 1.067-1.037 1.286-.19.219-.382.246-.71.082-.328-.164-1.383-.51-2.634-1.625-.974-.868-1.632-1.94-1.823-2.268-.19-.328-.02-.505.144-.668.148-.147.328-.383.492-.575.164-.191.219-.328.328-.547.109-.219.055-.41-.027-.574-.082-.164-.737-1.776-1.01-2.433-.266-.64-.537-.553-.737-.563l-.628-.011c-.219 0-.574.082-.874.41-.3.328-1.148 1.121-1.148 2.734s1.175 3.172 1.339 3.39c.164.219 2.313 3.532 5.605 4.951.783.338 1.394.54 1.87.691.786.25 1.5.215 2.066.13.63-.094 1.94-.793 2.213-1.558.273-.766.273-1.422.191-1.558-.082-.137-.3-.219-.628-.383z"/></svg>`;
    document.body.appendChild(waBtn);

    // ===== 9) Contadores animados de estadísticas (solo en index.html) =====
    const heroSimple = document.querySelector('.hero-simple');

    if (heroSimple) {
        const statsData = [

        ]; // ⚠️ Ajusta estos números a tus cifras reales

        const statsSection = document.createElement('section');
        statsSection.className = 'js-stats-section';
        statsSection.innerHTML = statsData.map((stat, i) => `
            <div class="js-stat-card js-glow-card">
                <div class="js-stat-number" data-target="${stat.value}" data-suffix="${stat.suffix}">0${stat.suffix}</div>
                <div class="js-stat-label">${stat.label}</div>
            </div>
        `).join('');

        heroSimple.insertAdjacentElement('afterend', statsSection);

        function animateCount(el) {
            const target = parseInt(el.dataset.target, 10);
            const suffix = el.dataset.suffix;
            const duration = 1400;
            const start = performance.now();

            function tick(now) {
                const progress = Math.min((now - start) / duration, 1);
                const eased = 1 - Math.pow(1 - progress, 3);
                el.textContent = Math.round(eased * target) + suffix;
                if (progress < 1) requestAnimationFrame(tick);
            }
            requestAnimationFrame(tick);
        }

        const statObserver = new IntersectionObserver((entries) => {
            entries.forEach(entry => {
                if (entry.isIntersecting) {
                    animateCount(entry.target);
                    statObserver.unobserve(entry.target);
                }
            });
        }, { threshold: 0.4 });

        statsSection.querySelectorAll('.js-stat-number').forEach(el => statObserver.observe(el));
    }

    // ===== 10) Cotizador rápido (solo en servicios.html) =====
    const catContainers = document.querySelectorAll('.categoria');

    if (catContainers.length > 0) {
        // Reconstruye el catálogo leyendo las tarjetas que ya existen en la página,
        // así el cotizador siempre refleja lo que dice el HTML.
        const catalog = {};
        let currentCat = null;

        document.querySelectorAll('main > *').forEach(el => {
            if (el.classList.contains('categoria')) {
                currentCat = el.textContent.trim();
                catalog[currentCat] = [];
            } else if (el.classList.contains('cards-container') && currentCat) {
                el.querySelectorAll('.card').forEach(card => {
                    const name = card.querySelector('h3')?.textContent.trim() || '';
                    const price = card.querySelector('.precio')?.textContent.trim() || '';
                    if (name) catalog[currentCat].push({ name, price });
                });
            }
        });

        const firstCategoria = document.querySelector('.categoria');
        const widget = document.createElement('div');
        widget.className = 'js-quote-widget';
        widget.innerHTML = `
            <h2>⚡ Cotizador rápido</h2>
            <p class="js-quote-sub">Elige tu categoría y servicio para cotizar al instante.</p>
            <div class="js-quote-row">
                <select class="js-quote-cat" aria-label="Categoría"></select>
                <select class="js-quote-service" aria-label="Servicio"></select>
            </div>
            <div class="js-quote-result">
                <span class="js-quote-price"></span>
                <a class="js-quote-cta" target="_blank" rel="noopener noreferrer">Cotizar por WhatsApp</a>
            </div>
        `;

        firstCategoria.parentElement.insertBefore(widget, firstCategoria);

        const catSelect = widget.querySelector('.js-quote-cat');
        const serviceSelect = widget.querySelector('.js-quote-service');
        const resultBox = widget.querySelector('.js-quote-result');
        const priceEl = widget.querySelector('.js-quote-price');
        const ctaEl = widget.querySelector('.js-quote-cta');

        Object.keys(catalog).forEach(cat => {
            const opt = document.createElement('option');
            opt.value = cat;
            opt.textContent = cat;
            catSelect.appendChild(opt);
        });

        function populateServices(cat) {
            serviceSelect.innerHTML = '';
            (catalog[cat] || []).forEach(item => {
                const opt = document.createElement('option');
                opt.value = item.name;
                opt.dataset.price = item.price;
                opt.textContent = item.name;
                serviceSelect.appendChild(opt);
            });
            updateResult();
        }

        function updateResult() {
            const selected = serviceSelect.selectedOptions[0];
            if (!selected) { resultBox.classList.remove('js-show'); return; }
            const price = selected.dataset.price;
            priceEl.textContent = price;
            ctaEl.href = waLink(`Hola, quiero cotizar: ${selected.value}`);
            resultBox.classList.add('js-show');
        }

        catSelect.addEventListener('change', (e) => populateServices(e.target.value));
        serviceSelect.addEventListener('change', updateResult);

        if (Object.keys(catalog).length > 0) {
            catSelect.value = Object.keys(catalog)[0];
            populateServices(catSelect.value);
        }
    }

    // ===== 11) Chatbot flotante de IA (demo, todas las páginas) =====
    const chatToggle = document.createElement('button');
    chatToggle.className = 'js-chat-toggle';
    chatToggle.setAttribute('aria-label', 'Abrir asistente virtual');
    chatToggle.textContent = '🤖';

    const chatWindow = document.createElement('div');
    chatWindow.className = 'js-chat-window';
    chatWindow.innerHTML = `
        <div class="js-chat-header">
            <div>Asistente Vantix <span class="js-chat-sub">Demo de agente IA · ejemplo de nuestro servicio</span></div>
            <button class="js-chat-close" aria-label="Cerrar chat">✕</button>
        </div>
        <div class="js-chat-body"></div>
        <form class="js-chat-footer">
            <input type="text" placeholder="Escribe tu pregunta..." aria-label="Mensaje">
            <button type="submit">➤</button>
        </form>
    `;

    document.body.appendChild(chatToggle);
    document.body.appendChild(chatWindow);

    const chatBody = chatWindow.querySelector('.js-chat-body');
    const chatForm = chatWindow.querySelector('.js-chat-footer');
    const chatInput = chatWindow.querySelector('input');
    const chatClose = chatWindow.querySelector('.js-chat-close');

    function addChatMsg(text, who) {
        const msg = document.createElement('div');
        msg.className = `js-chat-msg ${who}`;
        msg.textContent = text;
        chatBody.appendChild(msg);
        chatBody.scrollTop = chatBody.scrollHeight;
    }

    let chatStarted = false;
    function openChat() {
        chatWindow.classList.add('js-open');
        if (!chatStarted) {
            addChatMsg('¡Hola! 👋 Soy una demo del tipo de asistente que diseñamos para negocios. Pregúntame sobre servicios, desarrollo web, apps o ubicación.', 'bot');
            chatStarted = true;
        }
        chatInput.focus();
    }

    function closeChat() {
        chatWindow.classList.remove('js-open');
    }

    chatToggle.addEventListener('click', () => {
        chatWindow.classList.contains('js-open') ? closeChat() : openChat();
    });
    chatClose.addEventListener('click', closeChat);

    const knowledgeBase = [
        { keys: ['hola', 'buenas', 'buenos dias', 'buenas tardes'], reply: '¡Hola! ¿En qué puedo ayudarte? Puedo hablarte de servicios, desarrollo web, apps, formateo o ubicación.' },
        { keys: ['pagina web', 'página web', 'sitio web', 'web', 'tienda'], reply: 'Creamos páginas web a la medida: sitios informativos, catálogos, landing pages y tiendas online con carrito de compras. Pide tu cotización por WhatsApp.' },
        { keys: ['app', 'aplicacion', 'aplicación'], reply: 'Creamos apps sencillas a la medida de tu idea o negocio. Cuéntanos qué necesitas y te cotizamos.' },
        { keys: ['ia', 'inteligencia artificial', 'agente', 'chatbot', 'bot'], reply: 'Así como este chat, diseñamos agentes de IA para negocios (ventas, atención al cliente) en WhatsApp o web.' },
        { keys: ['formateo', 'formatear', 'formatean'], reply: 'Hacemos formateo de celulares y de computadoras, con respaldo de archivos incluido.' },
        { keys: ['windows', 'sistema operativo', 'instalacion', 'instalación', 'office'], reply: 'Instalamos sistemas operativos (Windows, Linux o macOS) y Microsoft Office, limpios y configurados.' },
        { keys: ['precio', 'precios', 'costo', 'cuanto', 'cuánto', 'cotizacion', 'cotización'], reply: 'Cada proyecto se cotiza según lo que necesites. Cuéntame qué servicio te interesa o usa el cotizador rápido en la página de Servicios.' },
        { keys: ['ubicacion', 'ubicación', 'direccion', 'dirección', 'donde', 'dónde'], reply: 'Estamos en Chiriquí, Panamá.' },
        { keys: ['horario', 'hora', 'atencion', 'atención'], reply: 'Escríbenos por WhatsApp o el formulario de contacto y te respondemos en menos de 24 horas.' },
        { keys: ['contacto', 'whatsapp', 'telefono', 'teléfono', 'correo'], reply: 'Escríbenos al 6588-5917 o al 6684-0976, o a vantix0806@gmail.com. También puedes usar el botón de WhatsApp de la esquina.' },
        { keys: ['gracias'], reply: '¡Con gusto! Si necesitas algo más, aquí estoy.' }
    ];

    function getBotReply(userText) {
        const text = userText.toLowerCase();
        const match = knowledgeBase.find(entry => entry.keys.some(key => text.includes(key)));
        if (match) return match.reply;
        return 'Esta es una demo simple 🙂 Para una respuesta más completa, escríbenos por WhatsApp y te ayudamos al instante.';
    }

    chatForm.addEventListener('submit', (e) => {
        e.preventDefault();
        const text = chatInput.value.trim();
        if (!text) return;
        addChatMsg(text, 'user');
        chatInput.value = '';
        setTimeout(() => addChatMsg(getBotReply(text), 'bot'), 450);
    });
});