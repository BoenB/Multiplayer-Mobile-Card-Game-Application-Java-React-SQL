let socket;

const connectBtn = document.getElementById('connectBtn');
const disconnectBtn = document.getElementById('disconnectBtn');
const sendBtn = document.getElementById('sendBtn');
const chatLog = document.getElementById('chatLog');
const messageInput = document.getElementById('messageInput');
const lobbyCodeInput = document.getElementById('lobbyCode');
const usernameInput = document.getElementById('username');

connectBtn.addEventListener('click', () => {
    const lobbyCode = lobbyCodeInput.value.trim();
    const username = usernameInput.value.trim();
    if (!lobbyCode || !username) return alert("Enter both lobby code and username");

    socket = new WebSocket(`ws://localhost:8080/chat/${lobbyCode}/${username}`);

    socket.onopen = () => {
        chatLog.value += "Connected to lobby chat!\n";
        connectBtn.disabled = true;
        disconnectBtn.disabled = false;
        messageInput.disabled = false;
        sendBtn.disabled = false;
    };

    socket.onmessage = (event) => {
        chatLog.value += event.data + "\n";
        chatLog.scrollTop = chatLog.scrollHeight;
    };

    socket.onerror = (event) => {
        chatLog.value += "WebSocket Error!\n";
    };

    socket.onclose = () => {
        chatLog.value += "Disconnected from lobby chat\n";
        connectBtn.disabled = false;
        disconnectBtn.disabled = true;
        messageInput.disabled = true;
        sendBtn.disabled = true;
    };
});

disconnectBtn.addEventListener('click', () => {
    if (socket) socket.close();
});

sendBtn.addEventListener('click', () => {
    const msg = messageInput.value.trim();
    if (!msg || !socket || socket.readyState !== WebSocket.OPEN) return;
    socket.send(msg);
    messageInput.value = "";
});


