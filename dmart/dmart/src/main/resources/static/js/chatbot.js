(() => {
    const style = document.createElement('style');
    style.textContent = `
        #dmart-chat-toggle{position:fixed;right:22px;bottom:22px;z-index:1100}
        #dmart-chat{position:fixed;right:22px;bottom:82px;width:min(370px,calc(100vw - 32px));height:480px;max-height:70vh;background:#fff;border:1px solid #dee2e6;border-radius:16px;box-shadow:0 12px 40px #0002;z-index:1100;display:flex;flex-direction:column;overflow:hidden;opacity:0;transform:translateY(12px);pointer-events:none;transition:opacity .2s,transform .2s}
        #dmart-chat.open{opacity:1;transform:translateY(0);pointer-events:auto}
        #dmart-chat header{background:#198754;color:#fff;padding:12px 16px;font-weight:700}
        #dmart-chat-log{padding:12px;overflow:auto;flex:1}
        .dmart-chat-msg{padding:9px 11px;margin:6px 0;border-radius:12px;background:#f1f3f5;white-space:pre-wrap;overflow-wrap:anywhere}
        .dmart-chat-msg.user{background:#d1e7dd;margin-left:24px}
        #dmart-chat-products{display:grid;gap:8px}
        #dmart-chat-products a{display:flex;gap:8px;align-items:center;color:#212529;text-decoration:none;border:1px solid #eee;border-radius:8px;padding:6px}
        #dmart-chat-products img{width:46px;height:46px;object-fit:contain}
        #dmart-chat-quick{display:flex;gap:6px;flex-wrap:wrap;padding:6px 10px}
        #dmart-chat-quick button{font-size:.75rem}
        #dmart-chat-form{display:flex;gap:6px;padding:10px;border-top:1px solid #eee}
    `;
    document.head.append(style);

    const toggle = document.createElement('button');
    toggle.id = 'dmart-chat-toggle';
    toggle.className = 'btn btn-success rounded-pill shadow';
    toggle.type = 'button';
    toggle.textContent = 'Chat DMART';

    const panel = document.createElement('section');
    panel.id = 'dmart-chat';
    panel.setAttribute('aria-label', 'Chatbot DMART');
    panel.innerHTML = `
        <header>Trợ lý DMART</header>
        <div id="dmart-chat-log" aria-live="polite"></div>
        <div id="dmart-chat-quick"></div>
        <form id="dmart-chat-form">
            <input id="dmart-chat-input" class="form-control" maxlength="500" placeholder="Nhập câu hỏi..." required>
            <button class="btn btn-success" type="submit">Gửi</button>
        </form>`;
    document.body.append(toggle, panel);

    const log = panel.querySelector('#dmart-chat-log');
    const form = panel.querySelector('#dmart-chat-form');
    const input = panel.querySelector('#dmart-chat-input');
    const quick = panel.querySelector('#dmart-chat-quick');
    const suggested = ['Tư vấn Laptop', 'PC Gaming', 'Phụ kiện', 'Tra cứu đơn hàng'];

    function addMessage(text, sender) {
        const node = document.createElement('div');
        node.className = 'dmart-chat-msg ' + sender;
        node.textContent = text;
        log.append(node);
        log.scrollTop = log.scrollHeight;
    }

    async function ask(message) {
        addMessage(message, 'user');
        input.value = '';
        try {
            const csrfResponse = await fetch('/api/auth/csrf');
            if (!csrfResponse.ok) throw new Error('Không lấy được mã bảo vệ yêu cầu.');
            const csrf = await csrfResponse.json();
            const response = await fetch('/api/chatbot/ask', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', [csrf.headerName]: csrf.token },
                body: JSON.stringify({ message })
            });
            const result = await response.json();
            if (!response.ok) throw new Error(result.message || 'Chatbot hiện không khả dụng.');
            addMessage(result.response, 'bot');
            const list = document.createElement('div');
            list.id = 'dmart-chat-products';
            (result.products || []).forEach(product => {
                const link = document.createElement('a');
                link.href = '/product-detail.html?id=' + encodeURIComponent(product.id);
                const image = document.createElement('img');
                image.src = '/images/' + encodeURIComponent(product.image);
                image.alt = '';
                image.onerror = () => { image.onerror = null; image.src = '/images/placeholder.svg'; };
                const detail = document.createElement('span');
                detail.textContent = product.name + ' · ' + Number(product.price).toLocaleString('vi-VN') + ' đ';
                link.append(image, detail);
                list.append(link);
            });
            if (list.childElementCount) log.append(list);
            log.scrollTop = log.scrollHeight;
        } catch (error) {
            addMessage(error.message, 'bot');
        }
    }

    suggested.forEach(text => {
        const button = document.createElement('button');
        button.type = 'button';
        button.className = 'btn btn-outline-success btn-sm';
        button.textContent = text;
        button.addEventListener('click', () => ask(text));
        quick.append(button);
    });
    toggle.addEventListener('click', () => panel.classList.toggle('open'));
    form.addEventListener('submit', event => {
        event.preventDefault();
        if (input.value.trim()) ask(input.value.trim());
    });
    addMessage('Xin chào! Hãy hỏi về sản phẩm hoặc đơn hàng của bạn.', 'bot');
})();
