const messagesEl = document.getElementById("messages");
const formEl = document.getElementById("chat-form");
const inputEl = document.getElementById("message-input");
const sendBtn = document.getElementById("send-btn");

function appendMessage(text, role) {
    const wrapper = document.createElement("div");
    wrapper.className = `message ${role}`;

    const avatar = document.createElement("div");
    avatar.className = "avatar";
    avatar.textContent = role === "user" ? "You" : "AI";

    const bubble = document.createElement("div");
    bubble.className = "bubble";
    bubble.textContent = text;

    wrapper.appendChild(avatar);
    wrapper.appendChild(bubble);
    messagesEl.appendChild(wrapper);

    messagesEl.scrollTop = messagesEl.scrollHeight;
}

async function sendMessage(message) {
    appendMessage(message, "user");

    sendBtn.disabled = true;
    inputEl.value = "";

    try {
        const res = await fetch("/api/chat", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ message })
        });

        if (!res.ok) {
            throw new Error(`HTTP ${res.status}`);
        }

        const data = await res.json();
        appendMessage(data.reply ?? "(No reply)", "bot");
    } catch (err) {
        appendMessage("Error talking to server: " + err.message, "bot");
    } finally {
        sendBtn.disabled = false;
        inputEl.focus();
    }
}

formEl.addEventListener("submit", (e) => {
    e.preventDefault();
    const value = inputEl.value.trim();
    if (!value) return;
    sendMessage(value);
});

inputEl.addEventListener("keydown", (e) => {
    if (e.key === "Enter" && !e.shiftKey) {
        e.preventDefault();
        const value = inputEl.value.trim();
        if (!value) return;
        sendMessage(value);
    }
});

// Initial welcome message
appendMessage("Hi, I'm your Gemini-powered assistant. Ask me anything!", "bot");
